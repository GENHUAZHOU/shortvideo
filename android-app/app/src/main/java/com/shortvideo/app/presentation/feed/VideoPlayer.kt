package com.shortvideo.app.presentation.feed

import android.util.Log
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

private const val TAG = "VideoPlayer"

private fun stateName(state: Int): String = when (state) {
    Player.STATE_IDLE -> "IDLE"
    Player.STATE_BUFFERING -> "BUFFERING"
    Player.STATE_READY -> "READY"
    Player.STATE_ENDED -> "ENDED"
    else -> "UNKNOWN($state)"
}

/** Media3 ExoPlayer 的 Compose 封装：保持原始视频比例 (FIT) + 暂停/播放控制 + 自动循环。 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    videoUrl: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    isPaused: Boolean = false,
) {
    if (videoUrl.isBlank()) {
        Log.w(TAG, "videoUrl 为空，跳过播放")
        return
    }

    val context = LocalContext.current
    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = isActive && !isPaused
            prepare()
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    Log.d(TAG, "状态变化 -> ${stateName(playbackState)} url=$videoUrl")
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    Log.d(TAG, "isPlaying=$isPlaying url=$videoUrl")
                }

                override fun onPlayerError(error: PlaybackException) {
                    Log.e(
                        TAG,
                        "播放失败 url=$videoUrl, code=${error.errorCode}" +
                            "(${PlaybackException.getErrorCodeName(error.errorCode)}), msg=${error.message}",
                        error,
                    )
                }
            })
        }
    }

    // 页面可见性或手动暂停状态变化时更新播放状态
    LaunchedEffect(exoPlayer, isActive, isPaused) {
        exoPlayer.playWhenReady = isActive && !isPaused
        Log.d(TAG, "playWhenReady=${isActive && !isPaused} url=$videoUrl")
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.clearVideoSurface()
            exoPlayer.release()
            Log.d(TAG, "已释放播放器 url=$videoUrl")
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
        },
        update = { playerView ->
            if (playerView.player != exoPlayer) {
                playerView.player = exoPlayer
            }
        },
        modifier = modifier,
    )
}
