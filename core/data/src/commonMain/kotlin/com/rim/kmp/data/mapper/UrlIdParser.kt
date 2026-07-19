package com.rim.kmp.data.mapper

/**
 * Extracts the trailing numeric id from a Rick and Morty resource URL, e.g.
 * `https://alpha.syazy.com:1180/api/episode/12` -> 12.
 */
internal fun String.trailingIdOrNull(): Int? = trimEnd('/').substringAfterLast('/').toIntOrNull()

internal fun List<String>.toIds(): List<Int> = mapNotNull { it.trailingIdOrNull() }
