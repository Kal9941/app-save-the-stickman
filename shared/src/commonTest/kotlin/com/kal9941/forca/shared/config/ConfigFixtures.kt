package com.kal9941.forca.shared.config

/** Rows exactly as `bd-jogo-forca` migration 20261211213140_core_schema.sql returns them (D-16, D-17). */
object ConfigFixtures {
    const val LEVELS_JSON = """[
      {"level":1,"min_points":0,"easy_pct":80,"medium_pct":20,"hard_pct":0,"max_hints":3},
      {"level":2,"min_points":100,"easy_pct":50,"medium_pct":40,"hard_pct":10,"max_hints":3},
      {"level":3,"min_points":300,"easy_pct":30,"medium_pct":50,"hard_pct":20,"max_hints":3},
      {"level":4,"min_points":700,"easy_pct":10,"medium_pct":50,"hard_pct":40,"max_hints":2},
      {"level":5,"min_points":1500,"easy_pct":0,"medium_pct":40,"hard_pct":60,"max_hints":2}
    ]"""
    const val RULES_JSON =
        """[{"id":true,"max_errors":5,"error_bonus":3,"max_error_bonus":15,"hint_cost":5,"min_solved_points":1,"daily_multiplier":2}]"""
    const val DIFFICULTY_JSON =
        """[{"difficulty":"easy","base_points":10},{"difficulty":"medium","base_points":20},{"difficulty":"hard","base_points":30}]"""

    val levels = listOf(
        LevelConfig(1, 0, 80, 20, 0, 3),
        LevelConfig(2, 100, 50, 40, 10, 3),
        LevelConfig(3, 300, 30, 50, 20, 3),
        LevelConfig(4, 700, 10, 50, 40, 2),
        LevelConfig(5, 1500, 0, 40, 60, 2),
    )
    val rules = GameRules(5, 3, 15, 5, 1, 2)
    val difficulty = listOf(DifficultyPoints("easy", 10), DifficultyPoints("medium", 20), DifficultyPoints("hard", 30))
    val config = GameConfig(levels, rules, difficulty)
}
