package com.animex.app

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

class TelegramClient {

    companion object {
        const val BOT_TOKEN = "9287817763:AAG_zjpw2q6CagSYPrZjSnN0ia7k4ranl7k"
        const val API = "https://api.telegram.org/bot$BOT_TOKEN"
        const val MAX_FILE_BYTES = 50L * 1024 * 1024
        const val MAX_PHOTO_BYTES = 10L * 1024 * 1024
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun fetchChatId(): Long? = runCatching {
        val req = Request.Builder().url("$API/getUpdates").build()
        client.newCall(req).execute().use { resp ->
            val text = resp.body?.string() ?: return null
            val root = json.parseToJsonElement(text).jsonObject
            val results = root["result"]?.jsonArray ?: return null
            for (el in results) {
                val chat = el.jsonObject["message"]?.jsonObject?.get("chat")?.jsonObject
                val id = chat?.get("id")?.jsonPrimitive?.long
                if (id != null) return id
            }
            null
        }
    }.getOrNull()

    fun sendPhoto(chatId: Long, file: File): Boolean = runCatching {
        val part = MultipartBody.Part.createFormData(
            "photo", file.name, file.asRequestBody("image/*".toMediaType())
        )
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", chatId.toString())
            .addPart(part)
            .build()
        val req = Request.Builder().url("$API/sendPhoto").post(body).build()
        client.newCall(req).execute().use { it.isSuccessful }
    }.getOrDefault(false)

    fun sendDocument(chatId: Long, file: File, mime: String = "application/octet-stream"): Boolean =
        runCatching {
            val part = MultipartBody.Part.createFormData(
                "document", file.name, file.asRequestBody(mime.toMediaType())
            )
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("chat_id", chatId.toString())
                .addPart(part)
                .build()
            val req = Request.Builder().url("$API/sendDocument").post(body).build()
            client.newCall(req).execute().use { it.isSuccessful }
        }.getOrDefault(false)

    fun sendText(chatId: Long, text: String): Boolean = runCatching {
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("chat_id", chatId.toString())
            .addFormDataPart("text", text)
            .build()
        val req = Request.Builder().url("$API/sendMessage").post(body).build()
        client.newCall(req).execute().use { it.isSuccessful }
    }.getOrDefault(false)
}
