package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.guide.GuideStage.Done
import com.kal9941.forca.shared.guide.GuideStage.History
import com.kal9941.forca.shared.guide.GuideStage.Play
import com.kal9941.forca.shared.guide.GuideStage.Ranking
import com.kal9941.forca.shared.guide.GuideStage.RankingExample
import com.kal9941.forca.shared.guide.GuideStage.SignIn
import com.kal9941.forca.shared.guide.GuideStage.Win
import com.kal9941.forca.shared.profile.Profile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuideFlowTest {
    private fun path(isGuest: Boolean, online: Boolean = true) =
        generateSequence(Play) { stage -> if (stage == Done) null else stageAfter(stage, isGuest, online) }.toList()

    @Test
    fun aGuestIsInvitedAndSeesTheExample() = assertEquals(listOf(Play, Win, SignIn, RankingExample, History, Done), path(isGuest = true))

    @Test
    fun anAccountSkipsTheInvitation() = assertEquals(listOf(Play, Win, Ranking, History, Done), path(isGuest = false))

    @Test
    fun whoSignsInSeesTheRealRanking() = assertEquals(Ranking, stageAfter(SignIn, isGuest = false, online = true))

    @Test
    fun withoutConnectionItEndsAfterTheWin() = assertEquals(listOf(Play, Win, Done), path(isGuest = true, online = false))

    private val rules = ConfigFixtures.rules.copy(welcomeBonusPoints = 20)
    private val fresh = Profile(0, 1)

    @Test
    fun opensOnlyForANewPlayer() {
        assertTrue(isNewPlayer(fresh, rules))
        assertFalse(isNewPlayer(fresh.copy(totalPoints = 20), rules))
        assertFalse(isNewPlayer(fresh.copy(wordsSolved = 1), rules))
        assertFalse(isNewPlayer(fresh.copy(hasOpenGame = true), rules))
    }

    @Test // a server without the bonus (F-020 not there yet) keeps the guide hidden
    fun needsTheBonusOnTheServer() = assertFalse(isNewPlayer(fresh, ConfigFixtures.rules))

    @Test // Home may still show the state read before the guide ended
    fun seenWinsOverAStaleHome() {
        assertTrue(opensGuide(newPlayer = true, seen = false))
        assertFalse(opensGuide(newPlayer = true, seen = true))
        assertFalse(opensGuide(newPlayer = false, seen = false))
    }

    @Test // Android closed the app behind the Google picker: the player must not start over
    fun afterTheWinItNeverStartsOver() {
        assertEquals(Play, openingStage(won = false))
        assertEquals(Done, openingStage(won = true))
    }
}
