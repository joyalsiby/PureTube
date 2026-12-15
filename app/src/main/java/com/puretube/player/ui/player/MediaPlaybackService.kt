package com.puretube.player.ui.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Lightweight Foreground Service (`foregroundServiceType="mediaPlayback"`) that keeps
 * PureTube audio playback alive reliably when the user leaves the app, switches apps,
 * or turns off the screen—without requiring Picture-in-Picture (PiP).
 */
class MediaPlaybackService : Service() {

    companion object {
        const val ACTION_START_FOREGROUND = "com.puretube.player.SERVICE_START_FOREGROUND"
        const val ACTION_DETACH_FOREGROUND = "com.puretube.player.SERVICE_DETACH_FOREGROUND"
        const val ACTION_STOP_SERVICE = "com.puretube.player.SERVICE_STOP_SERVICE"

        @Volatile
        var activeNotification: Notification? = null

        @Volatile
        var isForegroundRunning: Boolean = false

        @Volatile
        var onTaskRemovedCallback: (() -> Unit)? = null

        fun startOrUpdateForeground(context: Context, notification: Notification) {
            val appCtx = context.applicationContext
            activeNotification = notification
            if (isForegroundRunning) {
                runCatching {
                    val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.notify(MediaPlaybackNotificationManager.NOTIFICATION_ID, notification)
                }
                return
            }

            val intent = Intent(appCtx, MediaPlaybackService::class.java).apply {
                action = ACTION_START_FOREGROUND
            }
            val started = runCatching {
                ContextCompat.startForegroundService(appCtx, intent)
                true
            }.getOrDefault(false)

            // Fallback to posting a standard notification if OS restricts FGS start
            if (!started) {
                runCatching {
                    val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.notify(MediaPlaybackNotificationManager.NOTIFICATION_ID, notification)
                }
            }
        }

        fun detachForeground(context: Context, notification: Notification?) {
            val appCtx = context.applicationContext
            activeNotification = notification
            if (isForegroundRunning) {
                runCatching {
                    val intent = Intent(appCtx, MediaPlaybackService::class.java).apply {
                        action = ACTION_DETACH_FOREGROUND
                    }
                    appCtx.startService(intent)
                }
            }
            if (notification != null) {
                runCatching {
                    val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.notify(MediaPlaybackNotificationManager.NOTIFICATION_ID, notification)
                }
            }
        }

        fun stopService(context: Context) {
            val appCtx = context.applicationContext
            activeNotification = null
            onTaskRemovedCallback = null
            if (isForegroundRunning) {
                runCatching {
                    val intent = Intent(appCtx, MediaPlaybackService::class.java).apply {
                        action = ACTION_STOP_SERVICE
                    }
                    appCtx.startService(intent)
                }
            } else {
                runCatching {
                    appCtx.stopService(Intent(appCtx, MediaPlaybackService::class.java))
                }
            }
            isForegroundRunning = false
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_FOREGROUND, null -> {
                val notification = activeNotification
                val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                } else {
                    0
                }

                if (notification != null) {
                    runCatching {
                        ServiceCompat.startForeground(
                            this,
                            MediaPlaybackNotificationManager.NOTIFICATION_ID,
                            notification,
                            fgType
                        )
                        isForegroundRunning = true
                    }.onFailure {
                        isForegroundRunning = false
                        stopSelf()
                    }
                } else {
                    // Android O+ requires startForeground() after startForegroundService() even if stopping immediately
                    runCatching {
                        ServiceCompat.startForeground(
                            this,
                            MediaPlaybackNotificationManager.NOTIFICATION_ID,
                            buildMinimalFallbackNotification(),
                            fgType
                        )
                    }
                    runCatching {
                        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    }
                    isForegroundRunning = false
                    stopSelf()
                }
            }

            ACTION_DETACH_FOREGROUND -> {
                runCatching {
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
                }
                isForegroundRunning = false
            }

            ACTION_STOP_SERVICE -> {
                runCatching {
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                }
                isForegroundRunning = false
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        onTaskRemovedCallback?.invoke()
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        isForegroundRunning = false
        stopSelf()
    }

    override fun onDestroy() {
        isForegroundRunning = false
        super.onDestroy()
    }

    private fun buildMinimalFallbackNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                MediaPlaybackNotificationManager.CHANNEL_ID,
                "PureTube Video Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            nm?.createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, MediaPlaybackNotificationManager.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("PureTube")
            .setSilent(true)
            .build()
    }
}
