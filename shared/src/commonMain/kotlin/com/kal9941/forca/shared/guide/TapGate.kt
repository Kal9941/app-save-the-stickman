package com.kal9941.forca.shared.guide

/**
 * The guide swaps its controls in place, so the second tap of a double tap would press the next one. For
 * [quietMs] after a change nothing is accepted.
 */
class TapGate(private val quietMs: Long = 400, private val nowMs: () -> Long) {
    private var changedAt: Long? = null

    fun changed() { changedAt = nowMs() }

    fun open(): Boolean = changedAt.let { it == null || nowMs() - it >= quietMs }
}
