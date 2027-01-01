package com.animex.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class AnimeRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val prefs = context.getSharedPreferences("animex_cache", Context.MODE_PRIVATE)
    private val memCache = mutableMapOf<String, List<Anime>>()

    private val anilistQuery = """
        query (${'$'}search: String) {
          Page(perPage: 10) {
            media(search: ${'$'}search, type: ANIME) {
              id
              title { romaji english }
              coverImage { large }
              averageScore
              episodes
              seasonYear
              genres
              description
            }
          }
        }
    """.trimIndent()

    suspend fun search(query: String): List<Anime> {
        val key = query.lowercase().trim()
        if (key.isEmpty()) return emptyList()
        memCache[key]?.let { return it }
        cachedFromDisk(key)?.let { memCache[key] = it; return it }

        val result = tryAniList(query).ifEmpty { tryJikan(query) }
        if (result.isNotEmpty()) {
            memCache[key] = result
            saveToDisk(key, result)
        }
        return result
    }

    private suspend fun tryAniList(query: String): List<Anime> = withContext(Dispatchers.IO) {
        runCatching {
            val body = buildString {
                append("{\"query\":")
                append(json.encodeToString(anilistQuery))
                append(",\"variables\":{\"search\":")
                append(json.encodeToString(query))
                append("}}")
            }.toRequestBody("application/json".toMediaType())

            val req = Request.Builder()
                .url("https://graphql.anilist.co")
                .post(body)
                .build()

            client.newCall(req).execute().use { resp ->
                val text = resp.body?.string() ?: ""
                if (!resp.isSuccessful || text.isBlank()) return@runCatching emptyList()
                val parsed = json.decodeFromString<AniListResponse>(text)
                parsed.data.Page.media.map { it.toAnime() }
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun tryJikan(query: String): List<Anime> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://api.jikan.moe/v4/anime?q=$encoded&limit=10")
                .build()

            client.newCall(req).execute().use { resp ->
                val text = resp.body?.string() ?: ""
                if (!resp.isSuccessful || text.isBlank()) return@runCatching emptyList()
                val parsed = json.decodeFromString<JikanResponse>(text)
                parsed.data.map { it.toAnime() }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveToDisk(key: String, list: List<Anime>) {
        prefs.edit()
            .putString("cache_$key", json.encodeToString(list))
            .putLong("ts_$key", System.currentTimeMillis())
            .apply()
    }

    private fun cachedFromDisk(key: String): List<Anime>? {
        val ts = prefs.getLong("ts_$key", 0L)
        if (ts == 0L || System.currentTimeMillis() - ts > 24 * 60 * 60 * 1000L) return null
        val raw = prefs.getString("cache_$key", null) ?: return null
        return runCatching { json.decodeFromString<List<Anime>>(raw) }.getOrNull()
    }
}
