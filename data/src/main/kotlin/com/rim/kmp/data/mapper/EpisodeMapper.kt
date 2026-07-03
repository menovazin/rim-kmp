package com.rim.kmp.data.mapper

import com.rim.kmp.data.dto.EpisodeDto
import com.rim.kmp.domain.entity.Episode

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    name = name,
    episodeCode = episode,
    airDate = airDate,
    characterIds = characters.toIds(),
)
