# R8 rules of the release build (R6-02). supabase-kt, Ktor, kotlinx.serialization, Compose, Credential Manager and
# Crashlytics bring their own rules; only what this app needs on top goes here.

# ForcaLog and Crashlytics show class names (`GoogleOutcome.Linked`, `HttpRequestException < IOException`). The code
# is public, so keeping them hides nothing.
-keepnames class com.kal9941.forca.** { *; }
-keepnames class * extends java.lang.Throwable

# Readable line numbers in Crashlytics (the plugin uploads the mapping file).
-keepattributes SourceFile,LineNumberTable
