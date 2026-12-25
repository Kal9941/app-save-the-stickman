package com.kal9941.forca.shared.guide

import com.kal9941.forca.shared.config.GameRules
import com.kal9941.forca.shared.profile.Profile
import com.kal9941.forca.shared.profile.hasProgress

/** The screens of the guide (D-70). [RankingExample] is for who has no account. */
enum class GuideStage { Play, Win, SignIn, Ranking, RankingExample, History, Done }

/** Where the guide opens. [won]: Android closed the app after the win and restored this screen. */
fun openingStage(won: Boolean): GuideStage = if (won) GuideStage.Done else GuideStage.Play

/** What comes after [stage]. Without connection nothing after the win can be shown (spec rule 7). */
fun stageAfter(stage: GuideStage, isGuest: Boolean, online: Boolean): GuideStage = when (stage) {
    GuideStage.Play -> GuideStage.Win
    GuideStage.Win -> if (!online) GuideStage.Done else if (isGuest) GuideStage.SignIn else GuideStage.Ranking
    GuideStage.SignIn -> if (isGuest) GuideStage.RankingExample else GuideStage.Ranking
    GuideStage.Ranking, GuideStage.RankingExample -> GuideStage.History
    GuideStage.History, GuideStage.Done -> GuideStage.Done
}

/** Never played (D-67). False while the server has no welcome bonus (`F-020`): the guide stays hidden there. */
fun isNewPlayer(profile: Profile, rules: GameRules): Boolean =
    rules.welcomeBonusPoints != null && profile.totalPoints == 0 && !profile.hasProgress

/** "Jogar" opens the guide. [seen] (this device) wins: Home may still show the state read before the guide ended. */
fun opensGuide(newPlayer: Boolean, seen: Boolean): Boolean = newPlayer && !seen
