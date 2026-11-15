package com.sirisdevelopment.motormind.engine

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.TimeSource
import platform.Foundation.NSFileManager
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSTemporaryDirectory

/**
 * Loads the real model in the iOS simulator and asks it for one short reply:
 * the proof that Kotlin/Native reaches LiteRT-LM on iOS. Needs a model file;
 * without one it says so and passes.
 */
class EngineSmokeTest {
    @Test fun theModelAnswersFromKotlinOnIos() {
        val path = NSProcessInfo.processInfo.environment["MOTORMIND_MODEL"] as String?
        if (path == null || !NSFileManager.defaultManager.fileExistsAtPath(path)) {
            println("engine smoke: no model at $path; skipped")
            return
        }
        val clock = TimeSource.Monotonic.markNow()
        openEngine(EngineConfig(modelPath = path, maxTokens = 2048, cacheDir = NSTemporaryDirectory())).use { engine ->
            val loaded = clock.elapsedNow()
            val json = engine.send("Reply with one short sentence about cars.")
            val text = replyText(json)
            println("engine smoke: loaded in $loaded, replied in ${clock.elapsedNow() - loaded}: $text")
            assertTrue(text.isNotBlank(), "empty reply: $json")
        }
    }
}
