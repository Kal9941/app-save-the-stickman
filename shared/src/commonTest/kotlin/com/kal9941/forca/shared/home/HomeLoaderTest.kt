package com.kal9941.forca.shared.home

import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.levelProgress
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

class HomeLoaderTest {
    private class Sources(
        var session: SessionState = SessionState.Ready,
        var config: () -> GameConfig = { ConfigFixtures.config },
        var profile: () -> Profile = { Profile(140, 2) },
    ) : AppSources {
        var invalidations = 0
        override suspend fun ensureSession() = session
        override suspend fun invalidateSession() { invalidations++ }
        override suspend fun config() = config.invoke()
        override suspend fun profile() = profile.invoke()
    }

    @Test
    fun readyWithProgress() = runTest {
        val loader = HomeLoader(Sources())
        loader.load()
        assertEquals(HomeState.Ready(levelProgress(140, ConfigFixtures.levels)), loader.state.value)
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
}
