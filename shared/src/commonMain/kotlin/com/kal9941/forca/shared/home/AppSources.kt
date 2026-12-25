package com.kal9941.forca.shared.home

import com.kal9941.forca.shared.auth.GuestSession
import com.kal9941.forca.shared.auth.SessionState
import com.kal9941.forca.shared.config.ConfigRepository
import com.kal9941.forca.shared.config.GameConfig
import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.daily.DailySource
import com.kal9941.forca.shared.daily.DailyStatus
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.ProfileRepository

/** What the screens read, as one seam for tests: session first, then config and profile. */
interface AppSources {
    suspend fun ensureSession(): SessionState
    /** Drops the session numbered [generation], unless another one already took its place. */
    suspend fun invalidateSession(generation: Int)

    /** Number of the current session, read before a request ([GuestSession.generation]). */
    fun sessionGeneration(): Int = 0

    suspend fun config(): GameConfig
    suspend fun profile(): Profile

    /** True for an anonymous guest (Home/Points show the guest variant). */
    suspend fun isGuest(): Boolean = true

    /** `daily_status()` for the Home card; only for a signed-in player (a guest gets `JF015`). */
    suspend fun dailyStatus(): DailyStatus = throw UnsupportedOperationException("daily_status not wired")

    /** Language the card is asked in: a read in another one is never reused. */
    fun language(): String = ""
}

class RepositoryAppSources(
    private val session: GuestSession,
    private val config: ConfigRepository,
    private val profile: ProfileRepository,
    private val daily: DailySource? = null,
    private val language: () -> String = { "" },
) : AppSources {
    override suspend fun ensureSession() = session.ensure()
    override suspend fun invalidateSession(generation: Int) = session.invalidate(generation)
    override fun sessionGeneration() = session.generation
    override suspend fun config() = config.load()
    override suspend fun profile() = profile.mine()
    override suspend fun isGuest() = session.isGuest()
    override suspend fun dailyStatus() = daily?.status() ?: super.dailyStatus()
    override fun language() = language.invoke()
}

/** One-shot outcome of a failed load, consumed once by navigation/notices (never replayed by state). */
sealed interface LoadEvent {
    data object Offline : LoadEvent
    data class Failed(val error: AppError) : LoadEvent
}

fun AppError.toEvent(): LoadEvent = if (this == AppError.Offline) LoadEvent.Offline else LoadEvent.Failed(this)

/**
 * Runs [block] with a guaranteed session. A session the server rejects ([AppError.Unauthorized])
 * is dropped and replaced once, then [block] runs again; a second rejection propagates.
 */
suspend fun <T> AppSources.withSession(block: suspend AppSources.() -> T): T {
    suspend fun ensured() {
        val s = ensureSession()
        if (s is SessionState.Failed) throw s.error
    }
    ensured()
    val generation = sessionGeneration()
    return try {
        block()
    } catch (e: AppError.Unauthorized) {
        invalidateSession(generation)
        ensured()
        block()
    }
}
