package com.rim.kmp.data.di

import kotlin.test.Test
import kotlin.test.assertNotNull

class AndroidSettingsFactoryTest {

    @Test
    fun `factory class is available for Android`() {
        assertNotNull(AndroidSettingsFactory::class)
    }
}
