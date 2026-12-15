package com.puretube.player.ui.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Icon
import android.os.Build
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaStyleNotificationHelper
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.puretube.player.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Manages the AndroidX Media3 [MediaSession], [MediaPlaybackService] foreground lifecycle,
 * Quick Settings / Lock Screen MediaStyle Notification Banner (Play/Pause, -10s, +10s, Close),
 * and Picture-in-Picture (PiP) [RemoteAction] controls.
 */
@OptIn(UnstableApi::class)
class MediaPlaybackNotificationManager(
    context: Context,
    private val exoPlayer: ExoPlayer,
    initialTitle: String,
    initialUploaderName: String,
    initialThumbnailUrl: String = "",
    private val onPlaybackCommandHandled: () -> Unit = {},
    private val onStopAndClosePlayer: () -> Unit
) {

    companion object {
        const val CHANNEL_ID = "puretube_media_playback"
        const val NOTIFICATION_ID = 4201

        const val ACTION_PLAY_PAUSE = "com.puretube.player.ACTION_PLAY_PAUSE"
        const val ACTION_REWIND_10 = "com.puretube.player.ACTION_REWIND_10"
        const val ACTION_FORWARD_10 = "com.puretube.player.ACTION_FORWARD_10"
        const val ACTION_STOP_CLOSE = "com.puretube.player.ACTION_STOP_CLOSE"

        fun buildPipRemoteActions(
            context: Context,
            isPlaying: Boolean,
            isSeekable: Boolean = true
        ): List<RemoteAction> {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return emptyList()

            val appCtx = context.applicationContext
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

            val rewindIntent = PendingIntent.getBroadcast(
                appCtx,
                101,
                Intent(ACTION_REWIND_10).setPackage(appCtx.packageName),
                flags
            )
            val playPauseIntent = PendingIntent.getBroadcast(
                appCtx,
                102,
                Intent(ACTION_PLAY_PAUSE).setPackage(appCtx.packageName),
                flags
            )
            val forwardIntent = PendingIntent.getBroadcast(
                appCtx,
                103,
                Intent(ACTION_FORWARD_10).setPackage(appCtx.packageName),
                flags
            )

            val rewindAction = RemoteAction(
                Icon.createWithResource(appCtx, android.R.drawable.ic_media_rew),
                "Rewind 10s",
                "Rewind 10 seconds",
                rewindIntent
            ).apply {
                isEnabled = isSeekable
            }
            val playPauseAction = RemoteAction(
                Icon.createWithResource(
                    appCtx,
                    if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
                ),
                if (isPlaying) "Pause" else "Play",
                if (isPlaying) "Pause video" else "Play video",
                playPauseIntent
            )
            val forwardAction = RemoteAction(
                Icon.createWithResource(appCtx, android.R.drawable.ic_media_ff),
                "Forward 10s",
                "Forward 10 seconds",
                forwardIntent
            ).apply {
                isEnabled = isSeekable
            }

            return listOf(rewindAction, playPauseAction, forwardAction)
        }
    }

    private val appContext: Context = context.applicationContext
    private val notificationManager =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var videoTitle: String = initialTitle
    private var uploaderName: String = initialUploaderName
    private var thumbnailUrl: String = initialThumbnailUrl
    private var artworkBitmap: Bitmap? = null
    private var artworkJob: Job? = null

    private var mediaSession: MediaSession? = null
    private var isReceiverRegistered = false
    private var isInitialized = false
    private var isReleased = false

    private val actionReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (isReleased) return
            when (intent?.action) {
                ACTION_PLAY_PAUSE -> {
                    val isCurrentlyActive = exoPlayer.isPlaying ||
                        (exoPlayer.playWhenReady && exoPlayer.playbackState == Player.STATE_BUFFERING)
                    if (exoPlayer.playbackState == Player.STATE_ENDED) {
                        if (exoPlayer.isCurrentMediaItemLive) {
                            exoPlayer.seekToDefaultPosition()
                            exoPlayer.prepare()
                        } else {
                            exoPlayer.seekTo(0L)
                        }
                        exoPlayer.play()
                    } else if (isCurrentlyActive) {
                        exoPlayer.pause()
                    } else {
                        exoPlayer.play()
                    }
                    onPlaybackCommandHandled()
                    updateNotification()
                }
                ACTION_REWIND_10 -> {
                    if (!exoPlayer.isCurrentMediaItemLive || exoPlayer.isCurrentMediaItemSeekable) {
                        val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                        exoPlayer.seekTo(target)
                        onPlaybackCommandHandled()
                        updateNotification()
                    }
                }
                ACTION_FORWARD_10 -> {
                    if (!exoPlayer.isCurrentMediaItemLive || exoPlayer.isCurrentMediaItemSeekable) {
                        val maxDur = exoPlayer.duration.takeIf { it > 0 && it != C.TIME_UNSET } ?: Long.MAX_VALUE
                        val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                        if (exoPlayer.isCurrentMediaItemLive && maxDur != Long.MAX_VALUE && maxDur - target <= 10_000L) {
                            exoPlayer.seekToDefaultPosition()
                        } else {
                            exoPlayer.seekTo(target)
                        }
                        onPlaybackCommandHandled()
                        updateNotification()
                    }
                }
                ACTION_STOP_CLOSE -> {
                    exoPlayer.pause()
                    onStopAndClosePlayer()
                }
            }
        }
    }

    fun initialize() {
        if (isInitialized || isReleased) return
        isInitialized = true

        createNotificationChannelIfNeeded()

        runCatching {
            val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val sessionActivityPendingIntent = PendingIntent.getActivity(
                appContext,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            mediaSession = MediaSession.Builder(appContext, exoPlayer)
                .setId("puretube_session_${UUID.randomUUID()}")
                .setSessionActivity(sessionActivityPendingIntent)
                .build()
        }

        val filter = IntentFilter().apply {
            addAction(ACTION_PLAY_PAUSE)
            addAction(ACTION_REWIND_10)
            addAction(ACTION_FORWARD_10)
            addAction(ACTION_STOP_CLOSE)
        }

        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                actionReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            isReceiverRegistered = true
        }

        MediaPlaybackService.onTaskRemovedCallback = {
            scope.launch {
                if (!isReleased) {
                    runCatching { exoPlayer.pause() }
                    onStopAndClosePlayer()
                }
            }
        }

        loadArtworkAsync(thumbnailUrl)
        updateNotification()
    }

    fun updateMetadata(title: String, uploader: String, newThumbnailUrl: String) {
        if (isReleased) return
        val thumbnailChanged = thumbnailUrl != newThumbnailUrl
        videoTitle = title
        uploaderName = uploader
        thumbnailUrl = newThumbnailUrl
        if (thumbnailChanged) {
            artworkBitmap = null
            loadArtworkAsync(newThumbnailUrl)
        }
        updateNotification()
    }

    fun updateNotification() {
        if (isReleased) return
        if (!isInitialized) {
            initialize()
            return
        }

        runCatching {
            val isEffectivelyPlaying = exoPlayer.isPlaying ||
                (exoPlayer.playWhenReady && exoPlayer.playbackState == Player.STATE_BUFFERING)
            val notification = buildNotification(isEffectivelyPlaying)

            if (isEffectivelyPlaying) {
                MediaPlaybackService.startOrUpdateForeground(appContext, notification)
            } else {
                MediaPlaybackService.detachForeground(appContext, notification)
            }
        }
    }

    private fun buildNotification(isEffectivelyPlaying: Boolean): Notification {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val openAppIntent = PendingIntent.getActivity(
            appContext,
            200,
            Intent(appContext, MainActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            flags
        )

        val rewindPending = PendingIntent.getBroadcast(
            appContext,
            201,
            Intent(ACTION_REWIND_10).setPackage(appContext.packageName),
            flags
        )
        val playPausePending = PendingIntent.getBroadcast(
            appContext,
            202,
            Intent(ACTION_PLAY_PAUSE).setPackage(appContext.packageName),
            flags
        )
        val forwardPending = PendingIntent.getBroadcast(
            appContext,
            203,
            Intent(ACTION_FORWARD_10).setPackage(appContext.packageName),
            flags
        )
        val stopClosePending = PendingIntent.getBroadcast(
            appContext,
            204,
            Intent(ACTION_STOP_CLOSE).setPackage(appContext.packageName),
            flags
        )

        val contentSubtitle = if (exoPlayer.isCurrentMediaItemLive) {
            "LIVE · $uploaderName"
        } else {
            uploaderName
        }

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(videoTitle)
            .setContentText(contentSubtitle)
            .setSubText("PureTube")
            .setContentIntent(openAppIntent)
            .setDeleteIntent(stopClosePending)
            .setOngoing(isEffectivelyPlaying)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .addAction(
                android.R.drawable.ic_media_rew,
                "-10s",
                rewindPending
            )
            .addAction(
                if (isEffectivelyPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isEffectivelyPlaying) "Pause" else "Play",
                playPausePending
            )
            .addAction(
                android.R.drawable.ic_media_ff,
                "+10s",
                forwardPending
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Close",
                stopClosePending
            )

        artworkBitmap?.let { bmp ->
            builder.setLargeIcon(bmp)
        }

        mediaSession?.let { session ->
            builder.setStyle(
                MediaStyleNotificationHelper.MediaStyle(session)
                    .setShowActionsInCompactView(0, 1, 2)
            )
        }

        return builder.build()
    }

    private fun loadArtworkAsync(url: String) {
        artworkJob?.cancel()
        if (url.isBlank() || isReleased) return
        artworkJob = scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val request = ImageRequest.Builder(appContext)
                        .data(url)
                        .allowHardware(false)
                        .size(512, 288)
                        .build()
                    val result = appContext.imageLoader.execute(request)
                    ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                }.getOrNull()
            }
            if (!isReleased && bitmap != null && thumbnailUrl == url) {
                artworkBitmap = bitmap
                updateNotification()
            }
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        artworkJob?.cancel()
        scope.cancel()
        if (isReceiverRegistered) {
            runCatching { appContext.unregisterReceiver(actionReceiver) }
            isReceiverRegistered = false
        }
        MediaPlaybackService.stopService(appContext)
        runCatching { notificationManager?.cancel(NOTIFICATION_ID) }
        runCatching { mediaSession?.release() }
        mediaSession = null
    }

    private fun createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PureTube Video Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Playback controls for active PureTube video"
                setShowBadge(false)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }
}
