package com.rim.droid.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InfoDto(
    @SerialName("count") val count: Int = 0,
    @SerialName("pages") val pages: Int = 0,
    @SerialName("next") val next: String? = null,
    @SerialName("prev") val prev: String? = null,
)

@Serializable
data class PagedResponseDto<T>(
    @SerialName("info") val info: InfoDto = InfoDto(),
    @SerialName("results") val results: List<T> = emptyList(),
)
