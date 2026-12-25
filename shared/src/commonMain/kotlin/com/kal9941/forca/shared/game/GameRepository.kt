package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** The four game RPCs (B-002). Failures arrive as `AppError` via `timed`; a PostgREST code as `AppError.Contract`. */
class GameRepository(
    private val client: SupabaseClient,
    /** Language of a new game's word (`pt`/`en`/`es`), read on every start: the player may switch with the app open. */
    private val language: () -> String,
) : GameSource {
    /** An open game comes back in its own language, whatever is sent ([GameState.language]). */
    override suspend fun start(): GameState = call("start_or_resume_game", buildJsonObject { put("p_language", language()) })

    override suspend fun guess(gameId: Long, letter: Char): GameState =
        call("guess_letter", buildJsonObject { put("p_game_id", gameId); put("p_letter", letter.toString()) })

    override suspend fun hint(gameId: Long): GameState = call("use_hint", buildJsonObject { put("p_game_id", gameId) })

    override suspend fun get(gameId: Long): GameState = call("get_game", buildJsonObject { put("p_game_id", gameId) })

    private suspend fun call(name: String, params: JsonObject): GameState = timed("rpc", name) {
        ConfigJson.decodeFromString(GameState.serializer(), client.postgrest.rpc(name, params).data)
    }
}
