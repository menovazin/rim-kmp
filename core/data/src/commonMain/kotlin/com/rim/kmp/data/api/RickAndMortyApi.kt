package com.rim.kmp.data.api

import com.rim.kmp.data.dto.CharacterDto
import com.rim.kmp.data.dto.EpisodeDto
import com.rim.kmp.data.dto.LocationDto
import com.rim.kmp.data.dto.PagedResponseDto

interface RickAndMortyApi {

    suspend fun getCharacters(page: Int): PagedResponseDto<CharacterDto>

    suspend fun getCharacter(id: Int): CharacterDto

    suspend fun getEpisodes(page: Int): PagedResponseDto<EpisodeDto>

    suspend fun getEpisode(id: Int): EpisodeDto

    suspend fun getLocations(page: Int): PagedResponseDto<LocationDto>

    suspend fun getLocation(id: Int): LocationDto
}
