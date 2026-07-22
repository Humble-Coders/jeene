package com.jeene.app.splash.avatar

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/**
 * Plays a [Dialogue]: starts the audio best-effort and drives a self-correcting monotonic-clock
 * [AvatarState.progress] ramp (0f..1f) across the dialogue duration, flipping [AvatarState.isTalking]
 * off when done. Native views render the [AvatarState] (a WebP clip today).
 *
 * Reads real elapsed wall-clock each tick rather than accumulating delays, so under load the ramp
 * self-corrects instead of drifting.
 */
class AvatarController(private val audioPlayer: AudioPlayer) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val _state = MutableStateFlow(AvatarState())
    val state: StateFlow<AvatarState> = _state.asStateFlow()

    private var playbackJob: Job? = null

    fun startSpeaking(dialogue: Dialogue) {
        stopSpeaking()
        val durationMs = dialogue.durationMs.coerceAtLeast(MIN_DURATION_MS)

        emit(
            _state.value.copy(
                isTalking = true,
                emotion = dialogue.emotion,
                dialogueText = dialogue.text,
                dialogueAsset = dialogue.videoAsset ?: "",
                posterAsset = dialogue.posterAsset ?: "",
                progress = 0f,
            )
        )

        audioPlayer.play(dialogue.audioAsset)

        playbackJob = scope.launch {
            // Wait for audio to actually start (codec setup can take a few hundred ms) so the clip
            // and voice begin together; capped so a silent/missing track still advances.
            var waited = 0L
            while (audioPlayer.currentPositionMs() <= 0L && waited < AUDIO_START_TIMEOUT_MS) {
                delay(AUDIO_POLL_MS)
                waited += AUDIO_POLL_MS
            }

            val clockStart = TimeSource.Monotonic.markNow()
            while (true) {
                val elapsed = clockStart.elapsedNow().inWholeMilliseconds
                if (elapsed > durationMs) break
                emit(_state.value.copy(progress = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)))
                delay(FRAME_MS)
            }

            audioPlayer.release()
            playbackJob = null
            emit(_state.value.copy(isTalking = false, progress = 1f))
        }
    }

    fun stopSpeaking() {
        playbackJob?.cancel()
        playbackJob = null
        audioPlayer.stop()
        emit(_state.value.copy(isTalking = false))
    }

    fun dispose() {
        stopSpeaking()
        scope.cancel()
    }

    private fun emit(state: AvatarState) {
        _state.value = state
    }

    private companion object {
        const val FRAME_MS = 40L
        const val AUDIO_POLL_MS = 20L
        const val AUDIO_START_TIMEOUT_MS = 1000L
        const val MIN_DURATION_MS = 500L
    }
}
