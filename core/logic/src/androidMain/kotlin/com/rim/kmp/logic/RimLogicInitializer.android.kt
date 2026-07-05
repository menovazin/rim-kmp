package com.rim.kmp.logic

/**
 * Android no-op implementation.
 *
 * `:presentation` already starts Koin in [com.rim.kmp.presentation.RimApp],
 * so there is nothing to do here.
 */
actual object RimLogicInitializer {
    actual fun init() = Unit
}
