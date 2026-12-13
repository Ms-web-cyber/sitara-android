package com.sitara.assistant.ai

data class ChatMessage(
    val role: String,
    val content: String,
    /** data:image/...;base64,... — only for user messages on vision models */
    val imageDataUrl: String? = null
)

data class ProviderConfig(
    val baseUrl: String,
    val model: String,
    val apiKey: String?
)

class ApiException(val status: Int, override val message: String) : Exception(message)

interface LlmProvider {
    suspend fun stream(
        config: ProviderConfig,
        messages: List<ChatMessage>,
        onChunk: suspend (String) -> Unit
    ): Result<Unit>

    suspend fun complete(
        config: ProviderConfig,
        messages: List<ChatMessage>
    ): Result<String>

    suspend fun test(config: ProviderConfig): Result<String>
}
