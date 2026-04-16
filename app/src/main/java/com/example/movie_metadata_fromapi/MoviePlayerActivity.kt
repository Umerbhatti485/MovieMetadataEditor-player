package com.example.movie_metadata_fromapi

import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.MustWatchscenes
import kotlinx.coroutines.launch

class MoviePlayerActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var seekBar: SeekBar
    private lateinit var playPauseBtn: ImageButton
    private lateinit var timeText: TextView



    private val handler = Handler(Looper.getMainLooper())
    private var isMuted = false
    private var isFullscreen = false

    private val mustwatchscenes = mutableListOf<MustWatchscenes>()
    private var currentSceneIndex = 0
    private var mustWatchMode = false



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.movie_player)

        playerView = findViewById(R.id.playerView)
        seekBar = findViewById(R.id.seekBar)
        playPauseBtn = findViewById(R.id.playPause)
        timeText = findViewById(R.id.timeText)

        val muteBtn = findViewById<ImageButton>(R.id.btnMute)
        val filterBtn = findViewById<ImageButton>(R.id.btn_filter)
        val mustwatchcheckbox = findViewById<CheckBox>(R.id.checkMustWatch)
        // dropdowns
        val restrictSpinner = findViewById<Spinner>(R.id.restrictSpinner)
        val abusiveSpinner = findViewById<Spinner>(R.id.abusiveSpinner)
        // Restrict Ratings List
        val restrictOptions = listOf(
            "General Audience (G)",
            "Parental Guidance (PG)",
            "Parents Strongly Cautioned (PG-13)",
            "Restricted (R)",
            "No One 17 & Under Admitted (NC-17)"
        )

