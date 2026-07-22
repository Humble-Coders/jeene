package com.jeene.app.splash.avatar

/**
 * Plays a bundled audio asset. Injected into [AvatarController]; Android backs it with MediaPlayer
 * (see [AndroidAudioPlayer]).
 */
interface AudioPlayer {
    fun play(asset: String)
    fun stop()
    fun currentPositionMs(): Long
    fun release()
}
