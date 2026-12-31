package com.sirisdevelopment.motormind.engine

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import cnames.structs.LiteRtLmConversation
import cnames.structs.LiteRtLmEngine
import litertlm.litert_lm_conversation_config_create
import litertlm.litert_lm_conversation_config_delete
import litertlm.litert_lm_conversation_config_set_session_config
import litertlm.litert_lm_conversation_config_set_system_message
import litertlm.litert_lm_conversation_create
import litertlm.litert_lm_conversation_delete
import litertlm.litert_lm_conversation_optional_args_create
import litertlm.litert_lm_conversation_optional_args_delete
import litertlm.litert_lm_conversation_send_message
import litertlm.litert_lm_engine_create
import litertlm.litert_lm_engine_delete
import litertlm.litert_lm_engine_settings_create
import litertlm.litert_lm_engine_settings_delete
import litertlm.litert_lm_engine_settings_set_cache_dir
import litertlm.litert_lm_engine_settings_set_max_num_tokens
import litertlm.litert_lm_json_response_delete
import litertlm.litert_lm_json_response_get_string
import litertlm.litert_lm_session_config_create
import litertlm.litert_lm_session_config_delete
import litertlm.litert_lm_set_min_log_level

/** LiteRT-LM's C API from Kotlin/Native: one engine, one conversation. */
@OptIn(ExperimentalForeignApi::class)
private class IosLlmEngine(
    private val engine: CPointer<LiteRtLmEngine>,
    private val conversation: CPointer<LiteRtLmConversation>,
) : LlmEngine {
    override fun send(text: String): String {
        val message = """{"role":"user","content":[{"type":"text","text":${jsonString(text)}}]}"""
        val args = litert_lm_conversation_optional_args_create()
            ?: error("optional args could not be created")
        try {
            val response = litert_lm_conversation_send_message(conversation, message, null, args)
                ?: error("send_message returned null")
            try {
                return replyText(litert_lm_json_response_get_string(response)?.toKString().orEmpty())
            } finally {
                litert_lm_json_response_delete(response)
            }
        } finally {
            litert_lm_conversation_optional_args_delete(args)
        }
    }

    override fun close() {
        litert_lm_conversation_delete(conversation)
        litert_lm_engine_delete(engine)
    }
}

/** Warnings and errors only; the engine's info lines are many. */
private const val LOG_LEVEL_WARNING = 1

@OptIn(ExperimentalForeignApi::class)
actual fun openEngine(config: EngineConfig): LlmEngine {
    litert_lm_set_min_log_level(LOG_LEVEL_WARNING)
    val settings = litert_lm_engine_settings_create(config.modelPath, config.backend, null, null)
        ?: error("engine settings could not be created for ${config.modelPath}")
    val engine = try {
        litert_lm_engine_settings_set_max_num_tokens(settings, config.maxTokens)
        config.cacheDir?.let { litert_lm_engine_settings_set_cache_dir(settings, it) }
        litert_lm_engine_create(settings) ?: error("the engine could not load ${config.modelPath}")
    } finally {
        litert_lm_engine_settings_delete(settings)
    }
    val session = litert_lm_session_config_create() ?: error("session config could not be created")
    val convConfig = litert_lm_conversation_config_create() ?: error("conversation config could not be created")
    try {
        litert_lm_conversation_config_set_session_config(convConfig, session)
        // Plain text, as the Flutter app passes it; the parameter is named
        // system_message_json, but a JSON message here was ignored (the
        // model answered without its persona in the simulator, 2026-11-15).
        config.systemInstruction?.let { litert_lm_conversation_config_set_system_message(convConfig, it) }
        val conversation = litert_lm_conversation_create(engine, convConfig)
            ?: run { litert_lm_engine_delete(engine); error("the conversation could not be created") }
        return IosLlmEngine(engine, conversation)
    } finally {
        litert_lm_conversation_config_delete(convConfig)
        litert_lm_session_config_delete(session)
    }
}

/** [s] as a JSON string literal. */
private fun jsonString(s: String): String = buildString {
    append('"')
    for (c in s) when (c) {
        '"' -> append("\\\"")
        '\\' -> append("\\\\")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> if (c < ' ') append("\\u" + c.code.toString(16).padStart(4, '0')) else append(c)
    }
    append('"')
}
