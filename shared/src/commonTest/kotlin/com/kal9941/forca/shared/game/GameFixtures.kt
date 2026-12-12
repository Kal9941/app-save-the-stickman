package com.kal9941.forca.shared.game

/** GameState samples shaped like bd-jogo-forca PROJECT_CONTEXT §8 (B-002, B-004). */
object GameFixtures {
    private const val GUESSED =
        """[{"letter":"M","hit":true},{"letter":"A","hit":true},{"letter":"R","hit":true},{"letter":"E","hit":false},{"letter":"O","hit":false}]"""

    fun inProgress(resumed: Boolean = false, hintsAvailable: Int = 2, hints: String = """["Tem muitas sementes por dentro"]""") =
        """{"gameId":7,"status":"in_progress","masked":"MARA___Á","category":"Fruta","difficulty":"medium",""" +
            """"errorsLeft":3,"maxErrors":5,"guessedLetters":$GUESSED,"hintsShown":$hints,""" +
            """"hintsAvailable":$hintsAvailable,"hintCost":5,"resumed":$resumed}"""

    val won =
        """{"gameId":7,"status":"won","masked":"MARACUJÁ","category":"Fruta","difficulty":"medium","errorsLeft":3,""" +
            """"maxErrors":5,"guessedLetters":$GUESSED,"hintsShown":["Tem muitas sementes por dentro"],"hintsAvailable":2,""" +
            """"hintCost":5,"word":"MARACUJÁ","breakdown":{"base":20,"errorBonus":9,"hintPenalty":5,"total":24},""" +
            """"profile":{"totalPoints":164,"level":2,"leveledUp":false,"wordsSolved":23}}"""

    val lostWithHyphen =
        """{"gameId":8,"status":"lost","masked":"GUARDA-CHUVA","category":"Objeto","difficulty":"hard","errorsLeft":0,""" +
            """"maxErrors":5,"guessedLetters":[],"hintsShown":[],"hintsAvailable":3,"hintCost":5,"word":"GUARDA-CHUVA",""" +
            """"breakdown":{"base":0,"errorBonus":0,"hintPenalty":0,"total":0},""" +
            """"profile":{"totalPoints":140,"level":2,"leveledUp":false,"wordsSolved":22}}"""

    val leveledUp = won.replace(
        """"profile":{"totalPoints":164,"level":2,"leveledUp":false,"wordsSolved":23}""",
        """"profile":{"totalPoints":312,"level":3,"leveledUp":true,"wordsSolved":30}""",
    )
}
