package com.rim.kmp.domain.repository

import com.rim.kmp.domain.entity.ThemeType

interface ThemeRepository {
    fun getTheme(): ThemeType
    fun setTheme(type: ThemeType)
}
