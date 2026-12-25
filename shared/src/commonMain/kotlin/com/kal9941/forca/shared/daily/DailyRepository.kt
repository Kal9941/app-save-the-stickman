package com.kal9941.forca.shared.daily

import com.kal9941.forca.shared.config.ConfigJson
import com.kal9941.forca.shared.core.timed
import com.kal9941.forca.shared.game.GameState
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Seam over the word-of-the-day RPCs (non-anonymous only; a guest gets `JF015`). */
interface DailySource {
    /** Today's daily game: resumes the open one, returns the finished one, or creates it. */
    suspend fun start(): GameState
    suspend fun status(): DailyStatus
}

/** [language] (`pt`/`en`/`es`) is read on every call; today's attempt keeps the language it started in. */
class DailyRepository(private val client: SupabaseClient, private val language: () -> String) : DailySource {
    override suspend fun start(): GameState = timed("rpc", "start_daily") {
        ConfigJson.decodeFromString(GameState.serializer(), client.postgrest.rpc("start_daily", params()).data)
    }

    override suspend fun status(): DailyStatus = timed("rpc", "daily_status") {
        ConfigJson.decodeFromString(DailyStatus.serializer(), client.postgrest.rpc("daily_status", params()).data)
    }

    private fun params() = buildJsonObject { put("p_language", language()) }
}
