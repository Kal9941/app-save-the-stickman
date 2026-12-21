package com.kal9941.forca.shared.config

import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Reads the config tables (`B-001`, readable by any role) once per launch and keeps them in memory. */
class ConfigRepository(private val client: SupabaseClient) {
    private val mutex = Mutex()
    private var cached: GameConfig? = null

    suspend fun load(): GameConfig = mutex.withLock {
        cached ?: coroutineScope {
            val levels = async { timed("select", "level_config") { client.from("level_config").select().decodeList<LevelConfig>() } }
            val rules = async { timed("select", "game_rules") { client.from("game_rules").select().decodeSingle<GameRules>() } }
            val difficulty = async {
                timed("select", "difficulty_points") { client.from("difficulty_points").select().decodeList<DifficultyPoints>() }
            }
            val milestones = async {
                timed("select", "streak_milestones") { client.from("streak_milestones").select().decodeList<StreakMilestone>() }
            }
            GameConfig(levels.await(), rules.await(), difficulty.await(), sortedMilestones(milestones.await()))
        }.also { cached = it }
    }

    /** Never cached: [VersionGate] reads it on every start and return to the app. */
    suspend fun minVersionCode(): Int = timed("select", "game_rules.min_version_code") {
        client.from("game_rules").select(Columns.list("min_version_code")).decodeSingle<MinVersion>().code
    }
}
