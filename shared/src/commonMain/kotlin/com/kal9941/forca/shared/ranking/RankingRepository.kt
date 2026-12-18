package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface RankingSource {
    suspend fun ranking(kind: RankingKind, limit: Int = 50): Ranking
}

/** `get_ranking`, `ranking_unseen_turns`, `mark_turns_seen`, `ranking_history` (non-anonymous only; a guest gets `JF015`). */
class RankingRepository(private val client: SupabaseClient) : RankingSource, RankingPeriodsSource {
    override suspend fun ranking(kind: RankingKind, limit: Int): Ranking = timed("rpc", "get_ranking") {
        val params = buildJsonObject { put("p_kind", kind.arg); put("p_limit", limit) }
        json.decodeFromString(Ranking.serializer(), client.postgrest.rpc("get_ranking", params).data)
    }

    override suspend fun unseenTurns(): List<RankingTurn> = timed("rpc", "ranking_unseen_turns") {
        json.decodeFromString(ListSerializer(RankingTurn.serializer()), client.postgrest.rpc("ranking_unseen_turns").data)
    }

    override suspend fun markTurnsSeen(kind: RankingKind, periodStart: String) {
        timed("rpc", "mark_turns_seen") {
            client.postgrest.rpc("mark_turns_seen", buildJsonObject { put("p_period", kind.arg); put("p_period_start", periodStart) })
        }
    }

    override suspend fun history(kind: RankingKind): RankingHistory = timed("rpc", "ranking_history") {
        json.decodeFromString(RankingHistory.serializer(), client.postgrest.rpc("ranking_history", buildJsonObject { put("p_period", kind.arg) }).data)
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
