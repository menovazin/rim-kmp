package com.rim.droid.presentation.di

import android.content.Context
import androidx.lifecycle.ViewModelStoreOwner
import io.ktor.client.HttpClientConfig
import kotlin.test.Test
import org.koin.test.verify.verify

class AppModulesTest {

    @Test
    fun `appModule definitions are complete and resolvable`() {
        appModule.verify(
            extraTypes = listOf(
                Context::class,
                ViewModelStoreOwner::class,
                HttpClientConfig::class,
            ),
        )
    }
}
