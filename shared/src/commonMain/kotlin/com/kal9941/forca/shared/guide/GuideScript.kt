package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.game.Difficulty
import com.kal9941.forca.shared.practice.PracticeWord

/**
 * The fixed word of the guided first game (R6-10, D-68). [letter] opens more than one position; [mistake] is not in
 * the word. Word content, like the practice pack: never an online word (D-24, db `F-021`).
 */
data class GuideScript(val word: PracticeWord, val letter: Char, val mistake: Char)

private val scripts = mapOf(
    "pt" to GuideScript(
        PracticeWord(
            "Frutas", "MAÇÃ", Difficulty.Easy,
            listOf("Nasce em árvore e cabe na mão.", "Pode ser vermelha ou verde.", "A bruxa deu uma para a Branca de Neve."),
        ),
        letter = 'A', mistake = 'E',
    ),
    "en" to GuideScript(
        PracticeWord(
            "Fruits", "APPLE", Difficulty.Easy,
            listOf("Grows on a tree and fits in your hand.", "It can be red or green.", "They say one a day keeps the doctor away."),
        ),
        letter = 'P', mistake = 'O',
    ),
    "es" to GuideScript(
        PracticeWord(
            "Animales", "ARAÑA", Difficulty.Easy,
            listOf("Es pequeña y vive en los rincones.", "Tiene ocho patas.", "Teje una tela para atrapar su comida."),
        ),
        letter = 'A', mistake = 'E',
    ),
)

/** Any other language is English, like the texts. */
fun guideScript(language: String): GuideScript = scripts[language] ?: scripts.getValue("en")
