package com.sirisdevelopment.motormind.engine

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.LogSeverity
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.EngineConfig as LiteRtEngineConfig

/** LiteRT-LM's Android library (litertlm-android): one engine, one conversation. */
private class AndroidLlmEngine(
    private val engine: Engine,
    private val conversation: Conversation,
) : LlmEngine {
    override fun send(text: String): String = textOf(conversation.sendMessage(text))

    override fun close() {
        conversation.close()
        engine.close()
    }
}

actual fun openEngine(config: EngineConfig): LlmEngine {
    // Warnings and errors only, as on iOS; the engine's info lines are many.
    Engine.setNativeMinLogSeverity(LogSeverity.WARNING)
    val backend = when (config.backend) {
        "cpu" -> Backend.CPU()
        "gpu" -> Backend.GPU()
        else -> error("unknown backend ${config.backend}")
    }
    val engine = Engine(
        LiteRtEngineConfig(
            modelPath = config.modelPath,
            backend = backend,
            maxNumTokens = config.maxTokens,
            cacheDir = config.cacheDir,
        ),
    )
    try {
        engine.initialize()
    } catch (e: Exception) {
        engine.close()
        throw IllegalStateException("the engine could not load ${config.modelPath}: ${e.message}", e)
    }
    return try {
        // The library sends the instruction as the conversation's first
        // (system) message, built from plain text.
        val conversation = engine.createConversation(
            ConversationConfig(systemInstruction = config.systemInstruction?.let { Contents.of(it) }),
        )
        AndroidLlmEngine(engine, conversation)
    } catch (e: Exception) {
        engine.close()
        throw IllegalStateException("the conversation could not be created: ${e.message}", e)
    }
}

/** The reply's text parts joined; images, audio and tool calls are not part of the reply text. */
internal fun textOf(message: Message): String =
    message.contents.contents.filterIsInstance<Content.Text>().joinToString("") { it.text }
