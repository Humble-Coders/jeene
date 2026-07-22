package com.jeene.app.splash.avatar

/**
 * A snapshot of what the avatar is doing, emitted by [AvatarController] as a dialogue plays.
 *
 * [progress] ramps 0f..1f across the dialogue's duration off a self-correcting monotonic clock;
 * a WebP clip just plays for its length while progress advances. [dialogueAsset] is the clip to
 * render (e.g. "avatar/greeting.webp").
 */
data class AvatarState(
    val isTalking: Boolean = false,
    val emotion: Emotion = Emotion.NEUTRAL,
    val dialogueText: String = "",
    val progress: Float = 0f,
    val dialogueAsset: String = "",
    /** Still to hold once the clip finishes (the chosen resting pose); empty if none. */
    val posterAsset: String = "",
)
