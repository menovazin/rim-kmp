package com.rim.droid.data.api

import com.rim.droid.data.dto.CharacterDto
import com.rim.droid.data.dto.EpisodeDto
import com.rim.droid.data.dto.LocationDto
import com.rim.droid.data.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class RickAndMortyApiImpl(
    private val client: HttpClient,
) : RickAndMortyApi {

    override suspend fun getCharacters(page: Int): PagedResponseDto<CharacterDto> =
        client.get("character") {
            parameter("page", page)
        }.body()

    override suspend fun getCharacter(id: Int): CharacterDto =
        client.get("character/$id").body()

    override suspend fun getEpisodes(page: Int): PagedResponseDto<EpisodeDto> =
        client.get("episode") {
            parameter("page", page)
        }.body()

    override suspend fun getEpisode(id: Int): EpisodeDto =
        client.get("episode/$id").body()

    override suspend fun getLocations(page: Int): PagedResponseDto<LocationDto> =
        client.get("location") {
            parameter("page", page)
        }.body()

    override suspend fun getLocation(id: Int): LocationDto =
        client.get("location/$id").body()
}
