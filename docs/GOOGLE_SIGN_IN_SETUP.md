# Google sign-in setup (R2, `dev`)

> What the app needs so "Entrar com Google" works on the `dev` build (spec `docs/superpowers/specs/2026-12-13-r2-accounts-rankings-design.md` §3, §9). Done once by the operator, outside the repository. Only the **Web** client id goes into `secrets.properties`.

## Values for this project

| Item | Value |
|---|---|
| Android package (`dev` flavor) | `com.kal9941.forca.dev` |
| Debug keystore SHA-1 (this machine, `~/.android/debug.keystore`) | `A5:FD:1E:DE:85:31:AA:CC:46:84:B5:E2:E9:ED:D2:F3:4F:58:E6:2D` |
| `secrets.properties` key | `forca.dev.googleWebClientId` |

Re-read the SHA-1 at any time (the debug keystore is per machine: an APK built on another computer needs that computer's SHA-1 added too):

```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android | grep SHA1
```

## 1. Google Cloud project and consent screen

1. Open https://console.cloud.google.com/ and pick (or create) the project for the game, e.g. "Salve o Boneco".
2. **APIs & Services → OAuth consent screen** (Google Auth Platform → Branding / Audience):
   - User type **External**; app name "Salve o Boneco"; support and developer email = yours.
   - Scopes: the defaults (`openid`, `email`, `profile`) are enough.
   - While the app is in **Testing**, only listed users can sign in: **Audience → Test users → Add** every Google account that will test (yours, testers). Publishing the consent screen is an R5 step.

## 2. OAuth client — Web application (this id goes into the app)

1. **APIs & Services → Credentials → Create credentials → OAuth client ID**.
2. Application type **Web application**, name "Forca dev — web".
3. No redirect URI is needed for native sign-in (the app sends an ID token, not a browser redirect).
4. Create, then copy the **Client ID** (`…apps.googleusercontent.com`). The client secret is not used by the app.

## 3. OAuth client — Android (no value goes into the app)

1. **Create credentials → OAuth client ID → Android**, name "Forca dev — android".
2. Package name `com.kal9941.forca.dev`; SHA-1 from the table above.
3. Create. Nothing to copy: Google only uses it to accept sign-ins from an app with that package and signature. Without it, the account picker fails with a "developer error" / no credential.

## 4. Supabase `dev`

1. Dashboard → **Authentication → Sign In / Providers → Google**: enabled (already on, `F-004`).
2. **Client IDs**: the **Web** client id from step 2 (the token's audience). Client secret: the Web client's secret (only used by browser sign-in; harmless to fill).
3. Leave "Skip nonce checks" **off**: the app sends a nonce.
4. Manual identity linking stays on (Authentication → Sign In / Providers → "Allow manual linking"), so a guest becomes the Google user and keeps their progress.

## 5. The app

1. In `secrets.properties` (git-ignored), fill in: `forca.dev.googleWebClientId=<the Web client id from step 2>`.
2. Tell the agent: plan 1 Task 3 (Google UI) starts from here; the build reads the value into `BuildConfig.GOOGLE_WEB_CLIENT_ID`.

## Troubleshooting

| Symptom on the phone | Usual cause |
|---|---|
| Picker never opens / "no credential" | Android client missing or wrong SHA-1/package; the Google account is not a test user |
| Picker works, then "Não deu pra entrar com Google" | Supabase Google provider has a different Web client id than `secrets.properties` |
| Works on one computer's build only | Add the other computer's debug SHA-1 to the Android client (step 3) |
| Release / Play build (R5) | New Android client for `com.kal9941.forca` with the Play app-signing SHA-1 — R5-02 |
