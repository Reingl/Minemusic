package com.stl.probe

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.*
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.widget.*

/** Exists only so Android lets the app list media sessions. It reads no notifications. */
class Listener : NotificationListenerService()

class MainActivity : Activity() {
    private lateinit var out: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() { out.text = report(); handler.postDelayed(this, 500) }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        out = TextView(this).apply { textSize = 16f; setTextIsSelectable(false) }
        val grant = Button(this).apply {
            text = "Grant notification access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(grant); addView(out)
        }
        setContentView(ScrollView(this).apply { addView(box) })
    }

    override fun onResume() { super.onResume(); handler.post(tick) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }

    private fun report(): String {
        val sessions = try {
            getSystemService(MediaSessionManager::class.java)
                .getActiveSessions(ComponentName(this, Listener::class.java))
        } catch (e: SecurityException) { return "Notification access is not granted." }
        if (sessions.isEmpty()) return "No media sessions. Start a song."
        return sessions.joinToString("\n\n") { c ->
            val md = c.metadata
            val st = c.playbackState
            val playing = st?.state == PlaybackState.STATE_PLAYING
            var pos = st?.position ?: -1L
            if (st != null && playing && pos >= 0)
                pos += ((SystemClock.elapsedRealtime() - st.lastPositionUpdateTime) * st.playbackSpeed).toLong()
            val length = md?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
            val art = md?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: md?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            """
            App: ${c.packageName}
            Title: ${md?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "missing"}
            Artist: ${md?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: "missing"}
            Album: ${md?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: "missing"}
            State: ${if (playing) "playing" else "not playing (${st?.state})"}
            Position: ${if (pos < 0) "unknown" else time(pos)} / ${if (length > 0) time(length) else "unknown"}
            Artwork: ${if (art != null) "yes" else "no"}
            """.trimIndent()
        }
    }

    private fun time(ms: Long) = "%d:%04.1f".format(ms / 60000, ms % 60000 / 1000.0)
}
