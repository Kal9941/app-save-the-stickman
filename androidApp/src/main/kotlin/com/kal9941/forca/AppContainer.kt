package com.kal9941.forca

import com.kal9941.forca.shared.auth.GuestSession
import com.kal9941.forca.shared.auth.SupabaseAuthGateway
import com.kal9941.forca.shared.config.ConfigRepository
import com.kal9941.forca.shared.core.createSupabase
import com.kal9941.forca.shared.profile.ProfileRepository

/** Manual dependency container, one per process (spec §8: no DI framework for four repositories). */
class AppContainer {
    val supabase = createSupabase(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
    val session = GuestSession(SupabaseAuthGateway(supabase))
    val config = ConfigRepository(supabase)
    val profile = ProfileRepository(supabase)
}
