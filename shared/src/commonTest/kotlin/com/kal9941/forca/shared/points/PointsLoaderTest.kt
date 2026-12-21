package com.kal9941.forca.shared.points

import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.config.ConfigFixtures
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.home.AppSources
import com.kal9941.forca.shared.home.LoadEvent
import com.kal9941.forca.shared.profile.Profile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PointsLoaderTest {
    private class Sources(val session: SessionState = SessionState.Ready) : AppSources {
        var profileCalls = 0
        override suspend fun ensureSession() = session
        override suspend fun invalidateSession(generation: Int) = Unit
        override suspend fun config() = ConfigFixtures.config
        override suspend fun profile(): Profile { profileCalls++; return Profile(164, 2, wordsSolved = 23) }
    }

    @Test // review item 4: Points never reads before the session exists
    fun ensuresSessionFirst() = runTest {
        val sources = Sources(session = SessionState.Failed(AppError.Offline))
        val loader = PointsLoader(sources)
        loader.load()
        assertEquals(0, sources.profileCalls)
        assertEquals(PointsState.Failed(AppError.Offline), loader.state.value)
        assertEquals(LoadEvent.Offline, loader.events.tryReceive().getOrNull())
    }

    @Test
    fun readyHasRowsAndProgress() = runTest {
        val loader = PointsLoader(Sources())
        loader.load()
        val ready = loader.state.value as PointsState.Ready
        assertEquals(136, ready.progress.missing)
        assertEquals(5, ready.rows.size)
        assertEquals(23, ready.wordsSolved)
    }

    @Test // review item 6: a non-offline failure is an event for a notice
    fun contractFailureEmitsFailedEvent() = runTest {
        val sources = object : AppSources {
            override suspend fun ensureSession() = SessionState.Ready
            override suspend fun invalidateSession(generation: Int) = Unit
            override suspend fun config() = ConfigFixtures.config
            override suspend fun profile(): Profile = throw AppError.Contract("42501")
        }
        val loader = PointsLoader(sources)
        loader.load()
        assertTrue(loader.events.tryReceive().getOrNull() is LoadEvent.Failed)
    }
}
