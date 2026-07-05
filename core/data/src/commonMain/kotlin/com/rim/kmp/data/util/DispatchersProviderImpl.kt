package com.rim.kmp.data.util

import com.rim.kmp.domain.util.DispatchersProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

expect class DispatchersProviderImpl() : DispatchersProvider {
    override fun main(): CoroutineDispatcher
    override fun io(): CoroutineDispatcher
    override fun default(): CoroutineDispatcher
}
