package com.kal9941.forca.ui.screens.ranking

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kal9941.forca.R

/** Format strings (`%1$d …`) for the daily detail, read once from resources. */
data class DetailWords(val errorOne: String, val errorOther: String, val hintOne: String, val hintOther: String)

@Composable
fun detailWords() = DetailWords(
    stringResource(R.string.ranking_error_one),
    stringResource(R.string.ranking_error_other),
    stringResource(R.string.ranking_hint_one),
    stringResource(R.string.ranking_hint_other),
)

/** "0 erros · 0 dicas · 07:12": singular only for exactly 1 (pt-BR CLDR puts 0 in "one", B-004). */
fun dailyDetail(errors: Int, hints: Int, time: String?, words: DetailWords): String =
    listOfNotNull(
        (if (errors == 1) words.errorOne else words.errorOther).format(errors),
        (if (hints == 1) words.hintOne else words.hintOther).format(hints),
        time,
    ).joinToString(" · ")
