package com.rim.droid.data.di

import com.rim.droid.domain.usecase.GetCharacters
import com.rim.droid.domain.usecase.GetEpisodes
import com.rim.droid.domain.usecase.GetLocations
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val useCaseModule = module {

    singleOf(::GetCharacters)
    singleOf(::GetEpisodes)
    singleOf(::GetLocations)
}
