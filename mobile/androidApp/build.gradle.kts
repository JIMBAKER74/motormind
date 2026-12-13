import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// The Android host: one Activity showing the shared MotormindScreen. AGP 9
// compiles Kotlin itself, so no Kotlin Android plugin is applied.
android {
    namespace = "com.sirisdevelopment.motormind.kmp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.sirisdevelopment.motormind.kmp"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        // litertlm-android ships arm64-v8a and x86_64 only.
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
}
