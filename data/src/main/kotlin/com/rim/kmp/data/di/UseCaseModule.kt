package com.rim.kmp.data.di

import com.rim.kmp.domain.usecase.GetCharacters
import com.rim.kmp.domain.usecase.GetEpisodes
import com.rim.kmp.domain.usecase.GetLocations
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val useCaseModule = module {

    singleOf(::GetCharacters)
    singleOf(::GetEpisodes)
    singleOf(::GetLocations)
}
