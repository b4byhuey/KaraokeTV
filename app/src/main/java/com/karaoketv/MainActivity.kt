package com.karaoketv

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebSettings
import android.widget.TextView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

private const val TEST_VIDEO_ID = "M7lc1UVf-VE"

class MainActivity : Activity() {
    private lateinit var playerView: YouTubePlayerView
    private var player: YouTubePlayer? = null
    private var playing = false
    private var second = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)

        val status = findViewById<TextView>(R.id.status)
        val webView = runCatching { WebSettings.getDefaultUserAgent(this) }
            .getOrNull()
            ?.let { Regex("Chrome/([\\d.]+)").find(it)?.groupValues?.get(1) }
            ?: "tidak diketahui"
        fun show(message: String) {
            status.text = "$message  |  WebView $webView"
        }
        show("Memuat player...")

        playerView = findViewById(R.id.player)
        val listener = object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                player = youTubePlayer
                youTubePlayer.loadVideo(TEST_VIDEO_ID, 0f)
                show("Player siap")
            }

            override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                playing = state == PlayerConstants.PlayerState.PLAYING
                show("Status: ${state.name}")
            }

            override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                this@MainActivity.second = second
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                show("ERROR: ${error.name}")
            }
        }
        val options = IFramePlayerOptions.Builder(this).controls(0).build()
        playerView.initialize(listener, true, options)

        findViewById<View>(R.id.play).apply {
            setOnClickListener { if (playing) player?.pause() else player?.play() }
            requestFocus()
        }
        findViewById<View>(R.id.back).setOnClickListener { player?.seekTo(maxOf(0f, second - 10f)) }
        findViewById<View>(R.id.forward).setOnClickListener { player?.seekTo(second + 10f) }
    }

    override fun onStop() {
        player?.pause()
        super.onStop()
    }

    override fun onDestroy() {
        player = null
        playerView.release()
        super.onDestroy()
    }
}
