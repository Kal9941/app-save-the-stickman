package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.timed
import com.kal9941.forca.shared.guide.BonusClaim
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class ProfileRepository(private val client: SupabaseClient) : NicknameSource {
    /**
     * RLS returns only the caller's row, so no filter is needed. No row means the session belongs to a
     * user the db no longer knows (e.g. dev reset): reported as [AppError.Unauthorized] so it is replaced.
     */
    suspend fun mine(): Profile = timed("select", "profiles") {
        client.from("profiles").select(Columns.list("total_points", "level", "words_solved", "has_open_game", "nickname", "nickname_changes_left", "month_points", "month_start")).decodeSingleOrNull<Profile>()
            ?: throw AppError.Unauthorized
    }

    /**
     * `delete_my_account` (`F-015`, D-50): the caller's user and every row of theirs. The answer `false` (already
     * gone, e.g. a retry after a lost reply) is the same outcome, so it is not told apart.
     */
    suspend fun deleteAccount() {
        timed("rpc", "delete_my_account") { client.postgrest.rpc("delete_my_account") }
    }

    /** `claim_welcome_bonus` (`F-020`, guests included): once per player; again is `granted` false, not an error. */
    suspend fun claimWelcomeBonus(): BonusClaim = timed("rpc", "claim_welcome_bonus") {
        lenient.decodeFromString(BonusClaim.serializer(), client.postgrest.rpc("claim_welcome_bonus").data)
    }

    /** `set_nickname` (non-anonymous only): the RPC answers camelCase, unlike the table select. */
    override suspend fun setNickname(name: String): Profile = timed("rpc", "set_nickname") {
        val body = client.postgrest.rpc("set_nickname", buildJsonObject { put("p_nickname", name) }).data
        val dto = lenient.decodeFromString(NicknameProfile.serializer(), body)
        Profile(dto.totalPoints, dto.level, dto.wordsSolved, nickname = dto.nickname, nicknameChangesLeft = dto.nicknameChangesLeft)
    }
}

@Serializable
private class NicknameProfile(
    val totalPoints: Int,
    val level: Int,
    val wordsSolved: Int = 0,
    val nickname: String? = null,
    val nicknameChangesLeft: Int = 1,
)

private val lenient = Json { ignoreUnknownKeys = true }
