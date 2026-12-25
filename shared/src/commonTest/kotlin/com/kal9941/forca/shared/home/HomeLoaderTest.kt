package com.kal9941.forca.shared.home

import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.daily.DailyCardState
import com.kal9941.forca.shared.daily.DailyStatus
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.levelProgress
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class HomeLoaderTest {
    private class Sources(
        var session: SessionState = SessionState.Ready,
        var config: () -> GameConfig = { ConfigFixtures.config },
        var profile: suspend () -> Profile = { Profile(140, 2) },
        var guest: Boolean = true,
        var daily: suspend () -> DailyStatus = { error("daily_status must not be called") },
    ) : AppSources {
        var invalidations = 0
        var dailyCalls = 0
        var lang = "pt"
        override fun language() = lang
        override suspend fun isGuest() = guest
        override suspend fun dailyStatus(): DailyStatus { dailyCalls++; return daily.invoke() }
        override suspend fun ensureSession() = session
        override suspend fun invalidateSession(generation: Int) { invalidations++; invalidated = generation }
        var current = 0
        var invalidated: Int? = null
        override fun sessionGeneration() = current
        override suspend fun config() = config.invoke()
        override suspend fun profile() = profile.invoke()
    }

    @Test
    fun readyWithProgress() = runTest {
        val loader = HomeLoader(Sources())
        loader.load()
        assertEquals(HomeState.Ready(levelProgress(140, ConfigFixtures.levels)), loader.state.value)
    }

    @Test // R6-10: "Jogar" opens the guide only for who never played, and only where the db has the bonus
    fun newPlayerComesFromProfileAndRules() = runTest {
        val withBonus = ConfigFixtures.config.copy(rules = ConfigFixtures.rules.copy(welcomeBonusPoints = 20))
        suspend fun newPlayer(config: GameConfig, profile: Profile): Boolean {
            val loader = HomeLoader(Sources(config = { config }, profile = { profile }))
            loader.load()
            return (loader.state.value as HomeState.Ready).newPlayer
        }
        assertTrue(newPlayer(withBonus, Profile(0, 1)))
        assertEquals(false, newPlayer(withBonus, Profile(10, 1, wordsSolved = 1)))
        assertEquals(false, newPlayer(ConfigFixtures.config, Profile(0, 1)))
    }

    @Test
    fun sessionOfflineIsOffline() = runTest {
        val loader = HomeLoader(Sources(session = SessionState.Failed(AppError.Offline)))
        loader.load()
        assertEquals(HomeState.Offline, loader.state.value)
    }

    @Test
    fun offlineThenRetryLoadsHome() = runTest {
        var calls = 0
        val sources = Sources(profile = { if (calls++ == 0) throw AppError.Offline else Profile(140, 2) })
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(HomeState.Offline, loader.state.value)
        loader.load()
        assertTrue(loader.state.value is HomeState.Ready)
    }

    @Test
    fun contractErrorIsError() = runTest {
        val loader = HomeLoader(Sources(profile = { throw AppError.Contract("42501") }))
        loader.load()
        assertEquals(HomeState.Error(AppError.Contract("42501")), loader.state.value)
    }

    @Test
    fun sessionFailureOtherThanOfflineIsError() = runTest {
        val loader = HomeLoader(Sources(session = SessionState.Failed(AppError.Unknown("X"))))
        loader.load()
        assertEquals(HomeState.Error(AppError.Unknown("X")), loader.state.value)
    }

    @Test
    fun levelComesFromProfileNotThresholds() = runTest {
        // The db is authoritative: a profile at level 3 with 250 pts (thresholds say 2) shows level 3.
        val loader = HomeLoader(Sources(profile = { Profile(250, 3) }))
        loader.load()
        assertEquals(3, (loader.state.value as HomeState.Ready).progress.level)
    }

    @Test // review item 2: a server-rejected session after Ready signs in again once
    fun unauthorizedProfileResignsOnceAndLoads() = runTest {
        var calls = 0
        val sources = Sources(profile = { if (calls++ == 0) throw AppError.Unauthorized else Profile(140, 2) })
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(1, sources.invalidations)
        assertTrue(loader.state.value is HomeState.Ready)
    }

    @Test // Q-007: the rejection names the session the request started under, not the one that replaced it
    fun rejectionNamesTheSessionOfTheRequest() = runTest {
        val sources = Sources()
        sources.current = 1
        var calls = 0
        sources.profile = { if (calls++ == 0) { sources.current = 2; throw AppError.Unauthorized } else Profile(140, 2) }
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(1, sources.invalidated)
        assertTrue(loader.state.value is HomeState.Ready)
    }

    @Test
    fun unauthorizedTwiceIsError() = runTest {
        val sources = Sources(profile = { throw AppError.Unauthorized })
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(1, sources.invalidations)
        assertEquals(HomeState.Error(AppError.Unauthorized), loader.state.value)
    }

    @Test // review items 1/9: navigation and notices react to one event per failed load, not to state replays
    fun failedLoadEmitsOneEvent() = runTest {
        val loader = HomeLoader(Sources(session = SessionState.Failed(AppError.Offline)))
        loader.load()
        assertEquals(LoadEvent.Offline, loader.events.tryReceive().getOrNull())
        assertNull(loader.events.tryReceive().getOrNull())
    }

    @Test
    fun successEmitsNoEvent() = runTest {
        val loader = HomeLoader(Sources())
        loader.load()
        assertNull(loader.events.tryReceive().getOrNull())
    }

    @Test // R2: Home and Points switch guest/signed variants on this flag
    fun readyCarriesGuestFlag() = runTest {
        val sources = object : AppSources by Sources() {
            override suspend fun isGuest() = false
        }
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(false, (loader.state.value as HomeState.Ready).isGuest)
    }

    @Test // R2 plan 2: Home footer shows the nickname
    fun readyCarriesNickname() = runTest {
        val loader = HomeLoader(Sources(profile = { Profile(140, 2, nickname = "ana_b") }))
        loader.load()
        assertEquals("ana_b", (loader.state.value as HomeState.Ready).nickname)
    }

    @Test // final review: a quiet refresh (back on Home) keeps Ready and emits nothing when it fails
    fun quietReloadFailureKeepsReady() = runTest {
        val sources = Sources()
        val loader = HomeLoader(sources)
        loader.load()
        val ready = loader.state.value
        sources.profile = { throw AppError.Offline }
        loader.load(quiet = true)
        assertEquals(ready, loader.state.value)
        assertEquals(null, loader.events.tryReceive().getOrNull())
    }

    @Test
    fun guestGetsLockedCardWithoutCallingDailyStatus() = runTest {
        val sources = Sources()
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(DailyCardState.Locked, (loader.state.value as HomeState.Ready).daily)
        assertEquals(0, sources.dailyCalls)
    }

    @Test
    fun signedGetsCardFromDailyStatus() = runTest {
        val loader = HomeLoader(Sources(guest = false, daily = { DailyStatus("done", 9, 4, true, 52, 3, "LIMÃO") }))
        loader.load()
        assertEquals(DailyCardState.Done(true, "LIMÃO", 52, 3), (loader.state.value as HomeState.Ready).daily)
    }

    @Test
    fun dailyFailureKeepsHomeReadyWithFailedCard() = runTest {
        val loader = HomeLoader(Sources(guest = false, daily = { throw AppError.Offline }))
        loader.load()
        assertEquals(DailyCardState.Failed, (loader.state.value as HomeState.Ready).daily)
        assertNull(loader.events.tryReceive().getOrNull())
    }

    @Test
    fun refreshDailyUpdatesOnlyTheCard() = runTest {
        var status = DailyStatus("available")
        val sources = Sources(guest = false, daily = { status })
        val loader = HomeLoader(sources)
        loader.load()
        val before = loader.state.value as HomeState.Ready
        status = DailyStatus("in_progress", 9, 3)
        loader.refreshDaily()
        assertEquals(before.copy(daily = DailyCardState.InProgress(3)), loader.state.value)
        assertEquals(2, sources.dailyCalls)
    }

    @Test
    fun refreshDailyAsGuestDoesNothing() = runTest {
        val sources = Sources()
        val loader = HomeLoader(sources)
        loader.load()
        loader.refreshDaily()
        assertEquals(0, sources.dailyCalls)
        assertEquals(DailyCardState.Locked, (loader.state.value as HomeState.Ready).daily)
    }

    @Test // R2-05 (4): the card is read alongside the profile, not after it
    fun dailyIsReadInParallelWithProfile() = runTest {
        val sources = Sources(guest = false, profile = { delay(100); Profile(140, 2) }, daily = { delay(100); DailyStatus("available") })
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(DailyCardState.Available(), (loader.state.value as HomeState.Ready).daily)
        assertEquals(100, currentTime)
    }

    @Test // R2-05 (2): back on Home, the quiet reload and ON_RESUME arrive together: one daily_status
    fun simultaneousCardReadsShareOneCall() = runTest {
        val sources = Sources(guest = false, daily = { delay(50); DailyStatus("available") })
        val loader = HomeLoader(sources)
        loader.load()
        launch { loader.load(quiet = true) }
        launch { loader.refreshDaily() }
        advanceUntilIdle()
        assertEquals(2, sources.dailyCalls)
        assertEquals(DailyCardState.Available(), (loader.state.value as HomeState.Ready).daily)
    }

    @Test // R2-05 (3): a card read for the previous account never lands on the new one
    fun refreshFromPreviousAccountIsDropped() = runTest {
        val gate = CompletableDeferred<Unit>()
        val answers = ArrayDeque(listOf(DailyStatus("available"), DailyStatus("in_progress", 9, 3), DailyStatus("done", 11, 4, true, 40, 1, "CAJU")))
        val sources = Sources(guest = false, daily = {
            val next = answers.removeFirst()
            if (next.state == "in_progress") gate.await() // account A's slow read
            next
        })
        val loader = HomeLoader(sources)
        loader.load()
        launch { loader.refreshDaily() } // A
        runCurrent()
        launch { loader.load() } // account B signs in: a full load
        runCurrent()
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(DailyCardState.Done(true, "CAJU", 40, 1), (loader.state.value as HomeState.Ready).daily)
        assertEquals(3, sources.dailyCalls)
    }

    @Test // R2-05 (5): "Tentar de novo" shows progress and ignores taps while reading
    fun retryShowsLoadingAndIgnoresTapsMeanwhile() = runTest {
        val gate = CompletableDeferred<Unit>()
        var fail = true
        val sources = Sources(guest = false, daily = { if (fail) throw AppError.Offline; gate.await(); DailyStatus("available") })
        val loader = HomeLoader(sources)
        loader.load()
        assertEquals(DailyCardState.Failed, (loader.state.value as HomeState.Ready).daily)
        fail = false
        launch { loader.retryDaily() }
        runCurrent()
        assertEquals(DailyCardState.Loading, (loader.state.value as HomeState.Ready).daily)
        loader.retryDaily() // second tap while loading: nothing
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(DailyCardState.Available(), (loader.state.value as HomeState.Ready).daily)
        assertEquals(2, sources.dailyCalls)
    }

    @Test // the language changed while the card was being read: the other language's answer is not reused
    fun aCardInAnotherLanguageIsReadAgain() = runTest {
        val sources = Sources(guest = false, daily = { DailyStatus("available") })
        val loader = HomeLoader(sources)
        loader.load()
        sources.daily = { delay(10); DailyStatus("available") }
        launch { loader.refreshDaily() }
        runCurrent()
        sources.lang = "en"
        launch { loader.refreshDaily() }
        advanceUntilIdle()
        assertEquals(3, sources.dailyCalls)
    }
}
