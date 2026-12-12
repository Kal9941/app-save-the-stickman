package com.kal9941.forca

import com.kal9941.forca.shared.auth.GuestSession
import com.kal9941.forca.shared.auth.SupabaseAuthGateway
import com.kal9941.forca.shared.config.ConfigRepository
import com.kal9941.forca.shared.core.createSupabase
import com.kal9941.forca.shared.game.GameRepository
import com.kal9941.forca.shared.game.GameState
import com.kal9941.forca.shared.profile.ProfileRepository

/** Manual dependency container, one per process (spec §8: no DI framework for four repositories). */
class AppContainer {
    val supabase = createSupabase(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY)
    val session = GuestSession(SupabaseAuthGateway(supabase))
    val config = ConfigRepository(supabase)
    val profile = ProfileRepository(supabase)
    val games = GameRepository(supabase)

    /** The finished game handed from Game to Level up/Result (in memory; lost on process death → Home). */
    var lastResult: GameState? = null
}
