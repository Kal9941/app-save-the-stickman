package com.kal9941.forca.ui.language

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import com.kal9941.forca.R
import com.kal9941.forca.shared.core.ForcaLog

/**
 * While the languages are off ([enabled] false, `prod` until the words exist) the app is held in Portuguese.
 * Nothing is saved, so turning them on needs no undo and never touches a language the player chose.
 */
fun heldLanguage(enabled: Boolean): AppLanguage? = if (enabled) null else AppLanguage.Pt

/** Only the language: every other value stays the phone's. */
fun AppLanguage.override(): Configuration = Configuration().also { it.setLocale(locale) }

/** Texts outside the activity: before Android 13 the application context keeps the phone's language, not the app's. */
fun Context.inAppLanguage(enabled: Boolean): Context =
    heldLanguage(enabled)?.let { createConfigurationContext(it.override()) } ?: ContextCompat.getContextForLanguage(this)

/** The language to play in: the one the texts are in, so words and screen never differ. */
fun Context.playLanguage(enabled: Boolean): AppLanguage = AppLanguage.of(inAppLanguage(enabled).getString(R.string.language_tag))

/** Settings › "Idioma": saved by the system (Android 13+) or AppCompat; the screen is rebuilt in [lang]. */
fun chooseLanguage(lang: AppLanguage) {
    ForcaLog.event("settings", "language", lang.tag)
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang.tag))
}
