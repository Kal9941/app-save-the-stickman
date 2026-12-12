package com.kal9941.forca.shared.points

import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.profile.Profile

enum class LevelRowState { Done, Current, Locked }

/** One row of the Points screen level list (P0-02 artboard `Progress`). */
data class LevelRow(
    val level: Int,
    val minPoints: Int,
    val easyPct: Int,
    val mediumPct: Int,
    val hardPct: Int,
    val vaguerHints: Boolean,
    val state: LevelRowState,
)

/** Levels in threshold order, marked against the profile's level; fewer than 3 hints = vaguer set (D-17). */
fun pointsRows(profile: Profile, config: GameConfig): List<LevelRow> =
    config.levels.sortedBy { it.minPoints }.map {
        LevelRow(
            level = it.level,
            minPoints = it.minPoints,
            easyPct = it.easyPct,
            mediumPct = it.mediumPct,
            hardPct = it.hardPct,
            vaguerHints = it.maxHints < 3,
            state = when {
                it.level < profile.level -> LevelRowState.Done
                it.level == profile.level -> LevelRowState.Current
                else -> LevelRowState.Locked
            },
        )
    }