// Abusive Sound Levels
        val abusiveOptions = listOf(
            "AH",
            "AX",
            "AXX",
            "AXXX",
            "AXXXX"
        )
        restrictSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, restrictOptions)
        abusiveSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, abusiveOptions)





        // FIXED KEY NAME HERE
        val videoUrl = intent.getStringExtra("videoUrl")

        if (videoUrl.isNullOrEmpty()) {
            Toast.makeText(this, "Video URL missing", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        initializePlayer(videoUrl)

        // PLAY PAUSE
        playPauseBtn.setOnClickListener {
            if (player.isPlaying) player.pause() else player.play()
            updatePlayPauseIcon()
        }

        // SEEK
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val position = (player.duration * progress) / 100
                player.seekTo(position)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // MUTE
        muteBtn.setOnClickListener {
            isMuted = !isMuted
            player.volume = if (isMuted) 0f else 1f
            muteBtn.setImageResource(if (isMuted) R.drawable.mute else R.drawable.volume)
        }

        // FULLSCREEN
        filterBtn.setOnClickListener {
            Toast.makeText(this, "FILTER CLICKED!", Toast.LENGTH_SHORT).show()
            val intent=Intent(this,Advance_Search_Activity::class.java)
            startActivity(intent)
            

        }

        // MUST WATCH
        mustwatchcheckbox.setOnCheckedChangeListener { _, isChecked ->
            mustWatchMode = isChecked
            if (isChecked) fetchMustWatchScenes(1)
            else mustwatchscenes.clear()
        }
    }

    // ================= PLAYER =================

    private fun initializePlayer(url: String) {

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        val mediaItem = MediaItem.fromUri(Uri.parse(url))
        player.setMediaItem(mediaItem)

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlayPauseIcon()
            }
        })

        player.prepare()
        player.play()

        startSeekBarUpdates()
    }

    private fun updatePlayPauseIcon() {
        playPauseBtn.setImageResource(
            if (player.isPlaying) R.drawable.pause else R.drawable.play
        )
    }

    // ================= SEEK BAR =================

    private fun startSeekBarUpdates() {
        handler.post(object : Runnable {
            override fun run() {
                if (::player.isInitialized && player.duration > 0) {

                    val pos = player.currentPosition
                    val dur = player.duration

                    seekBar.progress = ((pos * 100) / dur).toInt()
                    timeText.text = "${formatTime(pos)} / ${formatTime(dur)}"
                }
                handler.postDelayed(this, 500)
            }
        })
    }

    // ================= MUST WATCH =================

    private fun fetchMustWatchScenes(movieId: Int) {
        lifecycleScope.launch {
            try {
                val scenes = RetrofitClient.api.getMustWatchScenes(movieId, 1)
                mustwatchscenes.clear()
                mustwatchscenes.addAll(scenes)

                if (mustwatchscenes.isNotEmpty()) {
                    currentSceneIndex = 0
                    playCurrentScene()
                }

            } catch (e: Exception) {
                Toast.makeText(this@MoviePlayerActivity, "Failed loading scenes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun playCurrentScene() {
        if (!mustWatchMode || currentSceneIndex >= mustwatchscenes.size) return

        val scene = mustwatchscenes[currentSceneIndex]
        val start = timeToMillis(scene.startTime)
        val end = timeToMillis(scene.endTime)

        player.seekTo(start)
        player.volume = if (scene.isMute == 1) 0f else 1f
        player.play()

        handler.postDelayed({
            currentSceneIndex++
            playCurrentScene()
        }, end - start)
    }

    // ================= FULLSCREEN =================

    private fun enterFullscreen() {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        isFullscreen = true
    }

    private fun exitFullscreen() {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        isFullscreen = false
    }

    // ================= UTILS =================

    private fun formatTime(ms: Long): String {
        val total = ms / 1000
        val min = total / 60
        val sec = total % 60
        return String.format("%02d:%02d", min, sec)
    }

    private fun timeToMillis(time: String): Long {
        val p = time.split(":")
        return (p[0].toLong()*3600 + p[1].toLong()*60 + p[2].toLong()) * 1000
    }

    // ================= LIFECYCLE =================

    override fun onStop() {
        super.onStop()
        handler.removeCallbacksAndMessages(null)
        if (::player.isInitialized) player.release()
    }

    override fun onBackPressed() {
        if (isFullscreen) exitFullscreen() else super.onBackPressed()
    }
}









//package com.example.movie_metadata_fromapi
//
//import android.os.Bundle
//import android.widget.CheckBox
//import android.widget.SeekBar
//import android.widget.Spinner
//import android.widget.VideoView
//import androidx.appcompat.app.AppCompatActivity
//import androidx.media3.exoplayer.ExoPlayer
//import com.google.android.material.button.MaterialButton
//
//class MoviePlayerActivity:AppCompatActivity() {
//    private lateinit var playerview:ExoPlayer
//    private lateinit var videoView: VideoView
//    private lateinit var chk_mustwatch:CheckBox
//    private lateinit var material_btn_mute:MaterialButton
//    private lateinit var fullscrn_btn:MaterialButton
//    private lateinit var movieseekbar:SeekBar
//    private lateinit var ristinct_dropdown:Spinner
//    private lateinit var abs_dropdown:Spinner
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        setContentView(R.layout.movie_player)
//        super.onCreate(savedInstanceState)
//
//    }
//
//
//
//}
//package com.example.movie_metadata_fromapi
//
//import android.net.Uri
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.ImageButton
//import android.widget.SeekBar
//import androidx.appcompat.app.AppCompatActivity
//import androidx.media3.common.MediaItem
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//
//class MoviePlayerActivity : AppCompatActivity() {
//
//    private lateinit var player: ExoPlayer
//    private lateinit var playerView: PlayerView
//    private lateinit var seekbar:SeekBar
//
//
//    private val handler= android.os.Handler(android.os.Looper.getMainLooper())
//   private  var ismuted=false
//    private  var isfullscreen=false
//
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.movie_player)
//
//        playerView = findViewById(R.id.playerView)
//
//        val videoUrl = intent.getStringExtra("VIDEO_URL")
//
//        Log.d("PLAYER_URL", "Received URL: $videoUrl")
//
//        if (!videoUrl.isNullOrEmpty()) {
//            initializePlayer(videoUrl)
//        } else {
//            Log.e("PLAYER_ERROR", "Video URL is NULL")
//        }
//
//        // for seekbar
//        seekbar=findViewById(R.id.previewSeekBar)
//        seekbar.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
//            fun OnProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
//                if (fromUser && player.isPlaying){
//                    val position=(player.duration*progress)/100
//                    player.seekTo(position)
//
//                }
//            }
//
//            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
//                TODO("Not yet implemented")
//            }
//
//            override fun onStartTrackingTouch(seekBar: SeekBar?) {
//                TODO("Not yet implemented")
//            }
//            override fun onStopTrackingTouch(seekBar: SeekBar?) {
//                TODO("Not yet implemented")
//            }
//        })
//
//        // for mute volume
//        val mutebtn=findViewById<ImageButton>(R.id.btn_mute)
//        mutebtn.setOnClickListener{
//            ismuted=!ismuted
//            player.volume=if(ismuted) 0f else 1f
//        }
//        val fscreen=findViewById<ImageButton>(R.id.btn_fullscreen)
//        fscreen.setOnClickListener{
//            if(!isfullscreen){
//
//                enterFullscreen()
//            }
//            else{exitFullscreen()}
//        }
//
//    }
//
//
//    private fun initializePlayer(url: String) {
//        player = ExoPlayer.Builder(this).build()
//        playerView.player = player
//
//        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//        player.setMediaItem(mediaItem)
//        player.prepare()
//        player.play()
//        seekbarUpdate()
//    }
//
//    // for atuo seek bar move
//    private fun seekbarUpdate(){
//        handler.post(object:Runnable{
//            override  fun run(){
//                if(player.isPlaying&& player.duration>0){
//                    val progress=(player.currentPosition*100/player.duration).toInt()
//                    seekbar.progress=progress}
//                    handler.postDelayed(this,1000)
//
//
//            }
//        })
//    }
//
//    override fun onStop() {
//        super.onStop()
//        player.release()
//    }
//    override fun onBackPressed() {
//        if (isfullscreen) {
//            exitFullscreen()
//        } else {
//            super.onBackPressed()
//        }
//    }
//
//    private fun enterFullscreen() {
//        window.decorView.systemUiVisibility =
//            View.SYSTEM_UI_FLAG_FULLSCREEN or
//                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
//                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//        supportActionBar?.hide()
//        isfullscreen = true
//    }
//
//    private fun exitFullscreen() {
//        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
//        supportActionBar?.show()
//        isfullscreen = false
//    }
//
//
//}

//package com.example.movie_metadata_fromapi
//
//import android.content.pm.ActivityInfo
//import android.net.Uri
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.util.Log
//import android.view.View
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import androidx.media3.common.MediaItem
//import androidx.media3.common.Player
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//import com.example.movie_metadata_fromapi.api.RetrofitClient
//import com.example.movie_metadata_fromapi.data.MustWatchscenes
//import kotlinx.coroutines.launch
//
//class MoviePlayerActivity : AppCompatActivity() {
//
//    private var player: ExoPlayer? = null
//    private lateinit var playerView: PlayerView
//    private lateinit var seekBar: SeekBar
//    private lateinit var playPauseBtn: ImageButton
//    private lateinit var timeText: TextView
//
//    private val handler = Handler(Looper.getMainLooper())
//    private var isMuted = false
//    private var isFullscreen = false
//
//    private val mustwatchscenes = mutableListOf<MustWatchscenes>()
//    private var currentSceneIndex = 0
//    private var mustWatchMode = false
//
//    private var videoUrl: String? = null
//    private var movieId: Int = 0
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.movie_player)
//
//        playerView = findViewById(R.id.playerView)
//        seekBar = findViewById(R.id.seekBar)
//        playPauseBtn = findViewById(R.id.playPause)
//        timeText = findViewById(R.id.timeText)
//
//        val muteBtn = findViewById<ImageButton>(R.id.btnMute)
//        val fullscreenBtn = findViewById<ImageButton>(R.id.btn_fullscreen)
//        val mustwatchcheckbox = findViewById<CheckBox>(R.id.checkMustWatch)
//
//        videoUrl = intent.getStringExtra("videoUrl")
//        movieId = intent.getIntExtra("movieId", 0)
//
//        if (videoUrl.isNullOrEmpty()) {
//            Toast.makeText(this, "Video URL missing", Toast.LENGTH_LONG).show()
//            finish()
//            return
//        }
//
//        Log.d("VIDEO_URL", "Playing URL: $videoUrl")
//
//        // ================= BUTTONS =================
//        playPauseBtn.setOnClickListener {
//            player?.let {
//                if (it.isPlaying) it.pause() else it.play()
//                updatePlayPauseIcon()
//            }
//        }
//
//        muteBtn.setOnClickListener {
//            isMuted = !isMuted
//            player?.volume = if (isMuted) 0f else 1f
//            muteBtn.setImageResource(if (isMuted) R.drawable.mute else R.drawable.volume)
//        }
//
//        fullscreenBtn.setOnClickListener {
//            if (!isFullscreen) enterFullscreen() else exitFullscreen()
//        }
//
//        mustwatchcheckbox.setOnCheckedChangeListener { _, isChecked ->
//            mustWatchMode = isChecked
//            if (isChecked) fetchMustWatchScenes(movieId)
//            else mustwatchscenes.clear()
//        }
//
//        setupSeekBar()
//    }
//
//    // ================= PLAYER =================
//    private fun initializePlayer() {
//        player = ExoPlayer.Builder(this).build()
//        playerView.player = player
//
//        val mediaItem = MediaItem.fromUri(videoUrl!!)
//        player?.setMediaItem(mediaItem)
//
//        player?.playWhenReady = true
//        player?.prepare()
//
//        player?.addListener(object : Player.Listener {
//            override fun onPlaybackStateChanged(state: Int) {
//                when (state) {
//                    Player.STATE_BUFFERING -> { /* optional: show loading */ }
//                    Player.STATE_READY -> updatePlayPauseIcon()
//                    Player.STATE_ENDED -> updatePlayPauseIcon()
//                }
//
//                if (mustWatchMode && state == Player.STATE_READY) checkSceneEnd()
//            }
//
//            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
//                Toast.makeText(this@MoviePlayerActivity, "Error: ${error.message}", Toast.LENGTH_LONG).show()
//            }
//
//            override fun onIsPlayingChanged(isPlaying: Boolean) {
//                updatePlayPauseIcon()
//            }
//        })
//
//        startSeekBarUpdates()
//    }
//
//    private fun updatePlayPauseIcon() {
//        player?.let {
//            playPauseBtn.setImageResource(if (it.isPlaying) R.drawable.pause else R.drawable.play)
//        }
//    }
//
//    // ================= SEEKBAR =================
//    private fun setupSeekBar() {
//        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
//            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
//                if (!fromUser) return
//                player?.let {
//                    val pos = (it.duration * progress) / 100
//                    it.seekTo(pos)
//                }
//            }
//
//            override fun onStartTrackingTouch(sb: SeekBar?) {}
//            override fun onStopTrackingTouch(sb: SeekBar?) {}
//        })
//    }
//
//    private fun startSeekBarUpdates() {
//        handler.post(object : Runnable {
//            override fun run() {
//                player?.let {
//                    if (it.duration > 0) {
//                        val pos = it.currentPosition
//                        val dur = it.duration
//                        seekBar.progress = ((pos * 100) / dur).toInt()
//                        timeText.text = "${formatTime(pos)} / ${formatTime(dur)}"
//                    }
//                }
//                handler.postDelayed(this, 500)
//            }
//        })
//    }
//
//    // ================= MUST WATCH =================
//    private fun fetchMustWatchScenes(movieId: Int) {
//        lifecycleScope.launch {
//            try {
//                val scenes = RetrofitClient.api.getMustWatchScenes(movieId, 1)
//                mustwatchscenes.clear()
//                mustwatchscenes.addAll(scenes)
//
//                if (mustwatchscenes.isNotEmpty()) {
//                    currentSceneIndex = 0
//                    playCurrentScene()
//                }
//            } catch (e: Exception) {
//                Toast.makeText(this@MoviePlayerActivity, "Failed loading scenes", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    private fun playCurrentScene() {
//        if (!mustWatchMode || currentSceneIndex >= mustwatchscenes.size) return
//
//        val scene = mustwatchscenes[currentSceneIndex]
//        val start = timeToMillis(scene.startTime)
//
//        player?.seekTo(start)
//        player?.volume = if (scene.isMute == 1) 0f else 1f
//        player?.play()
//    }
//
//    private fun checkSceneEnd() {
//        if (!mustWatchMode || currentSceneIndex >= mustwatchscenes.size) return
//
//        val scene = mustwatchscenes[currentSceneIndex]
//        val end = timeToMillis(scene.endTime)
//
//        if ((player?.currentPosition ?: 0) >= end) {
//            currentSceneIndex++
//            playCurrentScene()
//        }
//    }
//
//    // ================= FULLSCREEN =================
//    private fun enterFullscreen() {
//        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
//        window.decorView.systemUiVisibility =
//            View.SYSTEM_UI_FLAG_FULLSCREEN or
//                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
//                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//        isFullscreen = true
//    }
//
//    private fun exitFullscreen() {
//        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
//        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
//        isFullscreen = false
//    }
//
//    // ================= UTILS =================
//    private fun formatTime(ms: Long): String {
//        val total = ms / 1000
//        val min = total / 60
//        val sec = total % 60
//        return String.format("%02d:%02d", min, sec)
//    }
//
//    private fun timeToMillis(time: String): Long {
//        val p = time.split(":")
//        return (p[0].toLong() * 3600 + p[1].toLong() * 60 + p[2].toLong()) * 1000
//    }
//
//    // ================= LIFECYCLE =================
//    override fun onStart() {
//        super.onStart()
//        if (player == null) initializePlayer()
//    }
//
//    override fun onStop() {
//        super.onStop()
//        handler.removeCallbacksAndMessages(null)
//        player?.release()
//        player = null
//    }
//
//    override fun onBackPressed() {
//        if (isFullscreen) exitFullscreen() else super.onBackPressed()
//    }
//}
