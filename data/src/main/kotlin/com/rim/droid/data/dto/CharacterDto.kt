package com.rim.droid.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CharacterDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("species") val species: String = "",
    @SerialName("type") val type: String = "",
    @SerialName("gender") val gender: String = "",
    @SerialName("image") val image: String = "",
    @SerialName("origin") val origin: NamedRefDto = NamedRefDto(),
    @SerialName("location") val location: NamedRefDto = NamedRefDto(),
    @SerialName("episode") val episode: List<String> = emptyList(),
)

@Serializable
data class NamedRefDto(
    @SerialName("name") val name: String = "",
    @SerialName("url") val url: String = "",
)
