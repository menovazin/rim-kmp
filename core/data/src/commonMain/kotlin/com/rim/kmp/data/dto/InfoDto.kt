package com.rim.kmp.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InfoDto(
    @SerialName("count") val count: Int,
    @SerialName("pages") val pages: Int,
    @SerialName("next") val next: String? = null,
    @SerialName("prev") val prev: String? = null,
)

@Serializable
data class PagedResponseDto<T>(
    @SerialName("info") val info: InfoDto,
    @SerialName("results") val results: List<T>,
)
