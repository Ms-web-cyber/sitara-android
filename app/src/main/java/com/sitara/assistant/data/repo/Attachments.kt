package com.sitara.assistant.data.repo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

data class MessageAttachment(
    val name: String,
    val mime: String,
    val text: String = "",
    val imagePath: String = ""
) {
    fun toJson(): String = JSONObject()
        .put("name", name)
        .put("mime", mime)
        .put("text", text)
        .put("imagePath", imagePath)
        .toString()

    fun dataUrl(): String? {
        if (imagePath.isBlank()) return null
        val file = File(imagePath)
        if (!file.exists()) return null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    companion object {
        fun fromJson(raw: String): MessageAttachment? {
            if (raw.isBlank()) return null
            return runCatching {
                val json = JSONObject(raw)
                MessageAttachment(
                    name = json.optString("name"),
                    mime = json.optString("mime"),
                    text = json.optString("text"),
                    imagePath = json.optString("imagePath")
                )
            }.getOrNull()
        }
    }
}

object Attachments {

    private const val MAX_TEXT = 180_000

    suspend fun process(context: Context, uri: Uri): Result<MessageAttachment> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri).orEmpty()
                val name = displayName(context, uri)
                val lower = name.lowercase()

                if (mime.startsWith("image/")) {
                    val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        ?: return@withContext Result.failure(IllegalStateException("Image read nahi hui."))
                    val path = saveBitmap(context, bitmap)
                    return@withContext Result.success(MessageAttachment(name, "image/jpeg", imagePath = path))
                }

                if (mime == "application/pdf" || lower.endsWith(".pdf")) {
                    val bitmap = renderPdf(context, uri)
                        ?: return@withContext Result.failure(IllegalStateException("PDF render nahi hui."))
                    val path = saveBitmap(context, bitmap)
                    return@withContext Result.success(MessageAttachment(name, "image/jpeg", imagePath = path))
                }

                val textLike = mime.startsWith("text/") || mime == "application/json" ||
                    lower.endsWith(".md") || lower.endsWith(".txt") || lower.endsWith(".json") ||
                    lower.endsWith(".csv") || lower.endsWith(".log") || lower.endsWith(".kt") ||
                    lower.endsWith(".js") || lower.endsWith(".py")
                if (textLike) {
                    val text = resolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                        val builder = StringBuilder()
                        var line = reader.readLine()
                        while (line != null && builder.length < MAX_TEXT) {
                            builder.appendLine(line)
                            line = reader.readLine()
                        }
                        builder.toString().take(MAX_TEXT)
                    }.orEmpty()
                    return@withContext Result.success(
                        MessageAttachment(name, mime.ifBlank { "text/plain" }, text = text)
                    )
                }

                Result.failure(
                    IllegalStateException("Ye file type abhi support nahi hai. Image, PDF ya text file bhejo.")
                )
            } catch (e: Exception) {
                Result.failure(IllegalStateException(e.message ?: "Attachment read nahi hui."))
            }
        }

    private fun displayName(context: Context, uri: Uri): String {
        var name = "attachment"
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) name = cursor.getString(index) ?: "attachment"
            }
        }
        return name
    }

    private fun saveBitmap(context: Context, source: Bitmap): String {
        val max = 1_280
        val scale = minOf(1f, max.toFloat() / maxOf(source.width, source.height).coerceAtLeast(1))
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(source, (source.width * scale).toInt(), (source.height * scale).toInt(), true)
        } else {
            source
        }
        val directory = File(context.filesDir, "attachments").apply { mkdirs() }
        val file = File(directory, "${UUID.randomUUID()}.jpg")
        file.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 84, it) }
        if (scaled !== source) scaled.recycle()
        source.recycle()
        return file.absolutePath
    }

    private fun renderPdf(context: Context, uri: Uri): Bitmap? {
        val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
        return descriptor.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount == 0) {
                    null
                } else {
                    renderer.openPage(0).use { page ->
                        val pageWidth = page.width.coerceAtLeast(1)
                        val width = minOf(1_600, pageWidth * 2)
                        val height = (width.toFloat() / pageWidth * page.height)
                            .toInt()
                            .coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(android.graphics.Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        }
    }

    fun bitmapToJpegBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 84, stream)
        return "data:image/jpeg;base64," + Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }
}
