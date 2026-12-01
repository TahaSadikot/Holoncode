package com.example.restaurant_table_management.ui.util

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Turns a Scaffold's inner padding into content padding for a list/grid. */
fun PaddingValues.toListPadding(
    horizontal: Dp = 16.dp,
    extraTop: Dp = 8.dp,
    extraBottom: Dp = 96.dp
): PaddingValues = PaddingValues(
    start = horizontal,
    end = horizontal,
    top = calculateTopPadding() + extraTop,
    bottom = calculateBottomPadding() + extraBottom
)