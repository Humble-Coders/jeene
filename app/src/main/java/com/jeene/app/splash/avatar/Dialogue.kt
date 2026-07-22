package com.jeene.app.splash.avatar

/**
 * A scripted line Jeene can speak. Pre-baked offline: [audioAsset] is the voice track and
 * [videoAsset] is the pre-rendered talking clip (alpha WebP). [durationMs] is authoritative for
 * timing (it must match the audio length) — the controller ramps progress over it.
 */
data class Dialogue(
    val id: String,
    val text: String,
    val audioAsset: String,
    val durationMs: Long,
    val emotion: Emotion,
    val videoAsset: String? = null,
    /** Still frame to settle on when the clip ends (a chosen resting pose). Held after playback. */
    val posterAsset: String? = null,
)

/** The scripted lines. Grows into a library triggered at app moments (welcome, nav help, praise). */
object DialogueRepository {
    /** First-run welcome clip (~8.99s). */
    val greeting: Dialogue = Dialogue(
        id = "greeting",
        text = "Welcome to Jeene — your true friend on the journey to becoming a doctor.",
        audioAsset = "audio/greeting.mp3",
        durationMs = 8992,
        emotion = Emotion.ENCOURAGING,
        videoAsset = "avatar/greeting.webp",
        posterAsset = "avatar/greeting_end.png",
    )
}
