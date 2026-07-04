package com.rim.kmp.logic

import com.rim.kmp.domain.repository.CharacterRepository
import org.koin.mp.KoinPlatformTools

/**
 * Swift-facing accessor that resolves the shared `CharacterRepository` from the
 * Koin context started by [RimLogicInitializer]. Exposed to Swift through SKIE
 * so the native iOS app never imports Koin directly.
 *
 * Must be called after [RimLogicInitializer.init]. Returns the singleton
 * instance bound by `repositoryModule`.
 *
 * `@Throws(Throwable::class)` ensures Kotlin/Native does not trap on
 * undeclared exceptions when called from Swift (e.g. if Koin is not yet
 * started); the error surfaces as a Swift `throw` instead.
 */
@Throws(Throwable::class)
fun characterRepository(): CharacterRepository =
    KoinPlatformTools.defaultContext().get().get<CharacterRepository>()
