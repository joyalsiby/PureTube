package com.puretube.player.ui.player

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.dash.manifest.DashManifestParser
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.source.SingleSampleMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.puretube.player.data.KidsUnlockMode
import com.puretube.player.extractor.AudioTrackOption
import com.puretube.player.extractor.CaptionOption
import com.puretube.player.extractor.ExtractedPlaylist
import com.puretube.player.extractor.ExtractedVideo
import com.puretube.player.extractor.VideoQualityOption
import com.puretube.player.extractor.YoutubeHttpDataSource
import com.puretube.player.extractor.YoutubeStreamExtractor
import com.puretube.player.ui.screens.formatDurationSeconds
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private val YouTubeRed = Color(0xFFFF0000)
private val YouTubeBlueLink = Color(0xFF3EA6FF)
private val YouTubeDarkBackground = Color(0xFF0F0F0F)
private val YouTubeChipSurface = Color(0xFF272727)
private val YouTubeCardSurface = Color(0xFF1A1A1A)

private enum class SeekSide {
    LEFT, RIGHT
}

private enum class GestureHudType {
    BRIGHTNESS, VOLUME
}

private data class LiveQualityTrack(
    val id: String,
    val label: String,
    val height: Int,
    val fps: Int,
    val group: TrackGroup,
    val trackIndex: Int
)

private data class LiveAudioTrack(
    val id: String,
    val label: String,
    val group: TrackGroup,
    val trackIndex: Int
)

