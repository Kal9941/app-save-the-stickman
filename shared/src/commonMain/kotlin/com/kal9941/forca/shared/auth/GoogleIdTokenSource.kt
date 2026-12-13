package com.kal9941.forca.shared.auth

/** A Google ID token from the account picker; [rawNonce] is the nonce whose hash went into the request. */
data class GoogleToken(val idToken: String, val rawNonce: String?) {
    override fun toString() = "GoogleToken(***)" // never log the token
}

/** Supplies a Google ID token (Android: Credential Manager, needs an Activity, so it lives in `androidApp`). */
interface GoogleIdTokenSource {
    /** The picked account's token, or null when the user dismissed the picker. Throws [NoGoogleAccount]. */
    suspend fun request(): GoogleToken?
}

/** No Google account on the device to pick from. */
class NoGoogleAccount : Exception("no Google account")

/** Supabase Auth error code: the Google identity already has its own user (D-34 switch, never merge). */
const val IDENTITY_IN_USE = "identity_already_exists"
