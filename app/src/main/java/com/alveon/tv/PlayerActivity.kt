package com.alveon.tv

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.Executors

/** Plays a file from YOUR Jellyfin server. First tries the original file, then a converted (HLS) stream. */
class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var view: PlayerView
    private var triedHls = false
    private var direct = ""
    private var hls = ""
    private var resumeMs = 0L

    private var server = ""
    private var token = ""
    private var itemId = ""
    private val sessionId = UUID.randomUUID().toString().replace("-", "")
    private var isConverted = false
    private var ready = false      // the current stream has loaded, so its position is real
    private var reporting = false  // Jellyfin has been told that playback started
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            report("/Progress")
            handler.postDelayed(this, 10_000)
        }
    }

    companion object {
        // One thread keeps the reports in order, and it outlives the screen so the last one is sent.
        private val reports = Executors.newSingleThreadExecutor()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        server = intent.getStringExtra("server") ?: ""
        token = intent.getStringExtra("token") ?: ""
        itemId = intent.getStringExtra("id") ?: ""
        val id = itemId
        resumeMs = intent.getLongExtra("resume", 0L)

        direct = server + "/Videos/" + id + "/stream?static=true&MediaSourceId=" + id + "&api_key=" + token
        hls = server + "/Videos/" + id + "/master.m3u8?MediaSourceId=" + id +
            "&VideoCodec=h264&AudioCodec=aac,mp3&TranscodingMaxAudioChannels=2&VideoBitrate=8000000" +
            "&DeviceId=alveon-tv-app&PlaySessionId=" + sessionId + "&api_key=" + token

        view = PlayerView(this)
        view.setBackgroundColor(Color.BLACK)
        view.isFocusable = true
        view.controllerShowTimeoutMs = 4000
        setContentView(view)
        view.requestFocus()

        start(direct, false)
    }

    private fun start(url: String, isHls: Boolean) {
        player?.release()
        ready = false
        isConverted = isHls
        val p = ExoPlayer.Builder(this).build()
        player = p
        view.player = p

        val builder = MediaItem.Builder().setUri(url)
        if (isHls) builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        p.setMediaItem(builder.build())
        if (resumeMs > 0L) p.seekTo(resumeMs)

        p.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    ready = true
                    startReporting()
                } else if (state == Player.STATE_ENDED) {
                    stopReporting()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                report("/Progress")
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!triedHls) {
                    triedHls = true
                    // Carry on from where the original file stopped (or from the saved point).
                    if (ready) resumeMs = p.currentPosition
                    stopReporting()
                    Toast.makeText(this@PlayerActivity, "Converting the video for this TV...", Toast.LENGTH_SHORT).show()
                    start(hls, true)
                } else {
                    stopReporting()
                    Toast.makeText(this@PlayerActivity, "This video cannot be played.", Toast.LENGTH_LONG).show()
                }
            }
        })
        p.prepare()
        p.playWhenReady = true
    }

    private fun startReporting() {
        if (reporting) return
        reporting = true
        report("")
        handler.postDelayed(tick, 10_000)
    }

    private fun stopReporting() {
        if (!reporting) return
        report("/Stopped")
        reporting = false
        handler.removeCallbacks(tick)
    }

    /** Sends the position to /Sessions/Playing, /Sessions/Playing/Progress or /Sessions/Playing/Stopped. */
    private fun report(kind: String) {
        val p = player ?: return
        if (!reporting || !ready) return
        val body = JSONObject()
            .put("ItemId", itemId)
            .put("MediaSourceId", itemId)
            .put("PlaySessionId", sessionId)
            .put("PositionTicks", p.currentPosition * 10_000L)
            .put("IsPaused", !p.playWhenReady)
            .put("CanSeek", true)
            .put("PlayMethod", if (isConverted) "Transcode" else "DirectPlay")
            .toString()
        val url = server + "/Sessions/Playing" + kind
        val auth = "MediaBrowser Client=\"ALVeON TV\", Device=\"Android TV\", DeviceId=\"alveon-tv-app\", Version=\"1.0\", Token=\"" + token + "\""
        reports.execute {
            try {
                val c = URL(url).openConnection() as HttpURLConnection
                try {
                    c.requestMethod = "POST"
                    c.connectTimeout = 5000
                    c.readTimeout = 5000
                    c.doOutput = true
                    c.setRequestProperty("X-Emby-Authorization", auth)
                    c.setRequestProperty("Content-Type", "application/json")
                    c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    c.responseCode
                } finally {
                    c.disconnect()
                }
            } catch (e: Exception) {
                // A missed report must never interrupt the film.
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (ready && player?.playbackState != Player.STATE_ENDED) startReporting()
    }

    override fun onPause() {
        super.onPause()
        if (isFinishing) stopReporting()
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
        stopReporting()
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        player?.release()
        player = null
        super.onDestroy()
    }
}
