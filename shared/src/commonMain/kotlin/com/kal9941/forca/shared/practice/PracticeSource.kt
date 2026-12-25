package com.kal9941.forca.shared.practice

import com.kal9941.forca.shared.game.GameSource
import com.kal9941.forca.shared.game.GameState

/**
 * [GameSource] for offline practice: no network, the current game lives only in memory
 * (closing the app loses it, operator 2026-12-14). Moves on a stale id act on the current game.
 */
class PracticeSource(private val deck: PracticeDeck, private val maxErrors: () -> Int = { 5 }) : GameSource {
    private var nextId = 1L
    private var game: PracticeGame? = null

    override suspend fun start(): GameState =
        PracticeGame(nextId++, deck.next(), maxErrors = maxErrors(), language = deck.language).also { game = it }.toState()

    override suspend fun guess(gameId: Long, letter: Char): GameState = move { it.guess(letter) }
    override suspend fun hint(gameId: Long): GameState = move { it.hint() }
    override suspend fun get(gameId: Long): GameState = move { it }

    private fun move(step: (PracticeGame) -> PracticeGame): GameState {
        val current = checkNotNull(game) { "no practice game started" }
        return step(current).also { game = it }.toState()
    }
}
