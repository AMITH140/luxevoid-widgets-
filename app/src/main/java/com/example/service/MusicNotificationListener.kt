package com.example.service

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import androidx.core.content.ContextCompat
import com.example.widget.MusicSnapshot
import com.example.widget.MusicWidgetProvider
import com.example.widget.MusicWidgetState

class MusicNotificationListener : NotificationListenerService() {
    private var currentController: MediaController? = null
    private val handler = Handler(Looper.getMainLooper())
    private val progressTick = object : Runnable {
        override fun run() {
            updateWidget()
            if (currentController?.playbackState?.state == PlaybackState.STATE_PLAYING) {
                handler.postDelayed(this, 1000L)
            }
        }
    }

    private val callback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateWidget()
            scheduleProgress()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateWidget()
        }
    }

    private val controlReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val command = intent?.getStringExtra(MusicWidgetState.EXTRA_COMMAND) ?: return
            val controller = currentController ?: return
            when (command) {
                "TOGGLE" -> {
                    if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
                        controller.transportControls.pause()
                    } else {
                        controller.transportControls.play()
                    }
                }
                "NEXT" -> controller.transportControls.skipToNext()
                "PREV" -> controller.transportControls.skipToPrevious()
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        ContextCompat.registerReceiver(
            this,
            controlReceiver,
            IntentFilter(MusicWidgetState.ACTION_SERVICE_CONTROL),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val mediaSessionManager = getSystemService(MediaSessionManager::class.java) ?: return
        val componentName = ComponentName(this, MusicNotificationListener::class.java)
        try {
            mediaSessionManager.addOnActiveSessionsChangedListener({ controllers ->
                handleControllers(controllers)
            }, componentName)
            handleControllers(mediaSessionManager.getActiveSessions(componentName))
        } catch (_: Exception) {
            updateWidget()
        }
    }

    override fun onListenerDisconnected() {
        handler.removeCallbacks(progressTick)
        currentController?.unregisterCallback(callback)
        currentController = null
        try {
            unregisterReceiver(controlReceiver)
        } catch (_: Exception) {
        }
        super.onListenerDisconnected()
    }

    private fun handleControllers(controllers: List<MediaController>?) {
        currentController?.unregisterCallback(callback)
        currentController = controllers?.firstOrNull()
        currentController?.registerCallback(callback)
        updateWidget()
        scheduleProgress()
    }

    private fun scheduleProgress() {
        handler.removeCallbacks(progressTick)
        if (currentController?.playbackState?.state == PlaybackState.STATE_PLAYING) {
            handler.postDelayed(progressTick, 1000L)
        }
    }

    private fun updateWidget() {
        val metadata = currentController?.metadata
        val state = currentController?.playbackState
        val snapshot = MusicSnapshot(
            title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "NO MEDIA",
            artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "--",
            isPlaying = state?.state == PlaybackState.STATE_PLAYING,
            progressMs = state?.position ?: 0L,
            durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        )
        MusicWidgetState.save(this, snapshot)
        val intent = Intent(this, MusicWidgetProvider::class.java).apply {
            action = MusicWidgetState.ACTION_UPDATE
            putExtra(MusicWidgetState.EXTRA_TITLE, snapshot.title)
            putExtra(MusicWidgetState.EXTRA_ARTIST, snapshot.artist)
            putExtra(MusicWidgetState.EXTRA_PLAYING, snapshot.isPlaying)
            putExtra(MusicWidgetState.EXTRA_PROGRESS, snapshot.progressMs)
            putExtra(MusicWidgetState.EXTRA_DURATION, snapshot.durationMs)
        }
        sendBroadcast(intent)
    }
}
