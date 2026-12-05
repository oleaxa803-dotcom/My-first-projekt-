plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val geckoVersion = providers.gradleProperty("GECKOVIEW_VERSION").get()

android {
    namespace = "pl.example.focusextensions"
    compileSdk = 35

    defaultConfig {
        applicationId = "pl.example.focusextensions"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-alpha1"
    }
}

dependencies {
    implementation("org.mozilla.geckoview:geckoview:$geckoVersion")
    implementation("androidx.core:core-ktx:1.16.0")
}
