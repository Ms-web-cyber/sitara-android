package com.sitara.assistant.agent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Sends a real MCP `initialize` JSON-RPC handshake so "Test" means something.
 * Tool execution is intentionally not implemented in version 1.
 */
object McpTester {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json".toMediaType()

    private val handshake = JSONObject()
        .put("jsonrpc", "2.0")
        .put("id", 1)
        .put("method", "initialize")
        .put(
            "params",
            JSONObject()
                .put("protocolVersion", "2025-03-26")
                .put("capabilities", JSONObject())
                .put(
                    "clientInfo",
                    JSONObject().put("name", "Sitara").put("version", "1.0.0")
                )
        )
        .toString()

    suspend fun test(url: String, token: String?): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .post(handshake.toRequestBody(mediaType))
                .header("Accept", "application/json, text/event-stream")
                .apply { token?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") } }
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("MCP handshake failed (HTTP ${response.code}).")
                    )
                }
                val json = runCatching { JSONObject(body) }.getOrNull()
                val server = json?.optJSONObject("result")?.optJSONObject("serverInfo")
                val name = server?.optString("name").orEmpty()
                val version = server?.optString("version").orEmpty()
                val message = if (name.isNotBlank()) {
                    "Handshake OK — ${name.ifBlank { "MCP server" }}${if (version.isNotBlank()) " v$version" else ""}."
                } else {
                    "Handshake OK — server replied with JSON-RPC."
                }
                Result.success(message)
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "MCP connection failed."))
        }
    }
}
