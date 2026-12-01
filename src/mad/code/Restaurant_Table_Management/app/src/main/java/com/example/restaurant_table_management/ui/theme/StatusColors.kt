package com.example.restaurant_table_management.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Immutable
data class StatusColors(val container: Color, val content: Color)

@Composable
fun tableStatusColors(occupied: Boolean): StatusColors {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when {
        occupied && dark -> StatusColors(OccupiedContainerDark, OccupiedDark)
        occupied -> StatusColors(OccupiedContainerLight, OccupiedLight)
        dark -> StatusColors(AvailableContainerDark, AvailableDark)
        else -> StatusColors(AvailableContainerLight, AvailableLight)
    }
}