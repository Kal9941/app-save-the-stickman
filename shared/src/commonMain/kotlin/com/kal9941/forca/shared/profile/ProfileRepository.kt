package com.kal9941.forca.shared.profile

import com.kal9941.forca.shared.core.AppError
import com.kal9941.forca.shared.core.timed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class ProfileRepository(private val client: SupabaseClient) {
    /**
     * RLS returns only the caller's row, so no filter is needed. No row means the session belongs to a
     * user the db no longer knows (e.g. dev reset): reported as [AppError.Unauthorized] so it is replaced.
     */
    suspend fun mine(): Profile = timed("select", "profiles") {
        client.from("profiles").select(Columns.list("total_points", "level", "words_solved", "has_open_game")).decodeSingleOrNull<Profile>()
            ?: throw AppError.Unauthorized
    }
}
