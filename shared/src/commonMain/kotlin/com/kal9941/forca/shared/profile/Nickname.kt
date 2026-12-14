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

sealed interface NicknameResult {
    data class Saved(val nickname: String) : NicknameResult
    data class Invalid(val problem: NicknameProblem) : NicknameResult
    data object Taken : NicknameResult
    data object NotAllowed : NicknameResult
    data object LoginRequired : NicknameResult
    data class Failed(val error: AppError) : NicknameResult
}

/** Trims, checks locally (no RPC when invalid), then saves; server errors map by code (`B-006`). */
class NicknameEditor(private val source: NicknameSource) {
    suspend fun save(raw: String): NicknameResult {
        val name = raw.trim()
        NicknameRules.check(name)?.let { return NicknameResult.Invalid(it).also { log("invalid", it.problem.name) } }
        val result = try {
            NicknameResult.Saved(source.setNickname(name).nickname ?: name)
        } catch (t: Throwable) {
            when (val e = classify(t)) { // rethrows cancellation
                AppError.Contract("JF012") -> NicknameResult.Invalid(NicknameProblem.Charset)
                AppError.Contract("JF013") -> NicknameResult.Taken
                AppError.Contract("JF014") -> NicknameResult.NotAllowed
                AppError.Contract("JF015") -> NicknameResult.LoginRequired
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
                is NicknameResult.Failed -> "failed"
            },
            (result as? NicknameResult.Failed)?.error?.message,
        )
        return result
    }

    // never the nickname itself
    private fun log(name: String, detail: String? = null) = ForcaLog.event("nickname", name, detail)
}
