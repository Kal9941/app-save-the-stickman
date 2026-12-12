package com.kal9941.forca.shared.core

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
            t is PostgrestRestException && t.code != null -> AppError.Contract(t.code!!)
            else -> AppError.Unknown("HTTP ${t.statusCode}")
        }
        else -> AppError.Unknown(t::class.simpleName ?: "Throwable")
    }
}
