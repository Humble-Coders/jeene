package com.jeene.app.splash

import androidx.compose.ui.graphics.Color

/**
 * The cosmic palette used only by the launch splash + avatar-welcome, lifted from the
 * JeeneEducare onboarding brand tokens (purple + gold + magenta). Kept local to the splash so the
 * rest of the app keeps its own near-black canvas theme untouched.
 */
object SplashColors {
    val backgroundTop = Color(0xFF1B0B33)
    val backgroundBottom = Color(0xFF08030F)
    val nebulaViolet = Color(0xFF7C3AED)
    val nebulaPink = Color(0xFFB01E6B)

    val primary = Color(0xFF7C3AED)
    val primaryBright = Color(0xFFA855F7)
    val accentPink = Color(0xFFF0256F)
    val accentGold = Color(0xFFE8B84C)
    val onPrimary = Color(0xFFFFFFFF)

    val surface = Color(0xFF201040)
    val surfaceElevated = Color(0xFF2C1856)
    val outline = Color(0xFF3A2560)

    val textPrimary = Color(0xFFFFFFFF)
    val textSecondary = Color(0xFFB2A6CE)
    val textTertiary = Color(0xFF6E6488)
}

/** The onboarding choices Jeene asks for on the welcome screen, mirroring the JeeneEducare app. */
enum class ClassLevel(val label: String) { CLASS_11("Class 11"), CLASS_12("Class 12") }

/** The exam a student is targeting. NEET has content today; JEE is on the roadmap. */
enum class Exam(val label: String) { NEET("NEET"), JEE("JEE") }

/** Brand strings for the splash, matching the JeeneEducare master tenant. */
object SplashBrand {
    const val appName = "jeene"
    const val tagline = "Your AI Mentor. Your Success Path."
}
