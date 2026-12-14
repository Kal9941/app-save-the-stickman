package com.kal9941.forca.shared.core

import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException

/**
 * Maps any failure from Supabase/Ktor to an [AppError].
 * A [CancellationException] is thrown back, never classified (AGENTS.md §8, prime-visita-3 Q-003).
 */
fun classify(t: Throwable): AppError {
    if (t is CancellationException) throw t
    return when (t) {
        is AppError -> t
        is HttpRequestTimeoutException, is UnresolvedAddressException, is kotlinx.io.IOException -> AppError.Offline
        is RestException -> when {
            t.statusCode == 401 -> AppError.Unauthorized
            // Auth errors carry a stable code (e.g. `identity_already_exists`, D-34): keep it, never the message.
            t is AuthRestException -> AppError.Contract(t.errorCode?.value ?: t.error)
            t is PostgrestRestException && t.code != null -> AppError.Contract(t.code!!)
            else -> AppError.Unknown("HTTP ${t.statusCode}")
        }
        else -> AppError.Unknown(causeChain(t))
    }
}

/** Class names of [t] and up to two causes (`A < B < C`): enough to locate a bug, never a message (it may carry server data). */
fun causeChain(t: Throwable): String =
    generateSequence(t) { it.cause?.takeIf { c -> c !== it } }.take(3).joinToString(" < ") { it::class.simpleName ?: "Throwable" }
