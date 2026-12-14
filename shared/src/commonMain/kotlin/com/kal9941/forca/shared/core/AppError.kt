package com.kal9941.forca.shared.core

/** Every failure the UI needs to tell apart. Messages never carry server data (no word, token or key). */
sealed class AppError(message: String) : Exception(message) {
    /** No network, DNS failure or timeout: the UI shows the offline screen/notice. */
    data object Offline : AppError("offline")

    /** Session missing, expired or rejected (HTTP 401). */
    data object Unauthorized : AppError("unauthorized")

    /** The server answered with a stable error code (Postgres errcode / PostgREST code). */
    data class Contract(val code: String) : AppError("contract $code")

    /** Anything else; [detail] is the exception class chain only (`A < B`), never its message. */
    data class Unknown(val detail: String) : AppError("unknown $detail")
}
