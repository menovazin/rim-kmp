package com.rim.droid.data.di

import com.rim.droid.data.repository.CharacterRepositoryImpl
import com.rim.droid.data.repository.EpisodeRepositoryImpl
import com.rim.droid.data.repository.LocationRepositoryImpl
import com.rim.droid.domain.repository.CharacterRepository
import com.rim.droid.domain.repository.EpisodeRepository
import com.rim.droid.domain.repository.LocationRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {

    singleOf(::CharacterRepositoryImpl) { bind<CharacterRepository>() }
    singleOf(::EpisodeRepositoryImpl) { bind<EpisodeRepository>() }
    singleOf(::LocationRepositoryImpl) { bind<LocationRepository>() }
}
