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

const val KEYBOARD_COLUMNS = 7

/**
 * A–Z in rows of [KEYBOARD_COLUMNS] slots (D-13); a short row is centred, null = empty slot
 * (the last row V–Z sits under P–T, operator 2026-12-18).
 */
fun keyboardRows(): List<List<Char?>> = ('A'..'Z').chunked(KEYBOARD_COLUMNS).map { row ->
    val lead = (KEYBOARD_COLUMNS - row.size) / 2
    List(lead) { null } + row + List(KEYBOARD_COLUMNS - row.size - lead) { null }
}
