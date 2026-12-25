package com.kal9941.forca.shared.profile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The caller's own `profiles` row (RLS: select own row only, `B-001`). Level is authoritative from the db. */
@Serializable
data class Profile(
    @SerialName("total_points") val totalPoints: Int,
    val level: Int,
    /** Words won so far (`B-004`); 0 for a new guest. */
    @SerialName("words_solved") val wordsSolved: Int = 0,
    /** A normal game in progress (F-004/`B-006`): a guest with one is warned before a D-34 switch. */
    @SerialName("has_open_game") val hasOpenGame: Boolean = false,
    /** Public nickname (F-005/`B-006`); null until chosen (guests never have one). */
    val nickname: String? = null,
    /** Free nickname changes left (F-011/`B-011`, D-44); the first choice never spends one. */
    @SerialName("nickname_changes_left") val nicknameChangesLeft: Int = 1,
    /** Points of the games finished in [monthStart]'s BRT month (R5-07, `B-012`). */
    @SerialName("month_points") val monthPoints: Int = 0,
    /** First day ("YYYY-MM-DD") of the BRT month [monthPoints] belongs to. */
    @SerialName("month_start") val monthStart: String? = null,
)

/** Something of the player's to lose (D-34). Points alone are not: without a solved word they are the welcome bonus (R6-10). */
val Profile.hasProgress: Boolean get() = wordsSolved > 0 || hasOpenGame
