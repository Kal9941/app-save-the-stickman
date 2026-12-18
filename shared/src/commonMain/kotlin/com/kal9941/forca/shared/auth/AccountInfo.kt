package com.kal9941.forca.shared.auth

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** The signed-in Google account as Settings shows it (R2 artboard 23); null fields are unknown. */
data class AccountInfo(
    val name: String?,
    val email: String?,
    /** An email + password account (R5-03): Settings shows "Conta com email" and no Google switch. */
    val isEmail: Boolean = false,
) {
    /** Avatar letter: first letter of the name, else of the email, else "?". */
    val initial: String get() = (name ?: email)?.firstOrNull()?.uppercase() ?: "?"
}

/** Reads the Google profile Supabase keeps in `user_metadata` (`full_name`, then `name`). */
fun accountInfoOf(metadata: JsonObject?, email: String?, providers: List<String> = emptyList()): AccountInfo {
    fun text(key: String) = (metadata?.get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }
    val isEmail = "email" in providers && "google" !in providers
    return AccountInfo(text("full_name") ?: text("name"), email?.takeIf { it.isNotBlank() }, isEmail)
}
