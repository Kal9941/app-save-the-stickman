package com.kal9941.forca.shared.daily

import com.kal9941.forca.shared.game.GameSource
import com.kal9941.forca.shared.game.GameState

/** The daily game through the unchanged `GameController` (spec §6.5): only the start differs (`start_daily`). */
class DailyGameSource(private val games: GameSource, private val daily: DailySource) : GameSource by games {
    override suspend fun start(): GameState = daily.start()
}
