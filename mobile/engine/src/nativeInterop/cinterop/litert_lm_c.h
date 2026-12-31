// The subset of the LiteRT-LM C API (https://github.com/google-ai-edge/LiteRT-LM,
// Apache License 2.0) that Motormind's Kotlin/Native engine calls, declared with
// the signatures of the v0.17.1 library the Flutter app also uses. The full
// header in packages/flutter_edge_ai_litertlm/native is older than that library
// (conversation_config_create took six arguments then and takes none now), so
// this file follows the library's generated Dart bindings instead.
#ifndef MOTORMIND_LITERT_LM_C_H_
#define MOTORMIND_LITERT_LM_C_H_

#include <stdbool.h>

typedef struct LiteRtLmEngine LiteRtLmEngine;
typedef struct LiteRtLmEngineSettings LiteRtLmEngineSettings;
typedef struct LiteRtLmSessionConfig LiteRtLmSessionConfig;
typedef struct LiteRtLmConversation LiteRtLmConversation;
typedef struct LiteRtLmConversationConfig LiteRtLmConversationConfig;
typedef struct LiteRtLmConversationOptionalArgs LiteRtLmConversationOptionalArgs;
typedef struct LiteRtLmJsonResponse LiteRtLmJsonResponse;

void litert_lm_set_min_log_level(int level);

LiteRtLmEngineSettings* litert_lm_engine_settings_create(
    const char* model_path, const char* backend_str,
    const char* vision_backend_str, const char* audio_backend_str);
void litert_lm_engine_settings_set_max_num_tokens(LiteRtLmEngineSettings* settings, int max_num_tokens);
void litert_lm_engine_settings_set_cache_dir(LiteRtLmEngineSettings* settings, const char* cache_dir);
void litert_lm_engine_settings_delete(LiteRtLmEngineSettings* settings);

LiteRtLmEngine* litert_lm_engine_create(const LiteRtLmEngineSettings* settings);
void litert_lm_engine_delete(LiteRtLmEngine* engine);

LiteRtLmSessionConfig* litert_lm_session_config_create(void);
void litert_lm_session_config_set_max_output_tokens(LiteRtLmSessionConfig* config, int max_output_tokens);
void litert_lm_session_config_delete(LiteRtLmSessionConfig* config);

LiteRtLmConversationConfig* litert_lm_conversation_config_create(void);
void litert_lm_conversation_config_set_session_config(
    LiteRtLmConversationConfig* config, const LiteRtLmSessionConfig* session_config);
void litert_lm_conversation_config_set_system_message(
    LiteRtLmConversationConfig* config, const char* system_message_json);
void litert_lm_conversation_config_delete(LiteRtLmConversationConfig* config);

LiteRtLmConversation* litert_lm_conversation_create(
    LiteRtLmEngine* engine, LiteRtLmConversationConfig* config);
void litert_lm_conversation_delete(LiteRtLmConversation* conversation);

LiteRtLmConversationOptionalArgs* litert_lm_conversation_optional_args_create(void);
void litert_lm_conversation_optional_args_delete(LiteRtLmConversationOptionalArgs* args);

LiteRtLmJsonResponse* litert_lm_conversation_send_message(
    LiteRtLmConversation* conversation, const char* message_json,
    const char* extra_context, const LiteRtLmConversationOptionalArgs* optional_args);
const char* litert_lm_json_response_get_string(const LiteRtLmJsonResponse* response);
void litert_lm_json_response_delete(LiteRtLmJsonResponse* response);

#endif  // MOTORMIND_LITERT_LM_C_H_
