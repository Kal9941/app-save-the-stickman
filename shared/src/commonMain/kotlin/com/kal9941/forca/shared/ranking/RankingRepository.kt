package com.kal9941.forca.shared.ranking

import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

interface RankingSource {
    suspend fun ranking(kind: RankingKind, limit: Int = 50): Ranking
}

/** `get_ranking` (non-anonymous only; a guest gets `JF015`). */
class RankingRepository(private val client: SupabaseClient) : RankingSource {
    override suspend fun ranking(kind: RankingKind, limit: Int): Ranking = timed("rpc", "get_ranking") {
        val params = buildJsonObject { put("p_kind", kind.arg); put("p_limit", limit) }
        json.decodeFromString(Ranking.serializer(), client.postgrest.rpc("get_ranking", params).data)
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
