package com.rim.kmp.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Tv
import kotlin.test.Test
import kotlin.test.assertEquals

class LocationTypeIconTest {

    @Test
    fun `planet returns Public icon`() {
        assertEquals(Icons.Default.Public, "Planet".locationTypeIcon())
        assertEquals(Icons.Default.Public, "planet".locationTypeIcon())
    }

    @Test
    fun `space station returns RocketLaunch icon`() {
        assertEquals(Icons.Default.RocketLaunch, "Space station".locationTypeIcon())
        assertEquals(Icons.Default.RocketLaunch, "SPACE STATION".locationTypeIcon())
    }

    @Test
    fun `microverse returns Grain icon`() {
        assertEquals(Icons.Default.Grain, "Microverse".locationTypeIcon())
    }

    @Test
    fun `dream returns Cloud icon`() {
        assertEquals(Icons.Default.Cloud, "Dream".locationTypeIcon())
    }

    @Test
    fun `tv returns Tv icon`() {
        assertEquals(Icons.Default.Tv, "TV".locationTypeIcon())
        assertEquals(Icons.Default.Tv, "tv".locationTypeIcon())
    }

    @Test
    fun `resort returns Pool icon`() {
        assertEquals(Icons.Default.Pool, "Resort".locationTypeIcon())
    }

    @Test
    fun `fantasy town returns Castle icon`() {
        assertEquals(Icons.Default.Castle, "Fantasy town".locationTypeIcon())
        assertEquals(Icons.Default.Castle, "FANTASY TOWN".locationTypeIcon())
    }

    @Test
    fun `cluster returns BubbleChart icon`() {
        assertEquals(Icons.Default.BubbleChart, "Cluster".locationTypeIcon())
    }

    @Test
    fun `unknown type returns LocationOn icon`() {
        assertEquals(Icons.Default.LocationOn, "unknown".locationTypeIcon())
        assertEquals(Icons.Default.LocationOn, "".locationTypeIcon())
        assertEquals(Icons.Default.LocationOn, "Death Star".locationTypeIcon())
    }
}
