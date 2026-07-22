package com.jeene.app.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// jeene dark theme. The whole app sits on a near-black violet canvas; colour is
// carried by the brand purple, the amber reward accent, and three subject hues.
// ---------------------------------------------------------------------------

// Canvas + surfaces (top of screen is the darkest, cards lift a touch above it).
val Canvas = Color(0xFF080511)        // page background, near-black violet
val CanvasTop = Color(0xFF0C0819)     // subtle lift for the header gradient's top
val SurfaceCard = Color(0xFF14101F)   // formula / PYQ cards
val SurfaceInput = Color(0xFF120E1D)  // search bar
val SurfaceChip = Color(0xFF1B1630)   // small pills / badges

// Hairline borders that define cards on the dark canvas.
val BorderSubtle = Color(0x1FFFFFFF)  // ~12% white
val BorderViolet = Color(0x3D8B5CF6)  // faint violet edge

// Brand purple ramp.
val Violet700 = Color(0xFF4C1D95)
val Violet600 = Color(0xFF6D28D9)
val Violet500 = Color(0xFF7C3AED)     // primary (buttons, active nav pill)
val Violet400 = Color(0xFF8B5CF6)
val Violet300 = Color(0xFFA78BFA)
val Violet200 = Color(0xFFC4B5FD)
val Magenta500 = Color(0xFFA21CAF)

// Amber reward accent (XP, difficulty stars, sparkles).
val Amber400 = Color(0xFFFBBF24)
val Amber300 = Color(0xFFFCD34D)

// Subject accent hues (each drives a card gradient). Bright at the icon corner,
// falling into a deep jewel tone bottom-right, per the reference cards.
val ChemBlueLight = Color(0xFF4E63EA)
val ChemBlueDark = Color(0xFF1E2A75)
val PhysVioletLight = Color(0xFF9D3BEB)
val PhysVioletDark = Color(0xFF441D86)
val BioTealLight = Color(0xFF2FA48D)
val BioTealDark = Color(0xFF0D4A42)

// Text.
val TextPrimary = Color(0xFFF6F4FF)   // near-white
val TextSecondary = Color(0xFFB4ACD0) // muted lavender
val TextMuted = Color(0xFF7B7398)     // labels, captions
val TextOnAccent = Color(0xFFFFFFFF)

// Legacy aliases kept so older references still resolve to sensible values.
val Ink900 = Canvas
val PureWhite = Color(0xFFFFFFFF)
val Gold500 = Amber400
val OnDarkPrimary = TextPrimary
val OnDarkSecondary = TextSecondary
val OnLightPrimary = TextPrimary
val OnLightSecondary = TextSecondary
