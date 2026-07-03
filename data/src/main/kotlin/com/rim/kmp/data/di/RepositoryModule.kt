package com.rim.kmp.data.di

import com.rim.kmp.data.repository.CharacterRepositoryImpl
import com.rim.kmp.data.repository.EpisodeRepositoryImpl
import com.rim.kmp.data.repository.LocationRepositoryImpl
import com.rim.kmp.domain.repository.CharacterRepository
import com.rim.kmp.domain.repository.EpisodeRepository
import com.rim.kmp.domain.repository.LocationRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {

    singleOf(::CharacterRepositoryImpl) { bind<CharacterRepository>() }
    singleOf(::EpisodeRepositoryImpl) { bind<EpisodeRepository>() }
    singleOf(::LocationRepositoryImpl) { bind<LocationRepository>() }
}
