package com.jeene.app.ui.theme

import androidx.compose.ui.graphics.Brush

// Shared gradient tokens so every screen reuses the same ramps.
object JeeneGradients {
    // The page canvas: darkest at the very top, warming into violet lower down.
    val canvas = Brush.verticalGradient(
        colors = listOf(CanvasTop, Canvas, Canvas),
    )

    val primaryButton = Brush.horizontalGradient(
        colors = listOf(Violet500, Violet600),
    )

    val chemistryCard = Brush.linearGradient(
        colors = listOf(ChemBlueLight, ChemBlueDark),
    )
    val physicsCard = Brush.linearGradient(
        colors = listOf(PhysVioletLight, PhysVioletDark),
    )
    val biologyCard = Brush.linearGradient(
        colors = listOf(BioTealLight, BioTealDark),
    )
}
