import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

// The shared core: the deterministic finance math (ported from the Flutter
// app's pure-Dart vehicle_finance package) and, next, the model contracts.
// No UI and no inference engine here; those live in their own modules.
kotlin {
    jvm()
    android {
        namespace = "com.sirisdevelopment.motormind.core"
        compileSdk = 37
        minSdk = 24
        withHostTestBuilder { }
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "MotormindCore"
            isStatic = true
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
