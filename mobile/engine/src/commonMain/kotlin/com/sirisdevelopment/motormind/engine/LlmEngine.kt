package com.sirisdevelopment.motormind.engine

/**
 * An on-device language model with one conversation: the seam between the
 * shared Motormind logic and LiteRT-LM on each platform. Blocking calls; the
 * caller runs them off the main thread.
 */
interface LlmEngine : AutoCloseable {
    /**
     * Sends [text] as the person's turn and returns the model's reply as
     * plain text: the text parts of the engine's message, joined.
     */
    fun send(text: String): String
}

/** What opening an engine needs. */
data class EngineConfig(
    /** Absolute path of the `.litertlm` model file. */
    val modelPath: String,
    /** The context window in tokens; the Flutter app uses 4,096 to 8,192 by memory. */
    val maxTokens: Int = 4096,
    /** `cpu` or `gpu`; the iOS simulator has CPU only. */
    val backend: String = "cpu",
    /** The system instruction, as plain text; null for none. */
    val systemInstruction: String? = null,
    /** A writable directory for the engine's compiled caches; null for none. */
    val cacheDir: String? = null,
)

/** Opens [config]'s model; throws [IllegalStateException] when the engine cannot. */
expect fun openEngine(config: EngineConfig): LlmEngine

/**
 * The reply's text parts joined, from the engine's JSON message
 * (`{"role":"assistant","content":[...]}`), the form LiteRT-LM's C API
 * returns on iOS. Android's library returns a typed message instead.
 */
fun replyText(json: String): String =
    Regex("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").findAll(json)
        .joinToString("") { it.groupValues[1].replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\") }
