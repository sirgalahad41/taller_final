package com.tunombre.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PeliculaDto(
    @SerializedName("episode_id") val episodeId: Int,
    val title: String,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
