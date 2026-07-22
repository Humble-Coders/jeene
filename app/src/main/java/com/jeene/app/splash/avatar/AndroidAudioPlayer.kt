package com.jeene.app.splash.avatar

import android.content.Context
import android.media.MediaPlayer

/** [AudioPlayer] backed by the platform MediaPlayer, streaming from bundled app assets. */
class AndroidAudioPlayer(private val context: Context) : AudioPlayer {
    private var player: MediaPlayer? = null

    override fun play(asset: String) {
        stop()
        val afd = context.assets.openFd(asset)
        val mp = MediaPlayer()
        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        mp.setOnPreparedListener { it.start() }
        mp.setOnErrorListener { _, _, _ -> true }
        mp.prepareAsync()
        player = mp
    }

    override fun stop() {
        player?.let { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        player = null
    }

    override fun currentPositionMs(): Long =
        player?.let { runCatching { it.currentPosition.toLong() }.getOrDefault(0L) } ?: 0L

    override fun release() = stop()
}
