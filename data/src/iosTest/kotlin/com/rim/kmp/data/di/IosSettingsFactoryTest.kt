package com.rim.kmp.data.di

import kotlin.test.Test
import kotlin.test.assertNotNull

class IosSettingsFactoryTest {

    @Test
    fun `factory class is available for iOS`() {
        assertNotNull(IosSettingsFactory::class)
    }
}
