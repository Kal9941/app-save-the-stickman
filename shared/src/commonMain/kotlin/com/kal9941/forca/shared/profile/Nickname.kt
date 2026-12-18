package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.ForcaLog
import com.kal9941.forca.shared.core.classify

enum class NicknameProblem { Length, Charset }

/** Instant feedback only (D-23); the server stays authoritative (uniqueness, profanity filter). */
object NicknameRules {
    private val charset = Regex("^[A-Za-z0-9._]+$")

    fun check(raw: String): NicknameProblem? {
        val name = raw.trim()
        return when {
            name.length !in 3..16 -> NicknameProblem.Length
            !charset.matches(name) -> NicknameProblem.Charset
            else -> null
        }
    }
}

/** `set_nickname` behind a seam (implemented by [ProfileRepository]). */
interface NicknameSource {
    suspend fun setNickname(name: String): Profile
}

/** How the nickname dialog opens (D-44): first choice, change with the free-change note, plain change, or paid. */
enum class NicknameMode { Choose, FreeChange, Change, Paid }

/** [current] null → first choice (free); otherwise the free changes [changesLeft] decide. */
fun nicknameMode(current: String?, changesLeft: Int): NicknameMode = when {
    current == null -> NicknameMode.Choose
    changesLeft <= 0 -> NicknameMode.Paid
    changesLeft == 1 -> NicknameMode.FreeChange
    else -> NicknameMode.Change
}

sealed interface NicknameResult {
    /** [changesLeft] = the server's count after this save. */
    data class Saved(val nickname: String, val changesLeft: Int = 1) : NicknameResult
    data class Invalid(val problem: NicknameProblem) : NicknameResult
    data object Taken : NicknameResult
    data object NotAllowed : NicknameResult
    data object LoginRequired : NicknameResult
    /** `JF019`: no free change left; a change now needs a purchase (D-44). */
    data object NoChangesLeft : NicknameResult
    data class Failed(val error: AppError) : NicknameResult
}

/** Trims, checks locally (no RPC when invalid), then saves; server errors map by code (`B-006`). */
class NicknameEditor(private val source: NicknameSource) {
    suspend fun save(raw: String): NicknameResult {
        val name = raw.trim()
        NicknameRules.check(name)?.let { return NicknameResult.Invalid(it).also { log("invalid", it.problem.name) } }
        val result = try {
            source.setNickname(name).let { NicknameResult.Saved(it.nickname ?: name, it.nicknameChangesLeft) }
        } catch (t: Throwable) {
            when (val e = classify(t)) { // rethrows cancellation
                AppError.Contract("JF012") -> NicknameResult.Invalid(NicknameProblem.Charset)
                AppError.Contract("JF013") -> NicknameResult.Taken
                AppError.Contract("JF014") -> NicknameResult.NotAllowed
                AppError.Contract("JF015") -> NicknameResult.LoginRequired
                AppError.Contract("JF019") -> NicknameResult.NoChangesLeft
                else -> NicknameResult.Failed(e)
            }
        }
        log(
            when (result) {
                is NicknameResult.Saved -> "saved"
                is NicknameResult.Invalid -> "invalid"
                NicknameResult.Taken -> "taken"
                NicknameResult.NotAllowed -> "not_allowed"
                NicknameResult.LoginRequired -> "login_required"
                NicknameResult.NoChangesLeft -> "no_changes_left"
                is NicknameResult.Failed -> "failed"
            },
            (result as? NicknameResult.Failed)?.error?.message,
        )
        return result
    }

    // never the nickname itself
    private fun log(name: String, detail: String? = null) = ForcaLog.event("nickname", name, detail)
}
