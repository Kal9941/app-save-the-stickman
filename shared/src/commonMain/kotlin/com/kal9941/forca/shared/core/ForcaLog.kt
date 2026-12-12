package com.kal9941.forca.shared.core

/** One line per Supabase call, tag `Forca`: `RPC guess_letter -> 200 (115 ms)`. Never body, token, key or word. */
expect object ForcaLog {
    fun call(op: String, name: String, status: String, ms: Long)
}
