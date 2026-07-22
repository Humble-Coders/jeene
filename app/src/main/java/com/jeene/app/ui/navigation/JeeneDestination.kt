package com.jeene.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class JeeneDestination(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Doubt("Doubt", Icons.AutoMirrored.Outlined.HelpOutline),
    Report("Report", Icons.Outlined.BarChart),
    Profile("Profile", Icons.Outlined.Person),
}
