package com.rim.kmp.data.util

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

/**
 * Kotlin/Native debug binaries only. Release/App Store builds stay silent.
 */
@OptIn(ExperimentalNativeApi::class)
internal actual fun platformNetworkLoggingEnabled(): Boolean = Platform.isDebugBinary
