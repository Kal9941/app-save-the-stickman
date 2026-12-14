package com.kal9941.forca.shared.core

/** Collects [ForcaLog] lines during [block] (tests run one at a time; the sink is global). */
suspend fun captureLog(block: suspend () -> Unit): List<String> {
    val lines = mutableListOf<String>()
    ForcaLog.sink = { lines += it }
    try { block() } finally { ForcaLog.sink = null }
    return lines
}
