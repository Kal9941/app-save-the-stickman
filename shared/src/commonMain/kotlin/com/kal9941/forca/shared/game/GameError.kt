package com.kal9941.forca.shared.game

import com.kal9941.forca.shared.core.AppError

/** Game RPC errors by PostgREST code (db PROJECT_CONTEXT §8): mapped by code, never by message. */
enum class GameError { NotAuthenticated, NotFound, Finished, InvalidLetter, AlreadyTried, NoHintLeft, TooFast, NoWord, DailyExpired, LoginRequired, UnknownLanguage }

private val byCode = mapOf(
    "JF001" to GameError.NotAuthenticated,
    "JF002" to GameError.NotFound,
    "JF003" to GameError.Finished,
    "JF004" to GameError.InvalidLetter,
    "JF005" to GameError.AlreadyTried,
    "JF006" to GameError.NoHintLeft,
    "JF007" to GameError.TooFast,
    "JF008" to GameError.NoWord,
    "JF011" to GameError.DailyExpired, // daily game of a past BRT day (F-006)
    "JF015" to GameError.LoginRequired, // guest calling a non-anonymous RPC
    "JF026" to GameError.UnknownLanguage, // `p_language` outside pt/en/es (B-016)
)

fun AppError.gameError(): GameError? = (this as? AppError.Contract)?.let { byCode[it.code] }
