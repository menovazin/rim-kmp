package com.rim.kmp.logic

/**
 * Desktop no-op implementation.
 *
 * The desktop entry point will start Koin itself when it is added later.
 */
actual object RimLogicInitializer {
    actual fun init() = Unit
}
