package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify
import com.kal9941.forca.shared.settings.SettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable

/** Answer of `claim_welcome_bonus` (`B-018`): [granted] only on the call that gave it; [amount] = what this player received. */
@Serializable
data class BonusClaim(val granted: Boolean, val amount: Int)

sealed interface BonusOutcome {
    /** The server answered just now: the guide can go on online. */
    val answered: Boolean

    data class Granted(val points: Int) : BonusOutcome {
        override val answered get() = true
    }

    /** This player had it before (guide replayed). */
    data class Already(override val answered: Boolean = true) : BonusOutcome

    /** Not confirmed by the server: sent again later by [WelcomeBonus.flush]. */
    data object Pending : BonusOutcome {
        override val answered get() = false
    }
}

/** The last player the server answered for: that player has the bonus. */
const val GUIDE_BONUS_ANSWERED_KEY = "guide_bonus_answered"

/** The win screen waits this long for the answer; the claim is then sent again later. */
const val BONUS_WAIT_MS = 8_000L

/** The player's id while a claim has no answer. */
const val GUIDE_BONUS_PENDING_KEY = "guide_bonus_pending"

/**
 * The 20 points of the guided first game (D-69). The claim is noted before it is sent and forgotten by any answer, so
 * a lost connection or a closed app never loses it, and it is only sent for the player who earned it.
 */
class WelcomeBonus(
    private val store: SettingsStore,
    private val userId: suspend () -> String?,
    private val claim: suspend () -> BonusClaim,
) {
    private val lock = Mutex()

    /** Answers within [BONUS_WAIT_MS]; a slower claim stays noted for [flush]. */
    suspend fun claim(): BonusOutcome =
        withTimeoutOrNull(BONUS_WAIT_MS) { lock.withLock { send() } } ?: BonusOutcome.Pending

    private suspend fun send(): BonusOutcome {
        val player = userId()
        // an earlier try without an answer may have worked: then `granted` is false, but the points are new to the player
        val retried = player != null && pending() == player
        // a player who has it is promised nothing: neither a mark now nor a notice later
        val has = player != null && store.getString(GUIDE_BONUS_ANSWERED_KEY, null) == player
        if (player != null && !has) store.putString(GUIDE_BONUS_PENDING_KEY, player)
        val outcome = try {
            val answer = claim.invoke()
            store.putString(GUIDE_BONUS_PENDING_KEY, "")
            if (player != null) store.putString(GUIDE_BONUS_ANSWERED_KEY, player)
            if (answer.granted || retried) BonusOutcome.Granted(answer.amount) else BonusOutcome.Already()
        } catch (t: Throwable) {
            classify(t) // rethrows cancellation
            if (has) BonusOutcome.Already(answered = false) else BonusOutcome.Pending
        }
        ForcaLog.event("guide", "bonus", outcome::class.simpleName?.lowercase())
        return outcome
    }

    /** Sends a claim left without an answer; the points that arrived now, or null. */
    suspend fun flush(): Int? = lock.withLock {
        val waiting = pending() ?: return@withLock null
        val player = userId() ?: return@withLock null
        if (waiting != player) {
            store.putString(GUIDE_BONUS_PENDING_KEY, "") // that player is gone from this device
            return@withLock null
        }
        (send() as? BonusOutcome.Granted)?.points
    }

    /** Points of a waiting claim, sent each time [online] turns true. */
    fun arrivals(online: Flow<Boolean>): Flow<Int> = online.filter { it }.mapNotNull { flush() }

    private fun pending(): String? = store.getString(GUIDE_BONUS_PENDING_KEY, null)?.takeIf { it.isNotEmpty() }
}
