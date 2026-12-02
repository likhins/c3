package com.c3.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    CALC("calc", "CALC", Icons.Outlined.Calculate),
    CAL("cal", "CAL", Icons.Outlined.CalendarMonth),
    CLOCK("clock", "CLOCK", Icons.Outlined.Schedule),
}
