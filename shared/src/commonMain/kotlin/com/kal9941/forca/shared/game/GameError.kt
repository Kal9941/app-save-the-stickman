package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.core.AppError

/** Game RPC errors by PostgREST code (`JF001`..`JF008`, db PROJECT_CONTEXT §8): mapped by code, never by message. */
enum class GameError { NotAuthenticated, NotFound, Finished, InvalidLetter, AlreadyTried, NoHintLeft, TooFast, NoWord }

private val byCode = GameError.entries.withIndex().associate { (i, e) -> "JF00${i + 1}" to e }

fun AppError.gameError(): GameError? = (this as? AppError.Contract)?.let { byCode[it.code] }
