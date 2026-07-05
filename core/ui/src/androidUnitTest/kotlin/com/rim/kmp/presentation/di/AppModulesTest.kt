package com.rim.kmp.presentation.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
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
                SavedStateHandle::class,
                HttpClientConfig::class,
            ),
        )
    }
}
