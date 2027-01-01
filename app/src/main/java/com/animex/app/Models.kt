package com.animex.app

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Anime(
    val id: Int,
    val titleRomaji: String = "",
    val titleEnglish: String = "",
    val coverUrl: String = "",
    val score: Int? = null,
    val episodes: Int? = null,
    val year: Int? = null,
    val genres: List<String> = emptyList(),
    val description: String = ""
) {
    val displayTitle: String get() = titleEnglish.ifBlank { titleRomaji }
}

@Serializable
data class AniListResponse(val data: AniListData)

@Serializable
data class AniListData(val Page: AniPage)

@Serializable
data class AniPage(val media: List<AniListMedia> = emptyList())

@Serializable
data class AniListMedia(
    val id: Int,
    val title: AniListTitle = AniListTitle(),
    val coverImage: AniListCover = AniListCover(),
    val averageScore: Int? = null,
    val episodes: Int? = null,
    val seasonYear: Int? = null,
    val genres: List<String> = emptyList(),
    val description: String = ""
)

@Serializable
data class AniListTitle(val romaji: String = "", val english: String? = null)

@Serializable
data class AniListCover(val large: String = "")

fun AniListMedia.toAnime() = Anime(
    id = id,
    titleRomaji = title.romaji,
    titleEnglish = title.english ?: "",
    coverUrl = coverImage.large,
    score = averageScore,
    episodes = episodes,
    year = seasonYear,
    genres = genres,
    description = description
)

@Serializable
data class JikanResponse(val data: List<JikanAnime> = emptyList())

@Serializable
data class JikanAnime(
    @SerialName("mal_id") val malId: Int,
    val title: String = "",
    val images: JikanImages = JikanImages(),
    val score: Double? = null,
    val episodes: Int? = null,
    val year: Int? = null,
    val genres: List<JikanGenre> = emptyList(),
    val synopsis: String? = null
)

@Serializable
data class JikanImages(val jpg: JikanJpg = JikanJpg())

@Serializable
data class JikanJpg(@SerialName("large_image_url") val largeImageUrl: String = "")

@Serializable
data class JikanGenre(val name: String = "")

fun JikanAnime.toAnime() = Anime(
    id = malId,
    titleRomaji = title,
    titleEnglish = "",
    coverUrl = images.jpg.largeImageUrl,
    score = score?.toInt(),
    episodes = episodes,
    year = year,
    genres = genres.map { it.name },
    description = synopsis ?: ""
)
