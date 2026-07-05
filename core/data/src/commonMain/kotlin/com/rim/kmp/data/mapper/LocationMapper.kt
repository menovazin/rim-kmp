package com.rim.kmp.data.mapper

import com.rim.kmp.data.dto.LocationDto
import com.rim.kmp.domain.entity.Location

fun LocationDto.toDomain(): Location = Location(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentIds = residents.toIds(),
)
