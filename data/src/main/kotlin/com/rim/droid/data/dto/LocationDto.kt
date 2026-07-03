package com.rim.droid.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("type") val type: String = "",
    @SerialName("dimension") val dimension: String = "",
    @SerialName("residents") val residents: List<String> = emptyList(),
)
