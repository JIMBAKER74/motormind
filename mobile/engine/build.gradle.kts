import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

// The on-device model engine. iOS calls LiteRT-LM's C API through cinterop,
// linked against the same prebuilt library the Flutter app bundles (cached by
// its build hook under ~/Library/Caches/flutter_gemma/native/). Android uses
// Google's com.google.ai.edge.litertlm:litertlm-android library, the same
// LiteRT-LM release (0.17.1) packaged as an AAR with its own Kotlin API.
val home: String = System.getProperty("user.home")
val nativeCache = "$home/Library/Caches/flutter_gemma/native"
val libDirs = mapOf(
    "iosSimulatorArm64" to providers.gradleProperty("litertlm.iosSimulatorArm64.dir").getOrElse("$nativeCache/ios_sim_arm64"),
    "iosArm64" to providers.gradleProperty("litertlm.iosArm64.dir").getOrElse("$nativeCache/ios_arm64"),
)

kotlin {
    android {
        namespace = "com.sirisdevelopment.motormind.engine"
        compileSdk = 37
        minSdk = 26
        withHostTestBuilder { }
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        val libDir = libDirs.getValue(target.name)
        target.compilations.getByName("main").cinterops.create("litertlm") {
            definitionFile.set(project.file("src/nativeInterop/cinterop/litertlm.def"))
            includeDirs(project.file("src/nativeInterop/cinterop"))
        }
        target.binaries.all {
            linkerOpts("-L$libDir", "-lLiteRtLm", "-rpath", libDir)
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.litertlm.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// The smoke test loads a real model when one is named; without it the test
// says so and passes. The simulator passes SIMCTL_CHILD_* variables to the app.
val modelPath = providers.gradleProperty("motormind.model")
    .getOrElse("$home/models/motormind/gemma-4-E2B-it.litertlm")
tasks.withType<KotlinNativeSimulatorTest>().configureEach {
    environment("SIMCTL_CHILD_MOTORMIND_MODEL", modelPath)
}
