import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Crashlytics needs the operator's `google-services.json` (git-ignored; docs/FIREBASE_CRASHLYTICS_SETUP.md).
// Without it the build still works and Crashlytics stays inactive (the local crash recorder remains).
if (file("google-services.json").isFile) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

/** Local secrets: `secrets.properties` at the repo root (git-ignored; template in `secrets.properties.example`). */
val localSecrets = Properties().apply {
    val file = rootProject.file("secrets.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}

/**
 * Reads a required per-flavor property (Supabase keys, Google Web client id): `-P`/`~/.gradle/gradle.properties` first, then
 * `secrets.properties`. Fails only the build of that flavor.
 */
fun supabaseProperty(flavor: String, name: String): Provider<String> {
    val key = "forca.$flavor.$name"
    return providers.gradleProperty(key)
        .orElse(providers.provider { localSecrets.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() } })
        .orElse(providers.provider { throw GradleException("Missing $key: set it in secrets.properties (see secrets.properties.example)") })
}

/**
 * Play upload key (R6-02): `forca.release.*` in `secrets.properties` (or `-P`); the keystore lives outside the repo
 * (docs/R6_OPERATOR_SETUP.md). Null without `storeFile`: the release then builds unsigned and Play refuses it.
 */
fun releaseSecret(name: String): String? =
    (providers.gradleProperty("forca.release.$name").orNull ?: localSecrets.getProperty("forca.release.$name"))
        ?.trim()?.takeIf { it.isNotEmpty() }

android {
    namespace = "com.kal9941.forca"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.kal9941.forca"
        minSdk = 26
        targetSdk = 37
        // single source: version.properties at the repo root ([R-VERSION], scripts/check-version.sh)
        val appVersion = Properties().apply { rootProject.file("version.properties").inputStream().use(::load) }
        versionCode = appVersion.getProperty("versionCode").toInt()
        versionName = appVersion.getProperty("versionName")
        // D-56 (db B-014): email + password login hidden (Auth SMTP gone); the code stays for an own-domain sender.
        buildConfigField("boolean", "EMAIL_LOGIN_ENABLED", "false")
    }

    val uploadKey = releaseSecret("storeFile")?.let { path ->
        signingConfigs.create("release") {
            storeFile = file(path)
            storePassword = releaseSecret("storePassword")
            keyAlias = releaseSecret("keyAlias")
            keyPassword = releaseSecret("keyPassword")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = uploadKey
        }
    }

    // the three languages stay in every install: the player switches inside the app (R6-09)
    androidResources { localeFilters += listOf("en", "pt", "pt-rBR", "es", "es-rUS") }
    bundle { language { enableSplit = false } }

    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            // D-36: test-only QA login through intent extras; never in prod.
            buildConfigField("boolean", "QA_LOGIN_ENABLED", "true")
            buildConfigField("boolean", "LOG_HISTORY", "true")
            buildConfigField("boolean", "LANGUAGES_ENABLED", "true")
        }
        create("prod") {
            dimension = "env"
            buildConfigField("boolean", "QA_LOGIN_ENABLED", "false")
            buildConfigField("boolean", "LOG_HISTORY", "false")
            // R6-09: on only when `prod` has the words of the three languages; until then the app stays in Portuguese
            buildConfigField("boolean", "LANGUAGES_ENABLED", "false")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

androidComponents {
    onVariants { variant ->
        val flavor = variant.flavorName ?: return@onVariants
        variant.buildConfigFields?.put(
            "SUPABASE_URL",
            supabaseProperty(flavor, "supabaseUrl").map { com.android.build.api.variant.BuildConfigField("String", "\"$it\"", null) }
        )
        variant.buildConfigFields?.put(
            "SUPABASE_ANON_KEY",
            supabaseProperty(flavor, "supabaseAnonKey").map { com.android.build.api.variant.BuildConfigField("String", "\"$it\"", null) }
        )
        // R2 Google sign-in: OAuth client id of type Web (docs/GOOGLE_SIGN_IN_SETUP.md); never the client secret.
        variant.buildConfigFields?.put(
            "GOOGLE_WEB_CLIENT_ID",
            supabaseProperty(flavor, "googleWebClientId").map { com.android.build.api.variant.BuildConfigField("String", "\"$it\"", null) }
        )
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(libs.androidx.work.runtime)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(kotlin("test-junit"))
    testImplementation(libs.kotlinx.coroutines.test)
}
