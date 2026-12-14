package com.kal9941.forca.auth

import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.kal9941.forca.shared.auth.GoogleIdTokenSource
import com.kal9941.forca.shared.auth.GoogleToken
import com.kal9941.forca.shared.auth.NoGoogleAccount
import java.security.MessageDigest
import java.util.UUID

/**
 * Google ID token through Credential Manager's "Sign in with Google" sheet (spec §6.2, approach A).
 * Built per screen from the current Activity, never kept in the container.
 */
class CredentialManagerTokenSource(private val activity: Activity, private val webClientId: String) : GoogleIdTokenSource {
    override suspend fun request(): GoogleToken? {
        val rawNonce = UUID.randomUUID().toString()
        val option = GetSignInWithGoogleOption.Builder(webClientId).setNonce(sha256Hex(rawNonce)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = try {
            CredentialManager.create(activity).getCredential(activity, request)
        } catch (e: GetCredentialCancellationException) {
            return null
        } catch (e: NoCredentialException) {
            throw NoGoogleAccount()
        } catch (e: GetCredentialException) {
            // The type says what is misconfigured (e.g. Android client/SHA-1); never the token.
            Log.w("Forca", "google credential -> ${e::class.simpleName} (${e.type})")
            throw e
        }
        val credential = result.credential
        check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "unexpected credential ${credential.type}"
        }
        return GoogleToken(GoogleIdTokenCredential.createFrom(credential.data).idToken, rawNonce)
    }
}

/** Lower-case hex SHA-256: Google gets the hash, Supabase checks it against the raw nonce. */
fun sha256Hex(value: String): String =
    MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
