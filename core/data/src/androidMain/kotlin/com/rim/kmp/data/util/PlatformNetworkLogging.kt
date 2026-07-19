package com.rim.kmp.data.util

import com.rim.kmp.data.BuildConfig

internal actual fun platformNetworkLoggingEnabled(): Boolean = BuildConfig.DEBUG
