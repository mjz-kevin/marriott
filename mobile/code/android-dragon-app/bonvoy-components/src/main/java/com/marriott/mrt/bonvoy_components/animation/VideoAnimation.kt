package com.marriott.mrt.bonvoy_components.animation

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

/**
 * Component to show video as an animated image.
 *
 *  local raw
 *      "android.resource://${context.packageName}/raw/xxxx"
 *  local asset
 *      "file:///android_asset/xxxx.mp4"
 *  network
 *      "https://example.com/xxxx.mp4"
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoAnimation(
    videoUrl: String,
    modifier: Modifier = Modifier,
    loop: Boolean = true
) {
    val isInPreview = LocalInspectionMode.current
    if (isInPreview) return

    val context = LocalContext.current

    val exoPlayer = remember(videoUrl) {
        createMedia3ExoPlayer(context, videoUrl.toUri())
    }

    DisposableEffect(exoPlayer, loop) {
        val playbackListener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (loop && playbackState == Player.STATE_ENDED) {
                    exoPlayer.seekTo(0)
                    exoPlayer.play()
                }
            }
        }

        exoPlayer.addListener(playbackListener)
        onDispose {
            exoPlayer.removeListener(playbackListener)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                controllerAutoShow = false
                hideController()
                useController = false
            }
        },
        modifier = modifier,
        update = { playerView ->
            playerView.player = exoPlayer
        }
    )
}

private fun createMedia3ExoPlayer(context: Context, videoUri: Uri): ExoPlayer {
    return ExoPlayer.Builder(context)
        .setRenderersFactory(DefaultRenderersFactory(context).setEnableDecoderFallback(true))
        .build().apply {
            val mediaItem = MediaItem.Builder().setUri(videoUri).build()
            setMediaItem(mediaItem)
            volume = 0f
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_OFF
            prepare()
        }
}

@Preview
@Composable
private fun VideoAnimationPreview() {
    val context = LocalContext.current
    val url = "android.resource://${context.packageName}/raw/sample"
    VideoAnimation(
        videoUrl = url,
        modifier = Modifier.fillMaxSize(),
        loop = true
    )
}
