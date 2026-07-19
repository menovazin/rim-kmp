package com.rim.kmp.data.util

/**
 * Whether HTTP client logging should be installed.
 * Debug/dev builds only — release must stay quiet.
 */
internal expect fun platformNetworkLoggingEnabled(): Boolean
