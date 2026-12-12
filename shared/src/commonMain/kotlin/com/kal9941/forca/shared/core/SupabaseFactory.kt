package com.kal9941.forca.shared.core

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/** The app's only Supabase client: anon key only ([R-SEC]); session persisted by Auth's default storage. */
fun createSupabase(url: String, anonKey: String): SupabaseClient =
    createSupabaseClient(supabaseUrl = url, supabaseKey = anonKey) {
        install(Auth)
        install(Postgrest)
    }
