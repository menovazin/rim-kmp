package com.rim.kmp.logic

/**
 * Entry point for consumers of the `RimLogic` framework.
 *
 * Platform implementations start Koin with the shared data modules and the
 * appropriate platform-specific bindings.
 */
expect object RimLogicInitializer {

    /**
     * Initializes the shared logic layer.
     *
     * Must be called once before retrieving any repository or use-case instance.
     * On Android this is a no-op because `:presentation` already starts Koin.
     */
    fun init()
}
