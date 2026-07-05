package com.rim.kmp.data.util

import com.rim.kmp.domain.util.DispatchersProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual class DispatchersProviderImpl actual constructor() : DispatchersProvider {
    actual override fun main(): CoroutineDispatcher = Dispatchers.Main
    actual override fun io(): CoroutineDispatcher = Dispatchers.Default
    actual override fun default(): CoroutineDispatcher = Dispatchers.Default
}
