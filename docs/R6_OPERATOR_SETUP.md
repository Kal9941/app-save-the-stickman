# R6 operator setup (Play Store launch)

> What the operator does outside the repository for R6 (D-47..D-51, D-44). Two blocks: **A** now, before the agent's code; **B** after the agent hands over the first signed AAB, because Play only creates the app signing key and in-app products after an upload. Never put a password, key file or JSON key in the repo or in a chat; the agent only reads key names.

## Already done
- `prod` Supabase (`jogo-forca-prod`): migrations of 2026-12-17, anonymous + Google + email providers, SMTP and code templates (`B-009`, db `PROJECT_CONTEXT.md`).
- `secrets.properties`: `forca.prod.supabaseUrl`, `forca.prod.supabaseAnonKey`, `forca.prod.googleWebClientId` filled.
- Firebase: `com.kal9941.forca` registered in `google-services.json` (Crashlytics for prod).
- 2026-12-21/22: A1 (account), A3 (app created), A4–A6 (upload key and `forca.release.*`), A9 (Pages); first AAB uploaded to Internal testing (B1 in progress).

## A — before the code
1. **Play Console account (personal, D-47).** play.google.com/console/signup with the Google account that will own the app → "Yourself" → developer name shown on the store (e.g. "Salve o Boneco") → contact email = the game's Gmail (D-49) → pay the one-time US$ 25 → identity verification (document photo) → phone verification → install the Play Console app on an Android phone and verify the device when asked. Approval can take a few days.
2. **Payments profile.** Play Console → Settings → Payments profile → create (CPF, address, bank account in Brazil). Needed to sell the nickname change (R6-07).
3. **Create the app.** Play Console → Create app: name "Salve o Boneco", default language Portuguese (Brazil) – pt-BR, **Game** (not App), Free, package `com.kal9941.forca` if asked (permanent), accept the declarations.
4. **Upload keystore** (on the PC, outside the repo):
   `keytool -genkeypair -v -keystore C:\Users\<you>\keys\forca-upload.jks -alias forca-upload -keyalg RSA -keysize 2048 -validity 10000`
   Use a strong password (keep it in a password manager); back up the `.jks` in two places (e.g. a USB stick and an encrypted cloud folder). Losing it means asking Google for an upload key reset.
5. **Release signing keys** in `secrets.properties` (git-ignored):
   `forca.release.storeFile=C:/Users/<you>/keys/forca-upload.jks` · `forca.release.storePassword=…` · `forca.release.keyAlias=forca-upload` · `forca.release.keyPassword=…`
6. **Upload key SHA-1:** `keytool -list -v -keystore C:\Users\<you>\keys\forca-upload.jks -alias forca-upload` → copy the SHA-1 line.
7. **Google Cloud (project of the Web OAuth client):**
   - APIs & Services → Credentials → Create credentials → OAuth client ID → **Android**, package `com.kal9941.forca`, SHA-1 of step 6 (lets a locally built release sign in with Google).
   - OAuth consent screen: app name "Salve o Boneco", support email and developer contact = the game's Gmail, app domain = the GitHub Pages URL (step 9) when it exists; then **Publish app** ("In production"), otherwise only test users can sign in.
   - APIs & Services → Library → enable **Google Play Android Developer API**.
   - IAM & Admin → Service accounts → create `play-purchases` (no project role) → Keys → Add key → JSON → keep the file outside the repo.
8. **Link the service account to Play.** Play Console → Users and permissions → Invite new users → the service account email → account permissions: "View app information", "View financial data", "Manage orders and subscriptions" → invite.
9. **GitHub Pages (D-49).** Done 2026-12-21: `Kal9941/salve-o-boneco`, URLs in `ROADMAP.md` `R6-03`.
10. **Production database sync.** Tell the agent "pode aplicar o R5 no prod": the agent opens the db request to apply `F-011`, `F-012`, the word batch 2 and the R6 migrations to `jogo-forca-prod` (db rule: `prod` only with the operator's word).
11. **Supabase Edge Function secret** (after the agent's db request creates the function): Supabase `prod` dashboard → Edge Functions → Secrets → `PLAY_SERVICE_ACCOUNT_JSON` = the whole JSON of step 7 (also on `dev` for the internal test).
12. **Testers (D-47).** Collect 12+ Google account emails (friends and family) willing to install from a link and keep the app for 14 days.

## B — after the first signed AAB (agent hands it over)
1. **Internal testing:** Play Console → Test and release → Testing → Internal testing → Create release → upload the `.aab` → accept Play App Signing (Google keeps the app signing key) → testers list = you (+ your phone's Google account) → roll out.
2. **App signing SHA-1:** Test and release → Setup → App signing → copy the SHA-1 of **every** app signing certificate (with quantum-ready hybrid signing there are 3: old classical, new classical, post-quantum) → Google Cloud → one more **Android** OAuth client for `com.kal9941.forca` per SHA-1 (Play-installed copies sign in with Google only after this).
3. **In-app product (R6-07):** Monetize → Products → In-app products → Create: product ID `nickname_change` (the agent uses this exact ID), name "Troca de apelido", description "Permite trocar o apelido mais uma vez.", price R$ 4,99 → Activate.
4. **License testing:** Settings → License testing → add your Google account (test purchases are not charged).
5. **App content:** Privacy policy URL; App access (how reviewers get in: guest play works; account features need Google or email); Ads: no; Content rating questionnaire (game, no violence/sex/gambling, users interact: nickname in public rankings); Target audience (13+ suggested, not designed for children); Data safety (the agent drafts the answers: account id, email, game activity, crash logs; encrypted in transit; deletion available); Data deletion URL = the `excluir-conta` page; Government apps/Financial features: no.
6. **Store listing (pt-BR, D-51):** the agent hands over title, short and full description, 512×512 icon, 1024×500 feature graphic and phone screenshots; you paste/upload them. Countries: Brazil only (Production → Countries/regions).
7. **Closed testing (D-47):** create a closed track, add the 12+ testers (email list or Google Group), share the opt-in link with the agent's invitation text; keep 12+ opted-in testers for 14 days straight.
8. **Production access:** after the 14 days, Dashboard → Apply for production (questions about the test); once approved, the agent prepares the production release.
