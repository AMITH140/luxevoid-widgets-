package com.example.widget

import android.content.Context
import com.example.R

data class MusicSnapshot(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val progressMs: Long,
    val durationMs: Long
) {
    val progressPercent: Int
        get() = if (durationMs > 0) ((progressMs * 100) / durationMs).toInt().coerceIn(0, 100) else 0

    val playIcon: Int
        get() = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
}

object MusicWidgetState {
    private const val PREFS = "luxe_music"
    const val ACTION_UPDATE = "com.avero.luxewidgets.UPDATE_MUSIC_WIDGET"
    const val ACTION_CONTROL = "com.avero.luxewidgets.MUSIC_CONTROL"
    const val ACTION_SERVICE_CONTROL = "com.avero.luxewidgets.SERVICE_MUSIC_CONTROL"
    const val EXTRA_TITLE = "TITLE"
    const val EXTRA_ARTIST = "ARTIST"
    const val EXTRA_PLAYING = "IS_PLAYING"
    const val EXTRA_PROGRESS = "PROGRESS"
    const val EXTRA_DURATION = "DURATION"
    const val EXTRA_COMMAND = "COMMAND"

    fun save(context: Context, snapshot: MusicSnapshot) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(EXTRA_TITLE, snapshot.title)
            .putString(EXTRA_ARTIST, snapshot.artist)
            .putBoolean(EXTRA_PLAYING, snapshot.isPlaying)
            .putLong(EXTRA_PROGRESS, snapshot.progressMs)
            .putLong(EXTRA_DURATION, snapshot.durationMs)
            .apply()
    }

    fun load(context: Context): MusicSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return MusicSnapshot(
            title = prefs.getString(EXTRA_TITLE, null) ?: "NO MEDIA",
            artist = prefs.getString(EXTRA_ARTIST, null) ?: "Enable notification access",
            isPlaying = prefs.getBoolean(EXTRA_PLAYING, false),
            progressMs = prefs.getLong(EXTRA_PROGRESS, 0L),
            durationMs = prefs.getLong(EXTRA_DURATION, 0L)
        )
    }

    fun formatTime(millis: Long): String {
        if (millis <= 0L) return "0:00"
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%d:%02d".format(minutes, seconds)
    }
}
