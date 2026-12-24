package com.kal9941.forca.ui.language

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R
import java.util.Locale

/** The app's languages (R6-09, D-61). [tag] = the per-app language and the resource `language_tag`. */
enum class AppLanguage(val tag: String, val locale: Locale) {
    Pt("pt", Locale.forLanguageTag("pt-BR")),
    En("en", Locale.forLanguageTag("en-US")),
    Es("es", Locale.forLanguageTag("es-419")),
    ;

    companion object {
        /** Any other tag is English, like the default resources. */
        fun of(tag: String): AppLanguage = entries.firstOrNull { it.tag == tag } ?: En
    }
}

/** The language on screen: read from the resources, so it always matches the texts. */
@Composable
fun currentLanguage(): AppLanguage = AppLanguage.of(stringResource(R.string.language_tag))

/** Thousands separator of the language: 1240 → "1.240" (pt), "1,240" (en, es). */
fun number(n: Int, lang: AppLanguage): String = "%,d".format(lang.locale, n)
