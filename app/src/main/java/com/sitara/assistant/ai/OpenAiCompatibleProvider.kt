package com.sitara.assistant.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * One honest implementation for every OpenAI-compatible endpoint:
 * OpenAI, OpenRouter, Groq, Gemini's OpenAI compatibility layer, Ollama,
 * LM Studio, llama.cpp, vLLM and any custom server.
 */
class OpenAiCompatibleProvider(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
) : LlmProvider {

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    override suspend fun stream(
        config: ProviderConfig,
        messages: List<ChatMessage>,
        onChunk: suspend (String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val body = buildBody(config, messages, stream = true)
        val call = client.newCall(request(config, body))
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val text = response.body?.string().orEmpty()
                    return@withContext Result.failure(
                        ApiException(response.code, friendly(response.code, text))
                    )
                }
                val payload = response.body ?: return@withContext Result.failure(
                    ApiException(0, "Provider ne khali response bheja.")
                )
                val contentType = response.header("Content-Type").orEmpty()
                if (contentType.contains("application/json") && !contentType.contains("event-stream")) {
                    val whole = payload.string()
                    val text = extractMessage(whole)
                    if (text.isNotBlank()) onChunk(text)
                    return@withContext Result.success(Unit)
                }
                val source = payload.source()
                while (!source.exhausted()) {
                    currentCoroutineContext().ensureActive()
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val data = line.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    if (data.isEmpty()) continue
                    val chunk = runCatching {
                        JSONObject(data)
                            .optJSONArray("choices")
                            ?.optJSONObject(0)
                            ?.optJSONObject("delta")
                            ?.optString("content")
                            .orEmpty()
                    }.getOrDefault("")
                    if (chunk.isNotEmpty()) onChunk(chunk)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { call.cancel() }
        }
    }

    override suspend fun complete(
        config: ProviderConfig,
        messages: List<ChatMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val body = buildBody(config, messages, stream = false)
            client.newCall(request(config, body)).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        ApiException(response.code, friendly(response.code, text))
                    )
                }
                val content = extractMessage(text)
                if (content.isBlank()) {
                    Result.failure(ApiException(0, "Provider ne khali jawab diya."))
                } else {
                    Result.success(content)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun test(config: ProviderConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = config.baseUrl.trimEnd('/') + "/models"
            val request = Request.Builder()
                .url(url)
                .get()
                .apply { config.apiKey?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") } }
                .build()
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        ApiException(response.code, friendly(response.code, text))
                    )
                }
                val count = runCatching { JSONObject(text).optJSONArray("data")?.length() ?: 0 }.getOrDefault(0)
                Result.success(
                    if (count > 0) "Connected — $count models available." else "Connected to the server."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun request(config: ProviderConfig, body: String): Request =
        Request.Builder()
            .url(config.baseUrl.trimEnd('/') + "/chat/completions")
            .post(body.toRequestBody(jsonType))
            .apply {
                config.apiKey?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
            }
            .build()

    private fun buildBody(
        config: ProviderConfig,
        messages: List<ChatMessage>,
        stream: Boolean
    ): String {
        val root = JSONObject()
        root.put("model", config.model)
        root.put("stream", stream)
        val array = JSONArray()
        messages.forEach { message ->
            val item = JSONObject()
            item.put("role", message.role)
            if (message.role == "user" && message.imageDataUrl != null) {
                val parts = JSONArray()
                parts.put(JSONObject().put("type", "text").put("text", message.content))
                parts.put(
                    JSONObject()
                        .put("type", "image_url")
                        .put("image_url", JSONObject().put("url", message.imageDataUrl))
                )
                item.put("content", parts)
            } else {
                item.put("content", message.content)
            }
            array.put(item)
        }
        root.put("messages", array)
        return root.toString()
    }

    private fun extractMessage(raw: String): String = runCatching {
        JSONObject(raw)
            .optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            .orEmpty()
    }.getOrDefault("")

    private fun friendly(code: Int, body: String): String {
        val detail = body.take(240).replace(Regex("\\s+"), " ").trim()
        val base = when (code) {
            400 -> "Request accepted nahi hui (400). Model/format check karo."
            401, 403 -> "API key galat ya permission nahi (HTTP $code)."
            404 -> "Endpoint ya model nahi mila (404). Base URL/model check karo."
            408 -> "Provider timeout (408)."
            413 -> "Attachment bahut bada hai (413)."
            429 -> "Rate limit (429). Thodi der baad try karo."
            in 500..599 -> "Provider server error (HTTP $code)."
            else -> "Provider error (HTTP $code)."
        }
        return if (detail.isBlank()) base else "$base ${detail.take(120)}"
    }
}
