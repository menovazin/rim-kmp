package com.rim.kmp.logic

import com.rim.kmp.domain.repository.CharacterRepository
import com.rim.kmp.domain.repository.EpisodeRepository
import com.rim.kmp.domain.repository.LocationRepository
import com.rim.kmp.domain.repository.SessionRepository
import com.rim.kmp.domain.repository.ThemeRepository
import org.koin.mp.KoinPlatformTools

/**
 * Swift-facing accessors that resolve the shared repositories from the
 * Koin context started by [RimLogicInitializer]. Exposed to Swift through SKIE
 * so the native iOS app never imports Koin directly.
 *
 * Must be called after [RimLogicInitializer.init]. Each returns the singleton
 * instance bound by `repositoryModule` / `sessionModule` / `themeModule`.
 *
 * `@Throws(Throwable::class)` ensures Kotlin/Native does not trap on
 * undeclared exceptions when called from Swift (e.g. if Koin is not yet
 * started); the error surfaces as a Swift `throw` instead.
 */
@Throws(Throwable::class)
fun characterRepository(): CharacterRepository =
    KoinPlatformTools.defaultContext().get().get<CharacterRepository>()

@Throws(Throwable::class)
fun episodeRepository(): EpisodeRepository =
    KoinPlatformTools.defaultContext().get().get<EpisodeRepository>()

@Throws(Throwable::class)
fun locationRepository(): LocationRepository =
    KoinPlatformTools.defaultContext().get().get<LocationRepository>()

@Throws(Throwable::class)
fun sessionRepository(): SessionRepository =
    KoinPlatformTools.defaultContext().get().get<SessionRepository>()

@Throws(Throwable::class)
fun themeRepository(): ThemeRepository =
    KoinPlatformTools.defaultContext().get().get<ThemeRepository>()
