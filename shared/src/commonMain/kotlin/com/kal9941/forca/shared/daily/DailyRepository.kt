package com.kal9941.forca.shared.daily

import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.core.timed
import com.kal9941.forca.shared.game.GameState
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject

/** Seam over the word-of-the-day RPCs (non-anonymous only; a guest gets `JF015`). */
interface DailySource {
    /** Today's daily game: resumes the open one, returns the finished one, or creates it. */
    suspend fun start(): GameState
    suspend fun status(): DailyStatus
}

class DailyRepository(private val client: SupabaseClient) : DailySource {
    override suspend fun start(): GameState = timed("rpc", "start_daily") {
        ConfigJson.decodeFromString(GameState.serializer(), client.postgrest.rpc("start_daily", JsonObject(emptyMap())).data)
    }

    override suspend fun status(): DailyStatus = timed("rpc", "daily_status") {
        ConfigJson.decodeFromString(DailyStatus.serializer(), client.postgrest.rpc("daily_status", JsonObject(emptyMap())).data)
    }
}
