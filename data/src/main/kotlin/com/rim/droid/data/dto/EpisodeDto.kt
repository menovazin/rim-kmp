package com.rim.droid.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EpisodeDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("air_date") val airDate: String = "",
    @SerialName("episode") val episode: String = "",
    @SerialName("characters") val characters: List<String> = emptyList(),
)
