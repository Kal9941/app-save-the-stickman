package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.config.ConfigJson
import kotlin.test.Test
import kotlin.test.assertEquals

class KeysTest {
    private fun state(json: String) = ConfigJson.decodeFromString(GameState.serializer(), json)

    @Test
    fun hitMissAndAvailable() {
        val keys = keyStates(GameViewState(game = state(GameFixtures.inProgress()), loading = false))
        listOf('M', 'A', 'R').forEach { assertEquals(KeyState.Hit, keys[it]) }
        listOf('E', 'O').forEach { assertEquals(KeyState.Miss, keys[it]) }
        assertEquals(KeyState.Available, keys['B'])
        assertEquals(26, keys.size)
    }

    @Test
    fun finishedDisablesUntried() {
        val keys = keyStates(GameViewState(game = state(GameFixtures.won), loading = false))
        assertEquals(KeyState.Disabled, keys['B'])
        assertEquals(KeyState.Hit, keys['M'])
    }
}