private data class LiveCaptionTrack(
    val id: String,
    val label: String,
    val languageCode: String,
    val group: TrackGroup,
    val trackIndex: Int
)

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    video: ExtractedVideo,
    selectedQuality: VideoQualityOption?,
    selectedAudioTrack: AudioTrackOption?,
    selectedCaption: CaptionOption?,
    playbackSpeed: Float,
    backgroundPlayEnabled: Boolean = false,
    autoPipOnHome: Boolean = true,
    isInPipMode: Boolean = false,
    initialSeekPositionMs: Long,
    initialFullscreenLandscape: Boolean = false,
    initialControlsLocked: Boolean = false,
    kidsUnlockMode: KidsUnlockMode = KidsUnlockMode.HOLD_2S,
    hideVideoDescription: Boolean = false,
    activePlaylist: ExtractedPlaylist? = null,
    activePlaylistIndex: Int = 0,
    onSelectPlaylistVideo: (Int, Long) -> Unit = { _, _ -> },
    onPlayNextInPlaylist: (Long) -> Boolean = { false },
    onPlayPreviousInPlaylist: (Long) -> Boolean = { false },
    onPipStateChanged: (isPlaying: Boolean, isSeekable: Boolean, backgroundPlayActive: Boolean) -> Unit = { _, _, _ -> },
    onSelectQuality: (VideoQualityOption, Long) -> Unit,
    onSelectAudioTrack: (AudioTrackOption, Long) -> Unit,
    onSelectCaption: (CaptionOption?, Long) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleBackgroundPlay: (Boolean) -> Unit = {},
    onRequestBackgroundPlay: () -> Unit = {},
    onRequestPipMode: () -> Boolean = { false },
    onProgressUpdate: (Long) -> Unit,
    onClosePlayer: (Long) -> Unit
) {
    val context = LocalContext.current
    val composeView = LocalView.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var isPlaying by remember { mutableStateOf(true) }
    var playWhenReadyState by remember { mutableStateOf(true) }
    var playbackState by remember { mutableStateOf(Player.STATE_BUFFERING) }
    var currentPositionMs by remember(video.videoId) { mutableLongStateOf(if (video.isLiveStream) 0L else initialSeekPositionMs) }
    var bufferedPositionMs by remember(video.videoId) { mutableLongStateOf(if (video.isLiveStream) 0L else initialSeekPositionMs) }
    var durationMs by remember(video.videoId) { mutableLongStateOf(video.durationSeconds * 1000L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionFraction by remember { mutableFloatStateOf(0f) }

    // Live Stream Playback, DVR Window, Track Switching & Error Recovery States
    val timelineWindow = remember { Timeline.Window() }
    var isLiveStreamActive by remember(video.videoId) { mutableStateOf(video.isLiveStream) }
    var isLiveSeekable by remember(video.videoId) { mutableStateOf(false) }
    var behindLiveMs by remember(video.videoId) { mutableLongStateOf(0L) }
    var liveSourceAttempt by remember(video.videoId) { mutableIntStateOf(0) }
    var reloadTrigger by remember(video.videoId) { mutableIntStateOf(0) }
    var playerErrorMessage by remember(video.videoId) { mutableStateOf<String?>(null) }

    var liveQualityTracks by remember(video.videoId) { mutableStateOf<List<LiveQualityTrack>>(emptyList()) }
    var selectedLiveQualityId by remember(video.videoId) { mutableStateOf<String?>(null) }
    var activeAutoVideoLabel by remember(video.videoId) { mutableStateOf<String?>(null) }
    var liveAudioTracks by remember(video.videoId) { mutableStateOf<List<LiveAudioTrack>>(emptyList()) }
    var selectedLiveAudioId by remember(video.videoId) { mutableStateOf<String?>(null) }
    var liveCaptionTracks by remember(video.videoId) { mutableStateOf<List<LiveCaptionTrack>>(emptyList()) }
    var selectedLiveCaptionId by remember(video.videoId) { mutableStateOf<String?>(null) }

    val isAtLiveEdge = !isLiveSeekable || behindLiveMs <= 15_000L

    var controlsVisible by remember { mutableStateOf(true) }
    var isFullscreenLandscape by remember { mutableStateOf(initialFullscreenLandscape) }
    var isZoomedToFill by remember { mutableStateOf(false) }
    var isControlsLocked by remember { mutableStateOf(initialControlsLocked) }
    var isLoopEnabled by remember { mutableStateOf(false) }
    var isHold2xSpeedActive by remember { mutableStateOf(false) }

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showCaptionSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showChaptersSheet by remember { mutableStateOf(false) }
    var showPlaylistSheet by remember { mutableStateOf(false) }
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    // Kids Lock Unlock States (Hold 2s progress & Parent Math Challenge)
    var unlockHoldProgress by remember { mutableFloatStateOf(0f) }
    var showMathUnlockDialog by remember { mutableStateOf(false) }
    var mathFactorA by remember { mutableIntStateOf(6) }
    var mathFactorB by remember { mutableIntStateOf(7) }
    var mathOptions by remember { mutableStateOf(listOf(42, 36, 48, 49)) }
    var mathErrorText by remember { mutableStateOf<String?>(null) }

    var seekFeedbackSide by remember { mutableStateOf<SeekSide?>(null) }
    var zoomFeedbackText by remember { mutableStateOf<String?>(null) }
    var gestureHudType by remember { mutableStateOf<GestureHudType?>(null) }
    var gestureHudFraction by remember { mutableFloatStateOf(0.5f) }
    var isGestureDragging by remember { mutableStateOf(false) }
    var loadedVideoId by remember { mutableStateOf("") }

    val dataSourceFactory = remember {
        YoutubeHttpDataSource.Factory()
    }

    val exoPlayer = remember {
        // Battery-optimized LoadControl:
        // - Fast 1.2s startup (backed by YoutubeStreamPreloader RAM cache)
        // - 12s..30s burst window with size/time balance so Wi-Fi/cellular radio sleeps between segment bursts
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 12_000,
                /* maxBufferMs = */ 30_000,
                /* bufferForPlaybackMs = */ 1_200,
                /* bufferForPlaybackAfterRebufferMs = */ 2_500
            )
            .setBackBuffer(10_000, true)
            .setPrioritizeTimeOverSizeThresholds(false)
            .build()

        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context, renderersFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT)
            .setSeekBackIncrementMs(10_000L)
            .setSeekForwardIncrementMs(10_000L)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    // Background audio session state (supports 1-tap "Play in background" without PiP)
    var isSessionBackgroundPlay by remember { mutableStateOf(false) }
    var wasStoppedInSessionBackground by remember { mutableStateOf(false) }
    var isVideoTrackDisabledForBackground by remember { mutableStateOf(false) }
    val effectiveBackgroundPlayEnabled = backgroundPlayEnabled || isSessionBackgroundPlay

    val latestOnClosePlayer by rememberUpdatedState(onClosePlayer)
    val latestOnPipStateChanged by rememberUpdatedState(onPipStateChanged)
    val latestEffectiveBackgroundPlay by rememberUpdatedState(effectiveBackgroundPlayEnabled)

    // Helper to keep VOD and Live DVR window timestamps synchronized with ExoPlayer
    val syncPlayerTiming: () -> Unit = {
        val liveNow = video.isLiveStream || exoPlayer.isCurrentMediaItemLive
        isLiveStreamActive = liveNow
        val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
        currentPositionMs = pos
        bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(pos)

        val timeline = exoPlayer.currentTimeline
        if (liveNow && !timeline.isEmpty && exoPlayer.currentMediaItemIndex in 0 until timeline.windowCount) {
            timeline.getWindow(exoPlayer.currentMediaItemIndex, timelineWindow)
            val winDur = timelineWindow.durationMs.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
            durationMs = winDur
            isLiveSeekable = timelineWindow.isSeekable && winDur > 15_000L
            val liveEdgePos = when {
                timelineWindow.defaultPositionMs != C.TIME_UNSET && timelineWindow.defaultPositionMs > 0L ->
                    timelineWindow.defaultPositionMs
                winDur > 0L -> winDur
                else -> pos
            }
            behindLiveMs = (liveEdgePos - pos).coerceAtLeast(0L)
        } else {
            isLiveSeekable = exoPlayer.isCurrentMediaItemSeekable
            behindLiveMs = 0L
            if (exoPlayer.duration > 0L && exoPlayer.duration != C.TIME_UNSET) {
                durationMs = exoPlayer.duration
            }
        }
    }

    val syncPipRemoteControls: () -> Unit = {
        val effectivelyPlaying = exoPlayer.isPlaying ||
            (exoPlayer.playWhenReady && exoPlayer.playbackState == Player.STATE_BUFFERING)
        val canSeek = !isLiveStreamActive || isLiveSeekable
        latestOnPipStateChanged(effectivelyPlaying, canSeek, latestEffectiveBackgroundPlay)
    }

    val latestSyncPlayerTiming by rememberUpdatedState(syncPlayerTiming)
    val latestSyncPipRemoteControls by rememberUpdatedState(syncPipRemoteControls)

    // MediaSession, Foreground Service & Notification Banner / Quick Settings Media Control Panel
    val notificationManager = remember(context, exoPlayer) {
        MediaPlaybackNotificationManager(
            context = context,
            exoPlayer = exoPlayer,
            initialTitle = video.title,
            initialUploaderName = video.uploaderName,
            initialThumbnailUrl = video.thumbnailUrl,
            onPlaybackCommandHandled = {
                latestSyncPlayerTiming()
                latestSyncPipRemoteControls()
            },
            onStopAndClosePlayer = {
                latestOnClosePlayer(if (exoPlayer.isCurrentMediaItemLive) 0L else exoPlayer.currentPosition)
            }
        )
    }

    DisposableEffect(notificationManager) {
        notificationManager.initialize()
        onDispose {
            notificationManager.release()
        }
    }

    LaunchedEffect(notificationManager, video.videoId, video.title, video.uploaderName, video.thumbnailUrl) {
        notificationManager.updateMetadata(
            title = video.title,
            uploader = video.uploaderName,
            newThumbnailUrl = video.thumbnailUrl
        )
    }

    val startBackgroundPlaybackNow: () -> Unit = {
        isSessionBackgroundPlay = true
        if (!exoPlayer.isPlaying && exoPlayer.playbackState != Player.STATE_BUFFERING) {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                if (isLiveStreamActive) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                } else {
                    exoPlayer.seekTo(0L)
                }
            }
            exoPlayer.play()
        }
        notificationManager.updateNotification()
        Toast.makeText(context, "Playing audio in background", Toast.LENGTH_SHORT).show()
        onRequestBackgroundPlay()
    }

    // Keep PiP remote action icons & auto-enter state continuously synced with playback & settings
    val isEffectivelyPlaying = isPlaying ||
        (playWhenReadyState && playbackState == Player.STATE_BUFFERING)
    val canSeekNowForPip = !isLiveStreamActive || isLiveSeekable
    LaunchedEffect(isEffectivelyPlaying, canSeekNowForPip, effectiveBackgroundPlayEnabled, autoPipOnHome) {
        latestOnPipStateChanged(isEffectivelyPlaying, canSeekNowForPip, effectiveBackgroundPlayEnabled)
    }

    // Manage immersive system bars & screen orientation
    DisposableEffect(activity, isFullscreenLandscape) {
        val window = activity?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullscreenLandscape) {
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }

        onDispose {
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Keep display awake while playing or actively buffering (and release on pause/end/error/exit).
    // Held at both Window (FLAG_KEEP_SCREEN_ON) and View (keepScreenOn) levels so orientation / fullscreen
    // transitions can never accidentally drop the screen wake lock mid-playback.
    val keepScreenAwake = (isPlaying || (playWhenReadyState && playbackState == Player.STATE_BUFFERING)) &&
        playbackState != Player.STATE_ENDED &&
        playbackState != Player.STATE_IDLE &&
        playerErrorMessage == null
    DisposableEffect(activity, composeView, keepScreenAwake, isFullscreenLandscape) {
        val window = activity?.window
        composeView.keepScreenOn = keepScreenAwake
        if (keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            composeView.keepScreenOn = false
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Load or switch quality, audio track, caption, or live HLS/DASH manifest seamlessly
    LaunchedEffect(
        video.videoId,
        selectedQuality?.videoUrl,
        selectedAudioTrack?.id,
        selectedCaption?.id,
        liveSourceAttempt,
        reloadTrigger
    ) {
        val isNewVideo = loadedVideoId != video.videoId
        loadedVideoId = video.videoId
        playerErrorMessage = null

        val mediaMetadata = MediaMetadata.Builder()
            .setTitle(video.title)
            .setArtist(video.uploaderName)
            .setDisplayTitle(video.title)
            .setSubtitle(if (video.isLiveStream) "LIVE · ${video.uploaderName}" else video.uploaderName)
            .apply {
                if (video.thumbnailUrl.isNotBlank()) {
                    setArtworkUri(Uri.parse(video.thumbnailUrl))
                }
            }
            .build()

        val activeAudioTrack = selectedAudioTrack
            ?: video.audioTracks.firstOrNull { it.isOriginal }
            ?: video.audioTracks.firstOrNull()

        val activeAudioUrl = activeAudioTrack?.audioUrl
            ?: selectedQuality?.audioUrl
            ?: video.bestAudioUrl

        val sourcesToMerge = mutableListOf<MediaSource>()

        if (video.isLiveStream) {
            // Live streams play via live HLS (.m3u8) primarily, with automatic fallback to live DASH (.mpd)
            val preferDashNow = (liveSourceAttempt > 0 && !video.dashUrl.isNullOrEmpty()) ||
                (video.hlsUrl.isNullOrEmpty() && !video.dashUrl.isNullOrEmpty())

            if (preferDashNow && !video.dashUrl.isNullOrEmpty()) {
                val dashItem = MediaItem.Builder()
                    .setUri(video.dashUrl)
                    .setMediaMetadata(mediaMetadata)
                    .build()
                val dashSource = DashMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(dashItem)
                sourcesToMerge.add(dashSource)
            } else if (!video.hlsUrl.isNullOrEmpty()) {
                val hlsItem = MediaItem.Builder()
                    .setUri(video.hlsUrl)
                    .setMediaMetadata(mediaMetadata)
                    .build()
                val hlsSource = HlsMediaSource.Factory(dataSourceFactory)
                    .setAllowChunklessPreparation(true)
                    .createMediaSource(hlsItem)
                sourcesToMerge.add(hlsSource)
            }
        } else {
            when {
                selectedQuality != null && selectedQuality.isVideoOnly && !activeAudioUrl.isNullOrEmpty() -> {
                    val videoSource = createAdaptiveOrProgressiveSource(
                        dataSourceFactory = dataSourceFactory,
                        streamUrl = selectedQuality.videoUrl,
                        dashManifestXml = selectedQuality.dashManifestXml,
                        mediaMetadata = mediaMetadata
                    )
                    val audioSource = createAdaptiveOrProgressiveSource(
                        dataSourceFactory = dataSourceFactory,
                        streamUrl = activeAudioUrl,
                        dashManifestXml = activeAudioTrack?.dashManifestXml,
                        mediaMetadata = mediaMetadata
                    )
                    sourcesToMerge.add(videoSource)
                    sourcesToMerge.add(audioSource)
                }
                selectedQuality != null -> {
                    val videoSource = createAdaptiveOrProgressiveSource(
                        dataSourceFactory = dataSourceFactory,
                        streamUrl = selectedQuality.videoUrl,
                        dashManifestXml = selectedQuality.dashManifestXml,
                        mediaMetadata = mediaMetadata
                    )
                    sourcesToMerge.add(videoSource)
                }
                !video.hlsUrl.isNullOrEmpty() -> {
                    val hlsItem = MediaItem.Builder()
                        .setUri(video.hlsUrl)
                        .setMediaMetadata(mediaMetadata)
                        .build()
                    val hlsSource = HlsMediaSource.Factory(dataSourceFactory)
                        .setAllowChunklessPreparation(true)
                        .createMediaSource(hlsItem)
                    sourcesToMerge.add(hlsSource)
                }
                !video.dashUrl.isNullOrEmpty() -> {
                    val dashItem = MediaItem.Builder()
                        .setUri(video.dashUrl)
                        .setMediaMetadata(mediaMetadata)
                        .build()
                    val dashSource = DashMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(dashItem)
                    sourcesToMerge.add(dashSource)
                }
            }

            // Attach selected VOD caption track if enabled (live streams use embedded manifest tracks)
            if (selectedCaption != null && sourcesToMerge.isNotEmpty()) {
                val subtitleConfig = MediaItem.SubtitleConfiguration.Builder(Uri.parse(selectedCaption.url))
                    .setMimeType(selectedCaption.mimeType)
                    .setLanguage(selectedCaption.languageCode)
                    .setLabel(selectedCaption.label)
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
                    .build()

                val subtitleSource = SingleSampleMediaSource.Factory(dataSourceFactory)
                    .setTreatLoadErrorsAsEndOfStream(true)
                    .createMediaSource(subtitleConfig, C.TIME_UNSET)

                sourcesToMerge.add(subtitleSource)
            }
        }

        val finalMediaSource = when {
            sourcesToMerge.isEmpty() -> null
            sourcesToMerge.size == 1 -> sourcesToMerge.first()
            else -> MergingMediaSource(true, *sourcesToMerge.toTypedArray())
        }

        if (finalMediaSource != null) {
            val paramsBuilder = exoPlayer.trackSelectionParameters.buildUpon()
            if (isNewVideo) {
                paramsBuilder
                    .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                    .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            }
            if (!video.isLiveStream) {
                paramsBuilder
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, selectedCaption == null)
                    .setPreferredTextLanguage(selectedCaption?.languageCode)
            } else if (isNewVideo) {
                paramsBuilder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            }
            val keepVideoDisabledInBg = !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
                effectiveBackgroundPlayEnabled
            isVideoTrackDisabledForBackground = keepVideoDisabledInBg
            paramsBuilder.setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, keepVideoDisabledInBg)
            exoPlayer.trackSelectionParameters = paramsBuilder.build()

            if (video.isLiveStream) {
                // Always start live broadcasts right at the live edge
                exoPlayer.setMediaSource(finalMediaSource, /* resetPosition = */ true)
            } else {
                val resumePos = if (!isNewVideo && exoPlayer.currentPosition > 0L) {
                    exoPlayer.currentPosition
                } else {
                    initialSeekPositionMs
                }
                if (resumePos > 0L) {
                    exoPlayer.setMediaSource(finalMediaSource, resumePos)
                } else {
                    exoPlayer.setMediaSource(finalMediaSource, /* resetPosition = */ true)
                }
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            notificationManager.updateNotification()
        }
    }

    // Apply single-video loop toggle (Repeat One vs Repeat Off; disabled on live streams)
    LaunchedEffect(exoPlayer, isLoopEnabled, isLiveStreamActive) {
        exoPlayer.repeatMode = if (isLoopEnabled && !isLiveStreamActive) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }
    }

    // Apply playback speed updates (including temporary Long-Press 2x Speed boost, clamped to <=1x at live edge)
    val requestedPlaybackSpeed = if (isHold2xSpeedActive && (!isLiveStreamActive || !isAtLiveEdge)) {
        2.0f
    } else {
        playbackSpeed
    }
    val effectivePlaybackSpeed = if (isLiveStreamActive && isAtLiveEdge && requestedPlaybackSpeed > 1.0f) {
        1.0f
    } else {
        requestedPlaybackSpeed
    }
    LaunchedEffect(effectivePlaybackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(effectivePlaybackSpeed)
    }

    // Listen to ExoPlayer events (playback state, live tracks, DVR timeline, & error recovery)
    DisposableEffect(exoPlayer, video.videoId, video.isLiveStream, activePlaylist, activePlaylistIndex, isLoopEnabled) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                playWhenReadyState = playWhenReady
                syncPipRemoteControls()
                notificationManager.updateNotification()
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                playWhenReadyState = exoPlayer.playWhenReady
                syncPlayerTiming()
                syncPipRemoteControls()
                notificationManager.updateNotification()
                if (!playing && !isLiveStreamActive && currentPositionMs > 0L) {
                    onProgressUpdate(currentPositionMs)
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_READY) {
                    playerErrorMessage = null
                }
                syncPlayerTiming()
                syncPipRemoteControls()
                notificationManager.updateNotification()
                if (state == Player.STATE_ENDED && !isLoopEnabled && !isLiveStreamActive && activePlaylist != null) {
                    if (activePlaylistIndex + 1 < activePlaylist.videos.size) {
                        onPlayNextInPlaylist(0L)
                    }
                }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                syncPlayerTiming()
                syncPipRemoteControls()
            }

            override fun onTracksChanged(tracks: Tracks) {
                if (!video.isLiveStream && video.qualities.isNotEmpty()) return

                val parsedQualities = linkedMapOf<String, LiveQualityTrack>()
                val parsedAudios = linkedMapOf<String, LiveAudioTrack>()
                val parsedCaptions = linkedMapOf<String, LiveCaptionTrack>()
                var currentSelectedVideoLabel: String? = null
                var currentSelectedAudioId: String? = null
                var currentSelectedCaptionId: String? = null

                for (group in tracks.groups) {
                    when (group.type) {
                        C.TRACK_TYPE_VIDEO -> {
                            for (i in 0 until group.length) {
                                if (!group.isTrackSupported(i)) continue
                                val fmt = group.getTrackFormat(i)
                                val height = fmt.height
                                if (height <= 0) continue
                                val fps = fmt.frameRate.takeIf { it > 0f }?.roundToInt() ?: 30
                                val label = if (fps >= 48) "${height}p${fps}" else "${height}p"
                                val id = "${height}_${fps}"

                                if (group.isTrackSelected(i)) {
                                    currentSelectedVideoLabel = label
                                }
                                if (!parsedQualities.containsKey(label)) {
                                    parsedQualities[label] = LiveQualityTrack(
                                        id = id,
                                        label = label,
                                        height = height,
                                        fps = fps,
                                        group = group.mediaTrackGroup,
                                        trackIndex = i
                                    )
                                }
                            }
                        }
                        C.TRACK_TYPE_AUDIO -> {
                            for (i in 0 until group.length) {
                                if (!group.isTrackSupported(i)) continue
                                val fmt = group.getTrackFormat(i)
                                val langCode = fmt.language?.takeIf { it.isNotBlank() && it != "und" }
                                val displayLabel = fmt.label?.takeIf { it.isNotBlank() }
                                    ?: langCode?.let { code ->
                                        java.util.Locale.forLanguageTag(code)
                                            .getDisplayName(java.util.Locale.getDefault())
                                            .replaceFirstChar { ch ->
                                                if (ch.isLowerCase()) ch.titlecase(java.util.Locale.getDefault()) else ch.toString()
                                            }
                                            .takeIf { it.isNotBlank() }
                                    }
                                    ?: "Original Audio"
                                val id = fmt.id ?: "${displayLabel}_$i"
                                if (group.isTrackSelected(i)) {
                                    currentSelectedAudioId = id
                                }
                                if (!parsedAudios.containsKey(displayLabel)) {
                                    parsedAudios[displayLabel] = LiveAudioTrack(
                                        id = id,
                                        label = displayLabel,
                                        group = group.mediaTrackGroup,
                                        trackIndex = i
                                    )
                                }
                            }
                        }
                        C.TRACK_TYPE_TEXT -> {
                            for (i in 0 until group.length) {
                                if (!group.isTrackSupported(i)) continue
                                val fmt = group.getTrackFormat(i)
                                val langCode = fmt.language?.takeIf { it.isNotBlank() && it != "und" } ?: "cc"
                                val displayLabel = fmt.label?.takeIf { it.isNotBlank() }
                                    ?: java.util.Locale.forLanguageTag(langCode)
                                        .getDisplayName(java.util.Locale.getDefault())
                                        .replaceFirstChar { ch ->
                                            if (ch.isLowerCase()) ch.titlecase(java.util.Locale.getDefault()) else ch.toString()
                                        }
                                        .takeIf { it.isNotBlank() }
                                    ?: "Live Captions"
                                val id = fmt.id ?: "${langCode}_$i"
                                if (group.isTrackSelected(i)) {
                                    currentSelectedCaptionId = id
                                }
                                if (!parsedCaptions.containsKey(displayLabel)) {
                                    parsedCaptions[displayLabel] = LiveCaptionTrack(
                                        id = id,
                                        label = displayLabel,
                                        languageCode = langCode,
                                        group = group.mediaTrackGroup,
                                        trackIndex = i
                                    )
                                }
                            }
                        }
                    }
                }

                liveQualityTracks = parsedQualities.values.sortedWith(
                    compareByDescending<LiveQualityTrack> { it.height }
                        .thenByDescending { it.fps }
                )
                if (currentSelectedVideoLabel != null) {
                    activeAutoVideoLabel = currentSelectedVideoLabel
                }
                liveAudioTracks = parsedAudios.values.toList()
                if (selectedLiveAudioId == null && currentSelectedAudioId != null) {
                    selectedLiveAudioId = currentSelectedAudioId
                }
                liveCaptionTracks = parsedCaptions.values.toList()
                if (currentSelectedCaptionId != null) {
                    selectedLiveCaptionId = currentSelectedCaptionId
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                // 1. Live stream fell behind the DVR window -> jump straight back to live edge
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                    return
                }

                // 2. For live streams, automatically retry with fallback manifest (HLS <-> DASH)
                if (video.isLiveStream &&
                    liveSourceAttempt == 0 &&
                    !video.hlsUrl.isNullOrEmpty() &&
                    !video.dashUrl.isNullOrEmpty()
                ) {
                    liveSourceAttempt = 1
                    return
                }

                // 3. Show clear error + Retry overlay instead of silently freezing
                playerErrorMessage = error.cause?.localizedMessage
                    ?: error.localizedMessage
                    ?: "Playback error. Tap Retry to reconnect."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Release ExoPlayer when VideoPlayerScreen leaves composition
    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Closeable PiP handling:
    // When user closes/dismisses the floating PiP window (X button or swipe down), PiP mode exits while
    // the Activity lifecycle is NOT STARTED. If Background Play is OFF, pause playback immediately like YouTube!
    // If Background Play is ON, detach the video track so audio continues cleanly in the background.
    var wasInPipMode by remember { mutableStateOf(false) }
    LaunchedEffect(isInPipMode, effectiveBackgroundPlayEnabled) {
        if (isInPipMode) {
            wasInPipMode = true
        } else if (wasInPipMode) {
            wasInPipMode = false
            val isAppForeground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            if (!isAppForeground) {
                if (!effectiveBackgroundPlayEnabled) {
                    exoPlayer.pause()
                    if (!isLiveStreamActive) {
                        onProgressUpdate(exoPlayer.currentPosition)
                    }
                    notificationManager.updateNotification()
                } else if (!isVideoTrackDisabledForBackground) {
                    isVideoTrackDisabledForBackground = true
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
                        .build()
                    notificationManager.updateNotification()
                }
            }
        }
    }

    // Handle background audio & Picture-in-Picture (PiP) across app lifecycle transitions
    DisposableEffect(lifecycleOwner, effectiveBackgroundPlayEnabled, isInPipMode, isLiveStreamActive) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (!isLiveStreamActive) {
                        onProgressUpdate(exoPlayer.currentPosition)
                    }
                    val inPipNow = isInPipMode || (activity?.isInPictureInPictureMode == true)
                    if (!inPipNow) {
                        if (effectiveBackgroundPlayEnabled) {
                            if (isSessionBackgroundPlay) {
                                wasStoppedInSessionBackground = true
                            }
                            // Disable video decoding while screen is off or in another app to save battery/data
                            if (!isVideoTrackDisabledForBackground) {
                                isVideoTrackDisabledForBackground = true
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
                                    .build()
                            }
                            notificationManager.updateNotification()
                        } else {
                            exoPlayer.pause()
                            notificationManager.updateNotification()
                        }
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (isVideoTrackDisabledForBackground) {
                        isVideoTrackDisabledForBackground = false
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, false)
                            .build()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (wasStoppedInSessionBackground) {
                        wasStoppedInSessionBackground = false
                        isSessionBackgroundPlay = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Battery Optimization: ONLY poll position for UI seekbar when controls are actually visible!
    // When controls auto-hide during playback, zero UI state mutations / recompositions occur.
    LaunchedEffect(exoPlayer, isPlaying, controlsVisible, isScrubbing) {
        if (controlsVisible || isScrubbing) {
            syncPlayerTiming()
        }
        while (isPlaying && (controlsVisible || isScrubbing)) {
            delay(1000L)
            syncPlayerTiming()
        }
    }

    // Low-frequency Watch History persistence (every 15s while playing, avoiding frequent disk I/O)
    LaunchedEffect(exoPlayer, isPlaying, isLiveStreamActive) {
        if (isLiveStreamActive) return@LaunchedEffect
        while (isPlaying) {
            delay(15_000L)
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (pos > 0L) {
                onProgressUpdate(pos)
            }
        }
    }

    // Auto-hide controls after 3.5 seconds of playing
    val anySheetOpen = showSettingsSheet || showQualitySheet || showAudioSheet ||
        showCaptionSheet || showSpeedSheet || showChaptersSheet || showPlaylistSheet ||
        showMathUnlockDialog || unlockHoldProgress > 0f
    LaunchedEffect(controlsVisible, isPlaying, isScrubbing, anySheetOpen) {
        if (controlsVisible && isPlaying && !isScrubbing && !anySheetOpen) {
            delay(3500L)
            controlsVisible = false
        }
    }

    // Clear double-tap seek indicator after 700ms
    LaunchedEffect(seekFeedbackSide) {
        if (seekFeedbackSide != null) {
            delay(700L)
            seekFeedbackSide = null
        }
    }

    // Clear pinch zoom indicator after 1.1s
    LaunchedEffect(zoomFeedbackText) {
        if (zoomFeedbackText != null) {
            delay(1100L)
            zoomFeedbackText = null
        }
    }

    // Clear brightness / volume HUD 850ms after vertical drag ends
    LaunchedEffect(isGestureDragging, gestureHudType) {
        if (!isGestureDragging && gestureHudType != null) {
            delay(850L)
            gestureHudType = null
        }
    }

    BackHandler {
        when {
            isControlsLocked -> {
                controlsVisible = true
            }
            isFullscreenLandscape -> {
                isFullscreenLandscape = false
            }
            else -> {
                onClosePlayer(if (isLiveStreamActive) 0L else exoPlayer.currentPosition)
            }
        }
    }

    val isUsingManifestTracks = video.isLiveStream || video.qualities.isEmpty()

    val hasQualityOptions = if (isUsingManifestTracks) {
        liveQualityTracks.isNotEmpty()
    } else {
        video.qualities.isNotEmpty()
    }

    val activeQualityLabel = remember(
        isUsingManifestTracks,
        liveQualityTracks,
        selectedLiveQualityId,
        activeAutoVideoLabel,
        selectedQuality
    ) {
        if (isUsingManifestTracks) {
            val picked = liveQualityTracks.firstOrNull { it.id == selectedLiveQualityId }
            when {
                picked != null -> picked.label
                !activeAutoVideoLabel.isNullOrBlank() -> "Auto ($activeAutoVideoLabel)"
                else -> "Auto"
            }
        } else {
            selectedQuality?.label ?: "Auto"
        }
    }

    val compactQualityLabel = remember(
        isUsingManifestTracks,
        liveQualityTracks,
        selectedLiveQualityId,
        activeAutoVideoLabel,
        selectedQuality
    ) {
        if (isUsingManifestTracks) {
            liveQualityTracks.firstOrNull { it.id == selectedLiveQualityId }?.label
                ?: activeAutoVideoLabel
                ?: "Auto"
        } else {
            selectedQuality?.label ?: "Auto"
        }
    }

    val hasAudioOptions = if (isUsingManifestTracks) {
        liveAudioTracks.size > 1
    } else {
        video.audioTracks.isNotEmpty()
    }

    val currentAudioLabel = remember(isUsingManifestTracks, liveAudioTracks, selectedLiveAudioId, selectedAudioTrack) {
        if (isUsingManifestTracks) {
            liveAudioTracks.firstOrNull { it.id == selectedLiveAudioId }?.label ?: "Original"
        } else {
            when {
                selectedAudioTrack == null -> "Original"
                selectedAudioTrack.isOriginal -> "Original"
                else -> selectedAudioTrack.label
                    .substringBefore("(")
                    .trim()
                    .ifEmpty { selectedAudioTrack.label }
            }
        }
    }

    val currentSpeedLabel = remember(effectivePlaybackSpeed) {
        if (effectivePlaybackSpeed == 1.0f) "Normal" else "${effectivePlaybackSpeed}x"
    }

    val activeLiveCaption = remember(liveCaptionTracks, selectedLiveCaptionId) {
        liveCaptionTracks.firstOrNull { it.id == selectedLiveCaptionId }
    }

    val isAnyCaptionActive = if (video.isLiveStream) {
        activeLiveCaption != null
    } else {
        selectedCaption != null
    }

    val currentCaptionLabel = remember(video.isLiveStream, activeLiveCaption, liveCaptionTracks, selectedCaption, video.captions) {
        if (video.isLiveStream) {
            when {
                activeLiveCaption != null -> activeLiveCaption.label
                liveCaptionTracks.isEmpty() -> "Unavailable"
                else -> "Off"
            }
        } else {
            when {
                selectedCaption != null -> selectedCaption.label
                video.captions.isEmpty() -> "Unavailable"
                else -> "Off"
            }
        }
    }

    val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isFullscreenLandscape || isInPipMode) Color.Black else YouTubeDarkBackground)
    ) {
        // Status bar safe inset in portrait mode so the top of the 16:9 player is never covered by clock/battery
        if (!isFullscreenLandscape && !isInPipMode) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarTopPadding.coerceAtLeast(24.dp))
                    .background(Color.Black)
            )
        }

        // VIDEO SURFACE CONTAINER (16:9 at top in Portrait, full-screen in Landscape or PiP)
        val playerContainerModifier = if (isFullscreenLandscape || isInPipMode) {
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        }

        Box(
            modifier = playerContainerModifier
                // Combined Multi-Touch Pinch-to-Zoom + Fullscreen Vertical Swipe Brightness/Volume Gestures:
                // 1) Two fingers: Pinch Out -> "Zoomed to fill" (or enter fullscreen from portrait), Pinch In -> "Original"
                // 2) Single finger vertical drag in Fullscreen: Left half -> Brightness, Right half -> Volume
                .pointerInput(isFullscreenLandscape, isControlsLocked, isInPipMode) {
                    if (isInPipMode) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startX = down.position.x
                        val startY = down.position.y
                        val viewW = size.width.toFloat().coerceAtLeast(1f)
                        val viewH = size.height.toFloat().coerceAtLeast(1f)
                        val touchSlop = viewConfiguration.touchSlop

                        var zoomAccumulator = 1f
                        var isMultiTouch = false
                        var isVerticalSwipe = false
                        var totalDx = 0f
                        var totalDy = 0f
                        val isLeftSide = startX < viewW * 0.5f
                        // Avoid triggering vertical swipe if gesture starts at very top/bottom system bar / seekbar edges
                        val inVerticalSwipeZone = isFullscreenLandscape &&
                            !isControlsLocked &&
                            startY in (viewH * 0.12f)..(viewH * 0.82f)

                        var swipeValueFraction = 0.5f

                        do {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }

                            if (pressedCount >= 2 && !isControlsLocked) {
                                isMultiTouch = true
                                if (isVerticalSwipe) {
                                    isVerticalSwipe = false
                                    isGestureDragging = false
                                }
                                val zoomChange = event.calculateZoom()
                                if (zoomChange != 1f) {
                                    zoomAccumulator *= zoomChange
                                    if (isFullscreenLandscape) {
                                        if (zoomAccumulator > 1.06f) {
                                            isZoomedToFill = true
                                            zoomFeedbackText = "Zoomed to fill"
                                            zoomAccumulator = 1f
                                        } else if (zoomAccumulator < 0.94f) {
                                            isZoomedToFill = false
                                            zoomFeedbackText = "Original"
                                            zoomAccumulator = 1f
                                        }
                                    } else {
                                        // Pinching out on the portrait player expands into fullscreen
                                        if (zoomAccumulator > 1.12f) {
                                            isFullscreenLandscape = true
                                            zoomAccumulator = 1f
                                        }
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            } else if (pressedCount == 1 && !isMultiTouch && inVerticalSwipeZone) {
                                val change = event.changes.firstOrNull()
                                if (change != null && change.pressed) {
                                    val delta = change.positionChange()
                                    totalDx += delta.x
                                    totalDy += delta.y

                                    if (!isVerticalSwipe) {
                                        if (abs(totalDy) > touchSlop && abs(totalDy) > abs(totalDx) * 1.35f) {
                                            isVerticalSwipe = true
                                            isGestureDragging = true
                                            if (isLeftSide) {
                                                val currentBright = activity?.window?.attributes?.screenBrightness ?: -1f
                                                swipeValueFraction = if (currentBright in 0.01f..1.0f) {
                                                    currentBright
                                                } else {
                                                    0.5f
                                                }
                                                gestureHudType = GestureHudType.BRIGHTNESS
                                                gestureHudFraction = swipeValueFraction
                                            } else {
                                                val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
                                                val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVol / 2)
                                                swipeValueFraction = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
                                                gestureHudType = GestureHudType.VOLUME
                                                gestureHudFraction = swipeValueFraction
                                            }
                                            change.consume()
                                        }
                                    } else {
                                        // Dragging up (negative delta.y) increases brightness/volume
                                        val sensitivity = viewH * 0.65f
                                        val deltaFraction = (-delta.y / sensitivity)
                                        swipeValueFraction = (swipeValueFraction + deltaFraction).coerceIn(0f, 1f)
                                        gestureHudFraction = swipeValueFraction

                                        if (isLeftSide) {
                                            gestureHudType = GestureHudType.BRIGHTNESS
                                            activity?.window?.let { win ->
                                                val lp = win.attributes
                                                lp.screenBrightness = swipeValueFraction.coerceIn(0.01f, 1.0f)
                                                win.attributes = lp
                                            }
                                        } else {
                                            gestureHudType = GestureHudType.VOLUME
                                            audioManager?.let { am ->
                                                val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                                val targetVol = (swipeValueFraction * maxVol).roundToInt().coerceIn(0, maxVol)
                                                am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                            }
                                        }
                                        change.consume()
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (isVerticalSwipe) {
                            isGestureDragging = false
                        }
                    }
                }
                // Single-tap (toggle controls), Double-tap (-10s / +10s seek), & Long-press (2x Speed while held)
                .pointerInput(isControlsLocked, isInPipMode, isLiveStreamActive, isLiveSeekable, isAtLiveEdge) {
                    detectTapGestures(
                        onPress = {
                            try {
                                tryAwaitRelease()
                            } finally {
                                if (isHold2xSpeedActive) {
                                    isHold2xSpeedActive = false
                                }
                            }
                        },
                        onLongPress = {
                            if (!isControlsLocked && !isInPipMode && exoPlayer.isPlaying &&
                                (!isLiveStreamActive || !isAtLiveEdge)
                            ) {
                                isHold2xSpeedActive = true
                            }
                        },
                        onTap = {
                            controlsVisible = !controlsVisible
                        },
                        onDoubleTap = { offset ->
                            if (isControlsLocked) {
                                controlsVisible = true
                                return@detectTapGestures
                            }
                            val canSeekNow = !isLiveStreamActive || isLiveSeekable
                            val screenWidth = size.width
                            if (offset.x < screenWidth * 0.4f) {
                                if (!canSeekNow) return@detectTapGestures
                                val newPos = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(newPos)
                                syncPlayerTiming()
                                seekFeedbackSide = SeekSide.LEFT
                            } else if (offset.x > screenWidth * 0.6f) {
                                if (!canSeekNow) return@detectTapGestures
                                if (isLiveStreamActive && behindLiveMs <= 12_000L) {
                                    exoPlayer.seekToDefaultPosition()
                                } else {
                                    val maxDur = exoPlayer.duration.takeIf { it > 0 && it != C.TIME_UNSET } ?: Long.MAX_VALUE
                                    val newPos = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                    exoPlayer.seekTo(newPos)
                                }
                                syncPlayerTiming()
                                seekFeedbackSide = SeekSide.RIGHT
                            } else {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            }
                        }
                    )
                }
        ) {
            val targetResizeMode = if (isFullscreenLandscape && isZoomedToFill) {
                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            } else {
                AspectRatioFrameLayout.RESIZE_MODE_FIT
            }

            // ExoPlayer Surface (also renders closed captions via SubtitleView inside PlayerView)
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        useArtwork = video.isAudioOnlyLive
                        keepScreenOn = keepScreenAwake
                        resizeMode = targetResizeMode
                        player = exoPlayer
                        subtitleView?.setApplyEmbeddedStyles(true)
                        subtitleView?.setApplyEmbeddedFontSizes(true)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.player = exoPlayer
                    view.useArtwork = video.isAudioOnlyLive
                    if (view.keepScreenOn != keepScreenAwake) {
                        view.keepScreenOn = keepScreenAwake
                    }
                    if (view.resizeMode != targetResizeMode) {
                        view.resizeMode = targetResizeMode
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Double-Tap Seek Feedback (Left / Right side YouTube ripple pill)
            androidx.compose.animation.AnimatedVisibility(
                visible = seekFeedbackSide == SeekSide.LEFT,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = if (isFullscreenLandscape) 48.dp else 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay10,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "10 seconds",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = seekFeedbackSide == SeekSide.RIGHT,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = if (isFullscreenLandscape) 48.dp else 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forward10,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "10 seconds",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }

            // Long-Press 2x Speed Pill ("2x Speed" at top-center while finger is held down, just like YouTube)
            androidx.compose.animation.AnimatedVisibility(
                visible = isHold2xSpeedActive && !isInPipMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.82f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "2x Speed",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Pinch-to-Zoom Feedback Pill ("Zoomed to fill" / "Original" at top-center, just like YouTube)
            androidx.compose.animation.AnimatedVisibility(
                visible = zoomFeedbackText != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.78f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (isZoomedToFill) Icons.Rounded.CropFree else Icons.Rounded.FitScreen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = zoomFeedbackText.orEmpty(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Vertical Swipe Brightness / Volume HUD Pill (Fullscreen Gesture Feedback)
            androidx.compose.animation.AnimatedVisibility(
                visible = gestureHudType != null && !isInPipMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            ) {
                val hudPercent = (gestureHudFraction * 100f).roundToInt().coerceIn(0, 100)
                val hudIcon = when (gestureHudType) {
                    GestureHudType.BRIGHTNESS -> if (hudPercent < 45) Icons.Rounded.BrightnessLow else Icons.Rounded.BrightnessHigh
                    GestureHudType.VOLUME -> if (hudPercent == 0) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp
                    null -> Icons.Rounded.VolumeUp
                }
                val hudTitle = if (gestureHudType == GestureHudType.BRIGHTNESS) "Brightness" else "Volume"

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Black.copy(alpha = 0.82f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = hudIcon,
                            contentDescription = hudTitle,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .width(96.dp)
                                .height(5.dp)
                                .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(gestureHudFraction.coerceIn(0f, 1f))
                                    .height(5.dp)
                                    .background(YouTubeRed, RoundedCornerShape(3.dp))
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "$hudPercent%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Buffering Spinner (White ring like YouTube player)
            if (playbackState == Player.STATE_BUFFERING && playerErrorMessage == null) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(if (isInPipMode) 28.dp else 48.dp)
                        .align(Alignment.Center)
                )
            }

            // Playback Error & Retry Overlay (prevents silent freeze on stream errors)
            if (playerErrorMessage != null && !isInPipMode) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = YouTubeRed,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = if (video.isLiveStream) "Live stream connection interrupted" else "Unable to play stream",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = playerErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Button(
                            onClick = {
                                playerErrorMessage = null
                                liveSourceAttempt = 0
                                reloadTrigger++
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            // Toddler-Proof Kids Locked Screen Overlay (Hold 2s, Parent Math Challenge, or Single Tap)
            if (isControlsLocked && !isInPipMode) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = controlsVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                ) {
                    val unlockHintText = when (kidsUnlockMode) {
                        KidsUnlockMode.HOLD_2S -> if (unlockHoldProgress > 0f) {
                            "Keep holding to unlock... ${(unlockHoldProgress * 100f).roundToInt()}%"
                        } else {
                            "Screen locked · Hold 2s to unlock"
                        }
                        KidsUnlockMode.MATH_CHALLENGE -> "Screen locked · Parent math unlock"
                        KidsUnlockMode.SINGLE_TAP -> "Screen locked · Tap to unlock"
                    }

                    val pillModifier = when (kidsUnlockMode) {
                        KidsUnlockMode.HOLD_2S -> Modifier.pointerInput(kidsUnlockMode) {
                            coroutineScope {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    controlsVisible = true
                                    unlockHoldProgress = 0f
                                    var unlocked = false
                                    val holdJob = launch {
                                        val steps = 40
                                        for (step in 1..steps) {
                                            delay(50L) // 40 * 50ms = 2000ms (2.0 seconds)
                                            unlockHoldProgress = step.toFloat() / steps.toFloat()
                                        }
                                        unlocked = true
                                        isControlsLocked = false
                                        controlsVisible = true
                                        unlockHoldProgress = 0f
                                    }
                                    do {
                                        val event = awaitPointerEvent()
                                    } while (event.changes.any { it.pressed } && !unlocked)
                                    holdJob.cancel()
                                    unlockHoldProgress = 0f
                                }
                            }
                        }
                        KidsUnlockMode.MATH_CHALLENGE -> Modifier.clickable {
                            val a = Random.nextInt(3, 10)
                            val b = Random.nextInt(4, 10)
                            val answer = a * b
                            val candidates = mutableSetOf(answer)
                            while (candidates.size < 4) {
                                val offset = listOf(-6, -4, -3, -2, 2, 3, 4, 6, 8).random()
                                val wrong = (answer + offset).coerceAtLeast(6)
                                if (wrong != answer) candidates.add(wrong)
                            }
                            mathFactorA = a
                            mathFactorB = b
                            mathOptions = candidates.shuffled()
                            mathErrorText = null
                            showMathUnlockDialog = true
                        }
                        KidsUnlockMode.SINGLE_TAP -> Modifier.clickable {
                            isControlsLocked = false
                            controlsVisible = true
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Black.copy(alpha = 0.82f),
                        modifier = pillModifier
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = "Unlock screen",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = unlockHintText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            if (kidsUnlockMode == KidsUnlockMode.HOLD_2S && unlockHoldProgress > 0f) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { unlockHoldProgress.coerceIn(0f, 1f) },
                                    color = YouTubeRed,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(4.dp)
                                )
                            }
                        }
                    }
                }
            } else if (!isInPipMode) {
                // ORIGINAL YOUTUBE PLAYER CONTROLS OVERLAY
                androidx.compose.animation.AnimatedVisibility(
                    visible = controlsVisible || playbackState == Player.STATE_ENDED,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.72f),
                                        Color.Black.copy(alpha = 0.22f),
                                        Color.Black.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    ) {
                        // 1. TOP BAR: Left (Collapse Chevron + Fullscreen Title/Channel) | Right (Audio, CC, Fit/Fill, Settings Gear)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(
                                    horizontal = if (isFullscreenLandscape) 16.dp else 6.dp,
                                    vertical = if (isFullscreenLandscape) 10.dp else 4.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (isFullscreenLandscape) {
                                        isFullscreenLandscape = false
                                    } else {
                                        onClosePlayer(if (isLiveStreamActive) 0L else exoPlayer.currentPosition)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Minimize or Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            // In Fullscreen, show Video Title + Channel Name in the top bar (just like YouTube!)
                            if (isFullscreenLandscape) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = video.uploaderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            // Top-Right Action Icons (Original YouTube Layout: Audio, CC, Zoom/Fit in Fullscreen, Settings Gear)
                            if ((!isUsingManifestTracks && video.audioTracks.size > 1) ||
                                (isUsingManifestTracks && liveAudioTracks.size > 1)
                            ) {
                                IconButton(onClick = { showAudioSheet = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Audio track",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Closed Captions (CC) Icon Button with YouTube-style red underline when active
                            val isCaptionActive = isAnyCaptionActive
                            IconButton(onClick = { showCaptionSheet = true }) {
                                Box(contentAlignment = Alignment.BottomCenter) {
                                    Icon(
                                        imageVector = if (isCaptionActive) {
                                            Icons.Rounded.ClosedCaption
                                        } else {
                                            Icons.Rounded.ClosedCaptionDisabled
                                        },
                                        contentDescription = "Subtitles / closed captions",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    if (isCaptionActive) {
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(2.5.dp)
                                                .background(YouTubeRed, RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                            }

                            // Quick Fit / Fill button in Fullscreen top bar
                            if (isFullscreenLandscape) {
                                IconButton(
                                    onClick = {
                                        isZoomedToFill = !isZoomedToFill
                                        zoomFeedbackText = if (isZoomedToFill) "Zoomed to fill" else "Original"
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isZoomedToFill) {
                                            Icons.Rounded.CropFree
                                        } else {
                                            Icons.Rounded.FitScreen
                                        },
                                        contentDescription = "Toggle Fit or Zoom to fill",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // 1-Tap Background Audio Play Button (minimizes straight to background without PiP)
                            IconButton(
                                onClick = {
                                    startBackgroundPlaybackNow()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = "Play in background (no PiP)",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Picture-in-Picture (PiP) Top Bar Icon Button
                            IconButton(
                                onClick = {
                                    onRequestPipMode()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "Picture-in-Picture (PiP)",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // YouTube Settings Gear Icon Button
                            IconButton(onClick = { showSettingsSheet = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }

                        // 2. CENTER CONTROLS: Translucent dark circles with crisp white icons (-10s, Play/Pause, +10s)
                        val showSeekButtons = !isLiveStreamActive || isLiveSeekable
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(if (isFullscreenLandscape) 48.dp else 36.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showSeekButtons) {
                                IconButton(
                                    onClick = {
                                        val newPos = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                        exoPlayer.seekTo(newPos)
                                        syncPlayerTiming()
                                        seekFeedbackSide = SeekSide.LEFT
                                    },
                                    modifier = Modifier
                                        .size(if (isFullscreenLandscape) 52.dp else 44.dp)
                                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay10,
                                        contentDescription = "Rewind 10 seconds",
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isFullscreenLandscape) 30.dp else 26.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (playbackState == Player.STATE_ENDED) {
                                        if (isLiveStreamActive) {
                                            exoPlayer.seekToDefaultPosition()
                                            exoPlayer.prepare()
                                        } else {
                                            exoPlayer.seekTo(0L)
                                        }
                                        exoPlayer.play()
                                    } else if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                },
                                modifier = Modifier
                                    .size(if (isFullscreenLandscape) 68.dp else 58.dp)
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                            ) {
                                val centerIcon = when {
                                    playbackState == Player.STATE_ENDED -> Icons.Rounded.Replay
                                    isPlaying -> Icons.Rounded.Pause
                                    else -> Icons.Rounded.PlayArrow
                                }
                                Icon(
                                    imageVector = centerIcon,
                                    contentDescription = "Play or Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isFullscreenLandscape) 40.dp else 34.dp)
                                )
                            }

                            if (showSeekButtons) {
                                IconButton(
                                    onClick = {
                                        if (isLiveStreamActive && behindLiveMs <= 12_000L) {
                                            exoPlayer.seekToDefaultPosition()
                                        } else {
                                            val maxDur = exoPlayer.duration.takeIf { it > 0 && it != C.TIME_UNSET } ?: Long.MAX_VALUE
                                            val newPos = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                            exoPlayer.seekTo(newPos)
                                        }
                                        syncPlayerTiming()
                                        seekFeedbackSide = SeekSide.RIGHT
                                    },
                                    modifier = Modifier
                                        .size(if (isFullscreenLandscape) 52.dp else 44.dp)
                                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Forward10,
                                        contentDescription = "Forward 10 seconds",
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isFullscreenLandscape) 30.dp else 26.dp)
                                    )
                                }
                            }
                        }

                        // 3. BOTTOM BAR: Timestamp + Fullscreen Toggle (above) + YouTube Red Seekbar + Fullscreen Quick Actions (below)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(
                                    start = if (isFullscreenLandscape) 20.dp else 12.dp,
                                    end = if (isFullscreenLandscape) 20.dp else 8.dp,
                                    bottom = if (isFullscreenLandscape) 12.dp else 2.dp
                                )
                        ) {
                            val safeDuration = durationMs.coerceAtLeast(1L)
                            val sliderFraction = when {
                                isLiveStreamActive && !isLiveSeekable -> 1f
                                isScrubbing -> scrubPositionFraction
                                isLiveStreamActive && isAtLiveEdge -> 1f
                                else -> (currentPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                            }
                            val bufferedFraction = if (isLiveStreamActive && !isLiveSeekable) {
                                1f
                            } else {
                                (bufferedPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                            }

                            val displayCurrentSeconds = if (isScrubbing) {
                                ((scrubPositionFraction * safeDuration) / 1000L).toLong()
                            } else {
                                currentPositionMs / 1000L
                            }
                            val displayTotalSeconds = (durationMs / 1000L).coerceAtLeast(0L)

                            val activeChapter = remember(video.chapters, displayCurrentSeconds) {
                                video.chapters.lastOrNull { it.startTimeSeconds <= displayCurrentSeconds }
                            }
                            val chapterFractions = remember(video.chapters, displayTotalSeconds, isLiveStreamActive) {
                                if (isLiveStreamActive || displayTotalSeconds <= 0L || video.chapters.isEmpty()) {
                                    emptyList()
                                } else {
                                    video.chapters
                                        .map { it.startTimeSeconds.toFloat() / displayTotalSeconds.toFloat() }
                                        .filter { it in 0.01f..0.99f }
                                }
                            }

                            // Scrubbing time + chapter preview bubble above seekbar
                            AnimatedVisibility(
                                visible = isScrubbing,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Black.copy(alpha = 0.85f)
                                ) {
                                    val previewLabel = when {
                                        isLiveStreamActive && scrubPositionFraction >= 0.98f -> "LIVE"
                                        isLiveStreamActive -> {
                                            val behindSec = ((1f - scrubPositionFraction) * safeDuration / 1000L)
                                                .toLong()
                                                .coerceAtLeast(1L)
                                            "-${formatDurationSeconds(behindSec)}"
                                        }
                                        activeChapter != null ->
                                            "${formatDurationSeconds(displayCurrentSeconds)}  •  ${activeChapter.title}"
                                        else -> formatDurationSeconds(displayCurrentSeconds)
                                    }
                                    Text(
                                        text = previewLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            // Row 1: LIVE indicator or Timestamp (0:12 / 4:20 • Chapter >) on left + Quality badge & Fullscreen icon on right
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isLiveStreamActive) {
                                    Surface(
                                        onClick = {
                                            if (!isAtLiveEdge) {
                                                exoPlayer.seekToDefaultPosition()
                                                exoPlayer.play()
                                                syncPlayerTiming()
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.Black.copy(alpha = 0.45f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(
                                                        color = if (isAtLiveEdge) YouTubeRed else Color.White.copy(alpha = 0.55f),
                                                        shape = CircleShape
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isAtLiveEdge) {
                                                    "LIVE"
                                                } else {
                                                    "LIVE  ·  -${formatDurationSeconds((behindLiveMs / 1000L).coerceAtLeast(1L))}"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (isAtLiveEdge) Color.White else Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clickable(enabled = video.chapters.isNotEmpty()) {
                                                showChaptersSheet = true
                                            }
                                    ) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold)) {
                                                    append(formatDurationSeconds(displayCurrentSeconds))
                                                }
                                                withStyle(SpanStyle(color = Color.White.copy(alpha = 0.7f))) {
                                                    append(" / ${formatDurationSeconds(displayTotalSeconds)}")
                                                }
                                                if (activeChapter != null) {
                                                    withStyle(SpanStyle(color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.SemiBold)) {
                                                        append("  •  ${activeChapter.title}")
                                                    }
                                                }
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (activeChapter != null) {
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = "View chapters",
                                                tint = Color.White.copy(alpha = 0.8f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Subtle current resolution badge next to fullscreen icon
                                    if (hasQualityOptions && !isFullscreenLandscape) {
                                        Surface(
                                            onClick = { showQualitySheet = true },
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.Black.copy(alpha = 0.55f)
                                        ) {
                                            Text(
                                                text = compactQualityLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }

                                    IconButton(
                                        onClick = { isFullscreenLandscape = !isFullscreenLandscape },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFullscreenLandscape) {
                                                Icons.Rounded.FullscreenExit
                                            } else {
                                                Icons.Rounded.Fullscreen
                                            },
                                            contentDescription = "Toggle Fullscreen",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }

                            // Row 2: Authentic YouTube Red Seekbar with Buffered Progress Track & Chapter Markers
                            val seekbarEnabled = !isLiveStreamActive || isLiveSeekable
                            YouTubeSeekBar(
                                value = sliderFraction,
                                bufferedFraction = bufferedFraction,
                                chapterFractions = chapterFractions,
                                isScrubbing = isScrubbing,
                                enabled = seekbarEnabled,
                                onValueChange = { fraction ->
                                    if (seekbarEnabled) {
                                        isScrubbing = true
                                        scrubPositionFraction = fraction
                                    }
                                },
                                onValueChangeFinished = {
                                    if (seekbarEnabled) {
                                        if (isLiveStreamActive && scrubPositionFraction >= 0.98f) {
                                            exoPlayer.seekToDefaultPosition()
                                            exoPlayer.play()
                                        } else {
                                            val seekTarget = (scrubPositionFraction * safeDuration).toLong()
                                            exoPlayer.seekTo(seekTarget)
                                            currentPositionMs = seekTarget
                                        }
                                        syncPlayerTiming()
                                    }
                                    isScrubbing = false
                                }
                            )

                            // Row 3 (Fullscreen Only): YouTube Fullscreen Bottom Quick-Actions Strip
                            if (isFullscreenLandscape) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (hasQualityOptions) {
                                            FullscreenQuickPill(
                                                icon = Icons.Rounded.HighQuality,
                                                label = compactQualityLabel,
                                                onClick = { showQualitySheet = true }
                                            )
                                        }
                                        if (hasAudioOptions) {
                                            FullscreenQuickPill(
                                                icon = Icons.Rounded.GraphicEq,
                                                label = "Audio: $currentAudioLabel",
                                                onClick = { showAudioSheet = true }
                                            )
                                        }
                                        FullscreenQuickPill(
                                            icon = Icons.Rounded.Speed,
                                            label = currentSpeedLabel,
                                            onClick = { showSpeedSheet = true }
                                        )
                                        FullscreenQuickPill(
                                            icon = if (isAnyCaptionActive) {
                                                Icons.Rounded.ClosedCaption
                                            } else {
                                                Icons.Rounded.ClosedCaptionDisabled
                                            },
                                            label = if (video.isLiveStream) {
                                                activeLiveCaption?.languageCode?.uppercase() ?: "CC"
                                            } else {
                                                selectedCaption?.languageCode?.uppercase() ?: "CC"
                                            },
                                            isActive = isAnyCaptionActive,
                                            onClick = { showCaptionSheet = true }
                                        )
                                        if (video.chapters.isNotEmpty()) {
                                            FullscreenQuickPill(
                                                icon = Icons.Rounded.FormatListBulleted,
                                                label = "Chapters (${video.chapters.size})",
                                                onClick = { showChaptersSheet = true }
                                            )
                                        }
                                        if (activePlaylist != null && activePlaylist.videos.isNotEmpty()) {
                                            FullscreenQuickPill(
                                                icon = Icons.Rounded.PlaylistPlay,
                                                label = "Playlist (${activePlaylistIndex + 1}/${activePlaylist.videos.size})",
                                                isActive = true,
                                                onClick = { showPlaylistSheet = true }
                                            )
                                        }
                                        if (!isLiveStreamActive) {
                                            FullscreenQuickPill(
                                                icon = if (isLoopEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                                label = if (isLoopEnabled) "Loop: On" else "Loop",
                                                isActive = isLoopEnabled,
                                                onClick = { isLoopEnabled = !isLoopEnabled }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FullscreenQuickPill(
                                            icon = if (isZoomedToFill) Icons.Rounded.CropFree else Icons.Rounded.FitScreen,
                                            label = if (isZoomedToFill) "Zoomed to fill" else "Original (Fit)",
                                            isActive = false,
                                            onClick = {
                                                isZoomedToFill = !isZoomedToFill
                                                zoomFeedbackText = if (isZoomedToFill) "Zoomed to fill" else "Original"
                                            }
                                        )
                                        FullscreenQuickPill(
                                            icon = Icons.Rounded.Lock,
                                            label = "Lock",
                                            onClick = {
                                                isControlsLocked = true
                                                controlsVisible = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // PORTRAIT WATCH PAGE DETAILS BELOW THE 16:9 VIDEO PLAYER (Original YouTube Watch UI Layout)
        if (!isFullscreenLandscape && !isInPipMode) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Video Title
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle metadata line (LIVE · Resolution · Audio · Ad-free)
                Text(
                    text = buildString {
                        if (isLiveStreamActive) {
                            append("● LIVE  ·  ")
                        }
                        append(activeQualityLabel)
                        if (hasAudioOptions) {
                            append("  ·  Audio: ")
                            append(currentAudioLabel)
                        }
                        if (isAnyCaptionActive) {
                            val ccCode = if (video.isLiveStream) {
                                activeLiveCaption?.languageCode?.uppercase().orEmpty()
                            } else {
                                selectedCaption?.languageCode?.uppercase().orEmpty()
                            }
                            append("  ·  CC")
                            if (ccCode.isNotBlank()) append(": $ccCode")
                        }
                        if (isLoopEnabled && !isLiveStreamActive) {
                            append("  ·  Looping")
                        }
                        if (backgroundPlayEnabled) {
                            append("  ·  Bg Play")
                        }
                        append("  ·  Ad-Free Stream")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Active Playlist Queue Banner (if watching a YouTube Playlist)
                if (activePlaylist != null && activePlaylist.videos.isNotEmpty()) {
                    Surface(
                        onClick = { showPlaylistSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF212121),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlaylistPlay,
                                contentDescription = null,
                                tint = YouTubeRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activePlaylist.title} (${activePlaylistIndex + 1}/${activePlaylist.videos.size})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val nextVideoTitle = activePlaylist.videos
                                    .getOrNull(activePlaylistIndex + 1)?.title
                                    ?: "End of playlist"
                                Text(
                                    text = "Next: $nextVideoTitle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onPlayPreviousInPlaylist(exoPlayer.currentPosition) },
                                enabled = activePlaylistIndex > 0,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous in playlist",
                                    tint = if (activePlaylistIndex > 0) Color.White else Color.White.copy(alpha = 0.3f)
                                )
                            }
                            IconButton(
                                onClick = { onPlayNextInPlaylist(exoPlayer.currentPosition) },
                                enabled = activePlaylistIndex + 1 < activePlaylist.videos.size,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next in playlist",
                                    tint = if (activePlaylistIndex + 1 < activePlaylist.videos.size) Color.White else Color.White.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // YouTube Channel Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Channel Avatar Circle
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF303030),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = video.uploaderName.firstOrNull()?.uppercase() ?: "Y",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.uploaderName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "PureTube Viewer",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    }

                    // Settings button pill on right of channel row
                    Surface(
                        onClick = { showSettingsSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Options",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // YouTube-style Horizontal Action Pills Row (Quality, Audio, Captions, Chapters, Playlist, Loop, Speed, Bg Play, PiP, Fullscreen, Share, Copy)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasQualityOptions) {
                        YouTubeActionChip(
                            icon = Icons.Rounded.HighQuality,
                            label = compactQualityLabel,
                            onClick = { showQualitySheet = true }
                        )
                    }

                    if (hasAudioOptions) {
                        YouTubeActionChip(
                            icon = Icons.Rounded.GraphicEq,
                            label = "Audio: $currentAudioLabel",
                            onClick = { showAudioSheet = true }
                        )
                    }

                    YouTubeActionChip(
                        icon = if (isAnyCaptionActive) {
                            Icons.Rounded.ClosedCaption
                        } else {
                            Icons.Rounded.ClosedCaptionDisabled
                        },
                        label = if (isAnyCaptionActive) {
                            val code = if (video.isLiveStream) {
                                activeLiveCaption?.languageCode?.uppercase()
                            } else {
                                selectedCaption?.languageCode?.uppercase()
                            }
                            if (!code.isNullOrBlank()) "CC: $code" else "CC: On"
                        } else {
                            "Captions"
                        },
                        isHighlighted = isAnyCaptionActive,
                        onClick = { showCaptionSheet = true }
                    )

                    if (video.chapters.isNotEmpty()) {
                        YouTubeActionChip(
                            icon = Icons.Rounded.FormatListBulleted,
                            label = "Chapters (${video.chapters.size})",
                            onClick = { showChaptersSheet = true }
                        )
                    }

                    if (activePlaylist != null && activePlaylist.videos.isNotEmpty()) {
                        YouTubeActionChip(
                            icon = Icons.Rounded.PlaylistPlay,
                            label = "Playlist (${activePlaylistIndex + 1}/${activePlaylist.videos.size})",
                            isHighlighted = true,
                            onClick = { showPlaylistSheet = true }
                        )
                    }

                    if (!isLiveStreamActive) {
                        YouTubeActionChip(
                            icon = if (isLoopEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            label = if (isLoopEnabled) "Loop: On" else "Loop",
                            isHighlighted = isLoopEnabled,
                            onClick = { isLoopEnabled = !isLoopEnabled }
                        )
                    }

                    YouTubeActionChip(
                        icon = Icons.Rounded.Speed,
                        label = "Speed: $currentSpeedLabel",
                        onClick = { showSpeedSheet = true }
                    )

                    YouTubeActionChip(
                        icon = Icons.Rounded.Headphones,
                        label = if (backgroundPlayEnabled) "Bg Play: On" else "Bg Play: Off",
                        isHighlighted = backgroundPlayEnabled,
                        onClick = {
                            val nextEnabled = !backgroundPlayEnabled
                            onToggleBackgroundPlay(nextEnabled)
                            if (nextEnabled) {
                                Toast.makeText(
                                    context,
                                    "Background play On · Leave app or lock screen to keep listening",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )

                    YouTubeActionChip(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        label = "PiP",
                        onClick = { onRequestPipMode() }
                    )

                    YouTubeActionChip(
                        icon = Icons.Rounded.Fullscreen,
                        label = "Fullscreen",
                        onClick = { isFullscreenLandscape = true }
                    )

                    YouTubeActionChip(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, video.title)
                                putExtra(Intent.EXTRA_TEXT, video.originalUrl)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share video link"))
                        }
                    )

                    YouTubeActionChip(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy link",
                        onClick = {
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("YouTube URL", video.originalUrl))
                            Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // YouTube-style Expandable Video Description Card with Clickable Timestamps
                if (!hideVideoDescription) {
                Surface(
                    onClick = { isDescriptionExpanded = !isDescriptionExpanded },
                    shape = RoundedCornerShape(12.dp),
                    color = YouTubeCardSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val statsHeadline = remember(video.isLiveStream, video.viewCount, video.uploadDate, video.likeCount) {
                                buildList {
                                    if (video.isLiveStream) {
                                        if (video.viewCount > 0L) {
                                            add("${formatCompactCount(video.viewCount)} watching")
                                        } else {
                                            add("Live broadcast")
                                        }
                                    } else if (video.viewCount >= 0L) {
                                        add("${formatCompactCount(video.viewCount)} views")
                                    }
                                    if (video.uploadDate.isNotBlank()) {
                                        add(video.uploadDate)
                                    }
                                    if (video.likeCount > 0L) {
                                        add("${formatCompactCount(video.likeCount)} likes")
                                    }
                                }.joinToString("  •  ").ifBlank { "Description" }
                            }

                            Text(
                                text = statsHeadline,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isDescriptionExpanded) "Show less" else "More",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = if (isDescriptionExpanded) {
                                        Icons.Rounded.ExpandLess
                                    } else {
                                        Icons.Rounded.ExpandMore
                                    },
                                    contentDescription = if (isDescriptionExpanded) "Collapse description" else "Expand description",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        val bodyText = video.description.ifBlank { "No description provided for this video." }
                        val annotatedDescription = remember(bodyText, video.durationSeconds) {
                            buildClickableDescriptionAnnotatedString(
                                text = bodyText,
                                maxDurationSeconds = video.durationSeconds,
                                onTimestampClick = { targetSeconds ->
                                    val seekMs = (targetSeconds * 1000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(seekMs)
                                    exoPlayer.play()
                                    currentPositionMs = seekMs
                                    Toast.makeText(
                                        context,
                                        "Jumped to ${formatDurationSeconds(targetSeconds)}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }

                        if (isDescriptionExpanded) {
                            SelectionContainer {
                                Text(
                                    text = annotatedDescription,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }
                        } else {
                            Text(
                                text = annotatedDescription,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = Color.White.copy(alpha = 0.75f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                }
            }
        }
    }

    // =========================================================================
    // BOTTOM SHEETS (YouTube Unified Settings Menu + Individual Option Sheets)
    // =========================================================================

    // 0. Unified YouTube Player Settings Bottom Sheet (Opened via top-right ⚙️ Gear icon)
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = Color(0xFF212121),
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                // 1. Quality
                if (hasQualityOptions) {
                    YouTubeSettingsRow(
                        icon = Icons.Rounded.HighQuality,
                        title = "Quality",
                        valueText = activeQualityLabel,
                        onClick = {
                            showSettingsSheet = false
                            showQualitySheet = true
                        }
                    )
                }

                // 2. Playback speed
                YouTubeSettingsRow(
                    icon = Icons.Rounded.Speed,
                    title = "Playback speed",
                    valueText = currentSpeedLabel,
                    onClick = {
                        showSettingsSheet = false
                        showSpeedSheet = true
                    }
                )

                // 3. Captions
                YouTubeSettingsRow(
                    icon = if (isAnyCaptionActive) {
                        Icons.Rounded.ClosedCaption
                    } else {
                        Icons.Rounded.ClosedCaptionDisabled
                    },
                    title = "Captions",
                    valueText = currentCaptionLabel,
                    onClick = {
                        showSettingsSheet = false
                        showCaptionSheet = true
                    }
                )

                // 4. Audio track
                if (hasAudioOptions) {
                    YouTubeSettingsRow(
                        icon = Icons.Rounded.GraphicEq,
                        title = "Audio track",
                        valueText = currentAudioLabel,
                        onClick = {
                            showSettingsSheet = false
                            showAudioSheet = true
                        }
                    )
                }

                // 5. Video Chapters
                if (video.chapters.isNotEmpty()) {
                    YouTubeSettingsRow(
                        icon = Icons.Rounded.FormatListBulleted,
                        title = "Chapters",
                        valueText = "${video.chapters.size} chapters",
                        onClick = {
                            showSettingsSheet = false
                            showChaptersSheet = true
                        }
                    )
                }

                // 5b. Playlist Queue (if watching a playlist)
                if (activePlaylist != null && activePlaylist.videos.isNotEmpty()) {
                    YouTubeSettingsRow(
                        icon = Icons.Rounded.PlaylistPlay,
                        title = "Playlist queue",
                        valueText = "${activePlaylistIndex + 1} / ${activePlaylist.videos.size}",
                        onClick = {
                            showSettingsSheet = false
                            showPlaylistSheet = true
                        }
                    )
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // 6. Loop video (Single-video Repeat toggle; hidden on live broadcasts)
                if (!isLiveStreamActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isLoopEnabled = !isLoopEnabled
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isLoopEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Loop video",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (isLoopEnabled) "Repeating current video continuously" else "Off (Play once)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                        Switch(
                            checked = isLoopEnabled,
                            onCheckedChange = { checked ->
                                isLoopEnabled = checked
                            }
                        )
                    }
                }

                // 7. Background audio play toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onToggleBackgroundPlay(!backgroundPlayEnabled)
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Background play",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Keep audio playing when leaving app or screen is off (no PiP needed)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    Switch(
                        checked = backgroundPlayEnabled,
                        onCheckedChange = { checked ->
                            onToggleBackgroundPlay(checked)
                        }
                    )
                }

                // 7b. 1-Tap Listen in background immediately (no PiP window)
                YouTubeSettingsRow(
                    icon = Icons.Rounded.Headphones,
                    title = "Listen in background now",
                    valueText = "Audio only",
                    onClick = {
                        showSettingsSheet = false
                        startBackgroundPlaybackNow()
                    }
                )

                // 8. Picture-in-Picture (PiP) mode
                YouTubeSettingsRow(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    title = "Picture-in-Picture (PiP)",
                    valueText = "Floating window",
                    onClick = {
                        showSettingsSheet = false
                        onRequestPipMode()
                    }
                )

                // 8. Zoom to fill screen (Pinch fit / fill toggle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isFullscreenLandscape) {
                                isFullscreenLandscape = true
                                isZoomedToFill = true
                                zoomFeedbackText = "Zoomed to fill"
                            } else {
                                isZoomedToFill = !isZoomedToFill
                                zoomFeedbackText = if (isZoomedToFill) "Zoomed to fill" else "Original"
                            }
                            showSettingsSheet = false
                        }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isZoomedToFill) Icons.Rounded.CropFree else Icons.Rounded.FitScreen,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Zoom to fill screen",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (isZoomedToFill) "Zoomed to fill (Pinch in for Original)" else "Original fit (Pinch out in fullscreen to fill)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    Switch(
                        checked = isZoomedToFill && isFullscreenLandscape,
                        onCheckedChange = { checked ->
                            if (checked && !isFullscreenLandscape) {
                                isFullscreenLandscape = true
                            }
                            isZoomedToFill = checked
                            zoomFeedbackText = if (checked) "Zoomed to fill" else "Original"
                            showSettingsSheet = false
                        }
                    )
                }

                // 9. Lock screen
                YouTubeSettingsRow(
                    icon = Icons.Rounded.Lock,
                    title = "Lock screen",
                    valueText = "Prevent accidental touches",
                    onClick = {
                        showSettingsSheet = false
                        isControlsLocked = true
                        controlsVisible = true
                    }
                )
            }
        }
    }

    // 0b. Video Chapters Bottom Sheet
    if (showChaptersSheet && video.chapters.isNotEmpty()) {
        val currentSec = (currentPositionMs / 1000L).coerceAtLeast(0L)
        val currentChap = video.chapters.lastOrNull { it.startTimeSeconds <= currentSec }

        ModalBottomSheet(
            onDismissRequest = { showChaptersSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Video Chapters (${video.chapters.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )

                video.chapters.forEach { chapter ->
                    val isCurrent = currentChap?.startTimeSeconds == chapter.startTimeSeconds
                    ListItem(
                        leadingContent = {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isCurrent) {
                                    YouTubeRed.copy(alpha = 0.18f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            ) {
                                Text(
                                    text = formatDurationSeconds(chapter.startTimeSeconds),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCurrent) YouTubeRed else YouTubeBlueLink,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        },
                        headlineContent = {
                            Text(
                                text = chapter.title,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        trailingContent = {
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Playing",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            val targetMs = chapter.startTimeSeconds * 1000L
                            exoPlayer.seekTo(targetMs)
                            exoPlayer.play()
                            currentPositionMs = targetMs
                            showChaptersSheet = false
                        }
                    )
                }
            }
        }
    }

    // 1. Captions / Subtitles Bottom Sheet
    if (showCaptionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCaptionSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Captions (Subtitles)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )

                if (video.isLiveStream) {
                    val isOffSelected = selectedLiveCaptionId == null
                    ListItem(
                        headlineContent = {
                            Text(
                                text = if (liveCaptionTracks.isEmpty()) "Off (No live captions available)" else "Off",
                                fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        trailingContent = {
                            if (isOffSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            selectedLiveCaptionId = null
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                .buildUpon()
                                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                .build()
                            showCaptionSheet = false
                        }
                    )

                    liveCaptionTracks.forEach { caption ->
                        val isSelected = caption.id == selectedLiveCaptionId
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = caption.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable {
                                selectedLiveCaptionId = caption.id
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                    .setOverrideForType(TrackSelectionOverride(caption.group, caption.trackIndex))
                                    .build()
                                showCaptionSheet = false
                            }
                        )
                    }
                } else {
                    val isOffSelected = selectedCaption == null
                    ListItem(
                        headlineContent = {
                            Text(
                                text = if (video.captions.isEmpty()) "Off (No captions available for this video)" else "Off",
                                fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        trailingContent = {
                            if (isOffSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            onSelectCaption(null, exoPlayer.currentPosition)
                            showCaptionSheet = false
                        }
                    )

                    video.captions.forEach { caption ->
                        val isSelected = caption.id == selectedCaption?.id
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = caption.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable {
                                onSelectCaption(caption, exoPlayer.currentPosition)
                                showCaptionSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    // 2. Audio Track Switch Bottom Sheet (Original / Dubbed / Translated & Live Manifest Audio Tracks)
    if (showAudioSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAudioSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Audio Track",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
                Text(
                    text = "Defaults to Original audio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )

                if (isUsingManifestTracks) {
                    liveAudioTracks.forEach { track ->
                        val isSelected = track.id == selectedLiveAudioId
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = track.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable {
                                selectedLiveAudioId = track.id
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setOverrideForType(TrackSelectionOverride(track.group, track.trackIndex))
                                    .build()
                                showAudioSheet = false
                            }
                        )
                    }
                } else {
                    video.audioTracks.forEach { track ->
                        val isSelected = track.id == selectedAudioTrack?.id
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = track.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            supportingContent = if (track.isOriginal) {
                                { Text("Default original track") }
                            } else null,
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable {
                                onSelectAudioTrack(track, exoPlayer.currentPosition)
                                showAudioSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    // 3. Quality Selection Bottom Sheet (VOD Adaptive Qualities & Live HLS/DASH Manifest Qualities)
    if (showQualitySheet) {
        ModalBottomSheet(
            onDismissRequest = { showQualitySheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Video Quality",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )

                if (isUsingManifestTracks) {
                    val isAutoSelected = selectedLiveQualityId == null
                    ListItem(
                        headlineContent = {
                            Text(
                                text = if (!activeAutoVideoLabel.isNullOrBlank() && isAutoSelected) {
                                    "Auto ($activeAutoVideoLabel)"
                                } else {
                                    "Auto (Recommended)"
                                },
                                fontWeight = if (isAutoSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        supportingContent = { Text("Adapts smoothly to your connection") },
                        trailingContent = {
                            if (isAutoSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            selectedLiveQualityId = null
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                .buildUpon()
                                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                                .build()
                            showQualitySheet = false
                        }
                    )

                    liveQualityTracks.forEach { option ->
                        val isSelected = option.id == selectedLiveQualityId
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = option.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable {
                                selectedLiveQualityId = option.id
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setOverrideForType(TrackSelectionOverride(option.group, option.trackIndex))
                                    .build()
                                showQualitySheet = false
                            }
                        )
                    }
                } else {
                    video.qualities.forEach { option ->
                        val isSelected = option.label == selectedQuality?.label
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = option.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingContent = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onSelectQuality(option, exoPlayer.currentPosition)
                                showQualitySheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    // 4. Playback Speed Bottom Sheet
    if (showSpeedSheet) {
        val speeds = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Playback Speed",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                speeds.forEach { speed ->
                    val isSelected = speed == playbackSpeed
                    ListItem(
                        headlineContent = {
                            Text(
                                text = if (speed == 1.0f) "Normal" else "${speed}x",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        trailingContent = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            onSelectSpeed(speed)
                            showSpeedSheet = false
                        }
                    )
                }
            }
        }
    }

    // 5. Playlist Queue Bottom Sheet
    if (showPlaylistSheet && activePlaylist != null && activePlaylist.videos.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePlaylist.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activePlaylist.uploaderName}  •  ${activePlaylistIndex + 1} / ${activePlaylist.videos.size} videos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                activePlaylist.videos.forEachIndexed { index, item ->
                    val isCurrent = index == activePlaylistIndex
                    ListItem(
                        leadingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isCurrent) YouTubeRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(24.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(88.dp)
                                        .height(50.dp)
                                        .background(Color.Black, RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = item.thumbnailUrl,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (item.durationSeconds > 0L) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color.Black.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(3.dp)
                                        ) {
                                            Text(
                                                text = formatDurationSeconds(item.durationSeconds),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        headlineContent = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        supportingContent = {
                            Text(
                                text = item.uploaderName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingContent = {
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Now playing",
                                    tint = YouTubeRed
                                )
                            }
                        },
                        modifier = Modifier.clickable {
                            showPlaylistSheet = false
                            if (!isCurrent) {
                                onSelectPlaylistVideo(index, exoPlayer.currentPosition)
                            }
                        }
                    )
                }
            }
        }
    }

    // 6. Parent Math Challenge Unlock Dialog (Toddler-Proof Screen Unlock)
    if (showMathUnlockDialog) {
        val correctAnswer = mathFactorA * mathFactorB
        AlertDialog(
            onDismissRequest = { showMathUnlockDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.LockOpen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Parent Unlock Gate",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Solve this quick multiplication to unlock the player controls:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "$mathFactorA × $mathFactorB = ?",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(vertical = 16.dp, horizontal = 20.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    }
                    if (mathErrorText != null) {
                        Text(
                            text = mathErrorText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        mathOptions.forEach { option ->
                            OutlinedButton(
                                onClick = {
                                    if (option == correctAnswer) {
                                        showMathUnlockDialog = false
                                        isControlsLocked = false
                                        controlsVisible = true
                                    } else {
                                        mathErrorText = "Not quite — try again!"
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = option.toString(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMathUnlockDialog = false }) {
                    Text("Keep Locked")
                }
            }
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YouTubeSeekBar(
    value: Float,
    bufferedFraction: Float,
    chapterFractions: List<Float> = emptyList(),
    isScrubbing: Boolean,
    enabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    Slider(
        value = value,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp),
        thumb = {
            if (enabled) {
                Box(
                    modifier = Modifier
                        .size(if (isScrubbing) 18.dp else 12.dp)
                        .background(YouTubeRed, CircleShape)
                )
            } else {
                Spacer(modifier = Modifier.size(0.dp))
            }
        },
        track = {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isScrubbing) 5.dp else 3.dp)
            ) {
                val strokeWidth = size.height
                val centerY = size.height / 2f

                // 1. Unplayed background track
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )

                // 2. Buffered progress track
                val bufferedEnd = (size.width * bufferedFraction.coerceIn(0f, 1f))
                if (bufferedEnd > 0f) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.62f),
                        start = Offset(0f, centerY),
                        end = Offset(bufferedEnd, centerY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }

                // 3. Active YouTube Red progress track
                val activeEnd = (size.width * value.coerceIn(0f, 1f))
                if (activeEnd > 0f) {
                    drawLine(
                        color = YouTubeRed,
                        start = Offset(0f, centerY),
                        end = Offset(activeEnd, centerY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }

                // 4. Video Chapter Boundary Tick Marks (YouTube-style dark gap ticks)
                if (chapterFractions.isNotEmpty()) {
                    val gapWidth = 2.5.dp.toPx()
                    chapterFractions.forEach { frac ->
                        val tickX = size.width * frac.coerceIn(0f, 1f)
                        drawLine(
                            color = Color.Black.copy(alpha = 0.9f),
                            start = Offset(tickX, 0f),
                            end = Offset(tickX, size.height),
                            strokeWidth = gapWidth
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun YouTubeActionChip(
    icon: ImageVector,
    label: String,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isHighlighted) Color.White.copy(alpha = 0.22f) else YouTubeChipSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FullscreenQuickPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) {
            Color.White.copy(alpha = 0.26f)
        } else {
            Color.White.copy(alpha = 0.16f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun YouTubeSettingsRow(
    icon: ImageVector,
    title: String,
    valueText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(UnstableApi::class)
private fun createAdaptiveOrProgressiveSource(
    dataSourceFactory: DataSource.Factory,
    streamUrl: String,
    dashManifestXml: String?,
    mediaMetadata: MediaMetadata
): MediaSource {
    val mediaItem = MediaItem.Builder()
        .setUri(streamUrl)
        .setMediaMetadata(mediaMetadata)
        .build()
    if (!dashManifestXml.isNullOrBlank()) {
        val dashSource = runCatching {
            val manifest = ByteArrayInputStream(dashManifestXml.toByteArray(Charsets.UTF_8)).use { input ->
                DashManifestParser().parse(Uri.parse(streamUrl), input)
            }
            DashMediaSource.Factory(dataSourceFactory).createMediaSource(manifest, mediaItem)
        }.getOrNull()
        if (dashSource != null) {
            return dashSource
        }
    }
    return ProgressiveMediaSource.Factory(dataSourceFactory)
        .createMediaSource(mediaItem)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun formatCompactCount(count: Long): String {
    return when {
        count >= 1_000_000_000L -> String.format(java.util.Locale.US, "%.1fB", count / 1_000_000_000.0).removeSuffix(".0B") + if (String.format(java.util.Locale.US, "%.1fB", count / 1_000_000_000.0).endsWith(".0B")) "B" else ""
        count >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
        count >= 10_000L -> String.format(java.util.Locale.US, "%.1fK", count / 1_000.0).replace(".0K", "K")
        count >= 1_000L -> java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(count)
        else -> count.toString()
    }
}

private val DescriptionTimestampRegex = Regex("""\b(\d{1,2}:\d{2}(?::\d{2})?)\b""")

private fun buildClickableDescriptionAnnotatedString(
    text: String,
    maxDurationSeconds: Long,
    onTimestampClick: (Long) -> Unit
): AnnotatedString {
    return buildAnnotatedString {
        var lastIndex = 0
        for (match in DescriptionTimestampRegex.findAll(text)) {
            val start = match.range.first
            val endExclusive = match.range.last + 1
            val tsText = match.groupValues[1]
            val parsedSeconds = YoutubeStreamExtractor.parseTimestampToSeconds(tsText)

            if (start > lastIndex) {
                append(text.substring(lastIndex, start))
            }

            if (parsedSeconds != null && (maxDurationSeconds <= 0L || parsedSeconds <= maxDurationSeconds)) {
                val link = LinkAnnotation.Clickable(
                    tag = "ts_$parsedSeconds",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = YouTubeBlueLink,
                            fontWeight = FontWeight.SemiBold
                        )
                    ),
                    linkInteractionListener = {
                        onTimestampClick(parsedSeconds)
                    }
                )
                withLink(link) {
                    append(tsText)
                }
            } else {
                append(tsText)
            }
            lastIndex = endExclusive
        }
        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}
