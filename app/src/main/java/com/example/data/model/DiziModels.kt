package com.example.data.model

data class Series(
    val id: String,
    val title: String,
    val originalTitle: String,
    val description: String,
    val posterUrl: String,
    val backdropUrl: String,
    val rating: Double,
    val year: Int,
    val genres: List<String>,
    val seasons: List<Season>,
    val creator: String,
    val cast: List<String>,
    val status: String = "Devam Ediyor"
)

data class Season(
    val seasonNumber: Int,
    val episodes: List<Episode>
)

data class Episode(
    val episodeNumber: Int,
    val title: String,
    val overview: String,
    val durationMinutes: Int,
    val videoUrl: String, // Mock streaming URL / Trailer link
    val releaseDate: String = ""
)
