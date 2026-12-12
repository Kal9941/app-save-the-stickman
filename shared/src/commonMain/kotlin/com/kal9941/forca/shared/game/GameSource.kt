package com.kal9941.forca.shared.game

/** Seam over the game RPCs so [GameController] is testable without a server. */
interface GameSource {
    suspend fun start(): GameState
    suspend fun guess(gameId: Long, letter: Char): GameState
    suspend fun hint(gameId: Long): GameState
    suspend fun get(gameId: Long): GameState
}
