package com.jeene.app.splash.avatar

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/** The two stacked views (still poster behind, animated clip in front) plus per-clip bookkeeping. */
private class AvatarViews(val poster: ImageView, val clip: ImageView) {
    var loadedClip: String = ""
    var loadedPoster: String = ""
    var clipStarted: Boolean = false
    var frozen: Boolean = false

    /**
     * Settle onto the chosen still pose exactly once, in the SAME frame — no cross-fade. The poster
     * is pixel-matched to the clip's true final frame, so an instant cut is invisible; a fade window
     * briefly blends against the animated drawable's very last frame(s), and `AnimatedImageDrawable`
     * end-of-playback behavior is inconsistent across devices (some reset toward frame 0 the moment
     * they're stopped) — stretched across a fade, that inconsistency is what read as a jitter.
     */
    fun freeze() {
        if (frozen) return
        frozen = true
        poster.alpha = 1f
        clip.alpha = 0f
        (clip.drawable as? AnimatedImageDrawable)?.stop()
        clip.setImageDrawable(null) // fully detach — nothing can ever repaint over the poster again
    }
}

/**
 * Renders the avatar's talking clip (an alpha animated WebP) and, when it finishes, settles onto a
 * chosen resting pose ([AvatarState.posterAsset]) — the exact frame we baked as a still.
 *
 * The clip plays through **once** (no loop), so there is never unwanted motion after the end, and
 * it freezes the instant the clip reaches that final frame (via the animation-end callback), cutting
 * to the poster with no cross-fade — see [AvatarViews.freeze] for why a fade is the wrong tool here.
 * Skip and any early stop settle onto the same pose. The poster is preloaded in a layer behind the
 * clip so the hand-off is ready ahead of time. Animated WebP needs API 28+; below that the poster
 * shows throughout.
 */
@Composable
fun WelcomeAvatarView(
    state: AvatarState,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            fun fullImageView() = ImageView(context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            val poster = fullImageView().apply { alpha = 0f }
            val clip = fullImageView()
            FrameLayout(context).apply {
                addView(poster) // back
                addView(clip)   // front
                tag = AvatarViews(poster, clip)
            }
        },
        update = { container ->
            val v = container.tag as AvatarViews
            val assets = container.context.assets

            // Preload the resting poster well before the clip ends.
            if (state.posterAsset.isNotEmpty() && v.loadedPoster != state.posterAsset) {
                runCatching {
                    assets.open(state.posterAsset).use { BitmapFactory.decodeStream(it) }
                }.getOrNull()?.let { bmp ->
                    v.poster.setImageBitmap(bmp)
                    v.loadedPoster = state.posterAsset
                }
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                // No animated-WebP support: show the still poster as a static portrait.
                v.poster.alpha = 1f
                v.clip.alpha = 0f
                return@AndroidView
            }

            // Load the clip when it changes: play once, and freeze the moment it ends.
            if (state.dialogueAsset.endsWith(".webp") && v.loadedClip != state.dialogueAsset) {
                runCatching {
                    ImageDecoder.decodeDrawable(ImageDecoder.createSource(assets, state.dialogueAsset))
                }.getOrNull()?.let { drawable ->
                    v.clip.setImageDrawable(drawable)
                    v.loadedClip = state.dialogueAsset
                    v.clipStarted = false
                    v.frozen = false
                    v.poster.alpha = 0f
                    v.clip.alpha = 1f
                    (drawable as? AnimatedImageDrawable)?.apply {
                        repeatCount = 0 // single pass — no loop, so no unwanted motion after the end
                        registerAnimationCallback(object : Animatable2.AnimationCallback() {
                            override fun onAnimationEnd(d: Drawable?) = v.freeze()
                        })
                    }
                }
            }

            val anim = v.clip.drawable as? AnimatedImageDrawable
            when {
                v.frozen -> Unit // already settled — hold the pose
                state.isTalking && !v.clipStarted -> {
                    anim?.start()
                    v.clipStarted = true
                }
                !state.isTalking && v.clipStarted -> v.freeze() // skipped / stopped before the end
            }
        },
    )
}
