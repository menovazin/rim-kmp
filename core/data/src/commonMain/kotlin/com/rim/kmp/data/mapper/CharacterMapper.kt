package com.rim.kmp.data.mapper

import com.rim.kmp.data.dto.CharacterDto
import com.rim.kmp.domain.entity.Character

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    image = image,
    origin = origin.name,
    location = location.name,
    episodeIds = episode.toIds(),
)
