package com.kal9941.forca.shared.game

enum class KeyState { Available, Pending, Hit, Miss, Disabled }

/** State of each key `A`..`Z`: tried keys keep hit/miss; the rest are disabled while a request is in flight or the game is over. */
fun keyStates(view: GameViewState): Map<Char, KeyState> {
    val game = view.game
    val tried = game?.guessedLetters.orEmpty().associate { it.letter.first() to it.hit }
    val locked = game == null || game.finished || view.pendingLetter != null || view.pendingHint
    return ('A'..'Z').associateWith { key ->
        when {
            key in tried -> if (tried.getValue(key)) KeyState.Hit else KeyState.Miss
            key == view.pendingLetter -> KeyState.Pending
            locked -> KeyState.Disabled
            else -> KeyState.Available
        }
    }
}
