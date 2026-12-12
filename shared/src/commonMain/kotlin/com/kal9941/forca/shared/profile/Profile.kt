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
)
