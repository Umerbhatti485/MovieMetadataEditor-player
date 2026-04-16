//////package com.example.movie_metadata_fromapi
//////
//////import android.annotation.SuppressLint
//////import android.net.Uri
//////import android.os.Bundle
//////import android.widget.ArrayAdapter
//////import android.widget.CheckBox
//////import android.widget.ImageView
//////import android.widget.Spinner
//////import android.widget.Toast
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.slider.RangeSlider
//////import com.google.android.material.textfield.TextInputEditText
//////import androidx.media3.common.MediaItem
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.ui.PlayerView
//////import kotlinx.coroutines.Dispatchers
//////import kotlinx.coroutines.launch
//////import kotlinx.coroutines.withContext
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var player: ExoPlayer
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////    private lateinit var clipRangeSlider: RangeSlider
//////    private lateinit var btnSubmit: MaterialButton
//////
//////    private var movieId: Int = 0
//////    private var videoPath: String = ""
//////
//////    @SuppressLint("MissingInflatedId")
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // Get passed movie info
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoPath = intent.getStringExtra("videoPath") ?: ""
//////
//////        bindViews()
//////        setupSpinners()
//////        setupDate()
//////        setupVideo(videoPath)
//////        setupRangeSlider()
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    private fun bindViews() {
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////        btnSubmit = findViewById(R.id.btnSubmit)
//////    }
//////
//////    // ---------------- SPINNERS ----------------
//////    private fun setupSpinners() {
//////        val restrictOptions = listOf(
//////            "General Audience (G)",
//////            "Parental Guidance (PG)",
//////            "Parents Strongly Cautioned (PG-13)",
//////            "Restricted (R)",
//////            "No One 17 & Under Admitted (NC-17)"
//////        )
//////        restrictSpinner.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, restrictOptions)
//////
//////        val abusiveOptions = listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        abusiveSpinner.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, abusiveOptions)
//////    }
//////
//////    // ---------------- DATE DEFAULT ----------------
//////    private fun setupDate() {
//////        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//////        dateInput.setText(sdf.format(Date()))
//////    }
//////
//////    // ---------------- VIDEO PLAYER ----------------
//////    private fun setupVideo(path: String) {
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        if (path.isNotEmpty()) {
//////            try {
//////                val uri: Uri = if (path.startsWith("http") || path.startsWith("https")) {
//////                    // Online URL
//////                    Uri.parse(path)
//////                } else {
//////                    // Assume asset video
//////                    Uri.parse("file:///android_asset/$path")
//////                }
//////
//////                val mediaItem = MediaItem.fromUri(uri)
//////                player.setMediaItem(mediaItem)
//////                player.prepare()
//////
//////                playIcon.setOnClickListener {
//////                    if (player.isPlaying) player.pause() else player.play()
//////                }
//////            } catch (e: Exception) {
//////                Toast.makeText(this, "Failed to load video: ${e.message}", Toast.LENGTH_LONG).show()
//////                playIcon.isEnabled = false
//////            }
//////        } else {
//////            playIcon.isEnabled = false
//////        }
//////    }
//////
//////    // ---------------- RANGE SLIDER ----------------
//////    private fun setupRangeSlider() {
//////        clipRangeSlider.valueFrom = 0f
//////        clipRangeSlider.valueTo = 100f
//////        clipRangeSlider.values = listOf(0f, 100f)
//////
//////        clipRangeSlider.addOnChangeListener { slider, _, _ ->
//////            val values = slider.values
//////            startTimeInput.setText(floatToTime(values[0]))
//////            endTimeInput.setText(floatToTime(values[1]))
//////        }
//////    }
//////
//////    private fun floatToTime(seconds: Float): String {
//////        val h = (seconds / 3600).toInt()
//////        val m = ((seconds % 3600) / 60).toInt()
//////        val s = (seconds % 60).toInt()
//////        return "%02d:%02d:%02d".format(h, m, s)
//////    }
//////
//////    private fun timeToFloat(time: String?): Float {
//////        if (time.isNullOrEmpty()) return 0f
//////        val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
//////        return parts.getOrElse(0) { 0 } * 3600f +
//////                parts.getOrElse(1) { 0 } * 60f +
//////                parts.getOrElse(2) { 0 }.toFloat()
//////    }
//////
//////    // ---------------- SUBMIT METADATA ----------------
//////    private fun submitMetadata() {
//////        val startTime = startTimeInput.text.toString()
//////        val endTime = endTimeInput.text.toString()
//////        val dateCreated = dateInput.text.toString()
//////        val mpaRating = restrictSpinner.selectedItemPosition
//////        val abusiveRating = abusiveSpinner.selectedItemPosition
//////        val mustWatch = if (mustWatchCheck.isChecked) 1 else 0
//////        val eventName = eventInput.text.toString().takeIf { it.isNotBlank() }
//////        val locationName = locationInput.text.toString().takeIf { it.isNotBlank() }
//////        val peopleList = peopleInput.text.toString()
//////            .split(",")
//////            .map { it.trim() }
//////            .filter { it.isNotEmpty() }
//////
//////        if (startTime.isEmpty() || endTime.isEmpty() || dateCreated.isEmpty()) {
//////            Toast.makeText(this, "Start, End, and Date are required", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = dateCreated,
//////            mpaRating = mpaRating,
//////            abusiveRating = abusiveRating,
//////            mustWatch = mustWatch,
//////            eventName = eventName,
//////            locationName = locationName,
//////            people = if (peopleList.isEmpty()) null else peopleList
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                withContext(Dispatchers.IO) {
//////                    RetrofitClient.api.postMovieMetadata(
//////                        body = request,
//////                        role = "Editor",
//////                        userId = "2"
//////                    )
//////                }
//////                Toast.makeText(this@AddMetadataActivity, "Metadata added successfully", Toast.LENGTH_SHORT).show()
//////                finish()
//////            } catch (e: Exception) {
//////                Toast.makeText(this@AddMetadataActivity, "Failed to add metadata: ${e.message}", Toast.LENGTH_LONG).show()
//////            }
//////        }
//////    }
//////
//////    override fun onDestroy() {
//////        super.onDestroy()
//////        if (::player.isInitialized) player.release()
//////    }
//////}
////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private var player: ExoPlayer? = null
//////
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////    private lateinit var btnSubmit: MaterialButton
//////    private lateinit var clipRangeSlider: RangeSlider
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata) // your XML with PlayerView
//////
//////        // Bind views
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////        btnSubmit = findViewById(R.id.btnSubmit)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////
//////        // Setup spinners
//////        setupSpinners()
//////
//////        // Setup player only when play icon is clicked
//////        playIcon.setOnClickListener {
//////            val videoUrl = intent.getStringExtra("videoUrl") ?: return@setOnClickListener
//////            initializePlayer(videoUrl)
//////            playIcon.visibility = ImageView.GONE
//////        }
//////
//////        btnSubmit.setOnClickListener {
//////            Toast.makeText(this, "Metadata saved successfully!", Toast.LENGTH_SHORT).show()
//////        }
//////    }
//////
//////    private fun setupSpinners() {
//////        val restrictOptions = listOf(
//////            "General Audience (G)",
//////            "Parental Guidance (PG)",
//////            "Parents Strongly Cautioned (PG-13)",
//////            "Restricted (R)",
//////            "No One 17 & Under Admitted (NC-17)"
//////        )
//////        restrictSpinner.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, restrictOptions)
//////
//////        val abusiveOptions = listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        abusiveSpinner.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, abusiveOptions)
//////    }
//////
//////    private fun initializePlayer(videoUrl: String) {
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
//////        player?.setMediaItem(mediaItem)
//////        player?.prepare()
//////        player?.play()
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////    }
//////}
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private var player: ExoPlayer? = null
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId:Int = 0
//////
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////         restrictSpinner = findViewById<Spinner>(R.id.restrictSpinner)
//////         abusiveSpinner = findViewById<Spinner>(R.id.abusiveSpinner)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////
//////        // BACK BUTTON
//////        backBtn.setOnClickListener { finish() }
//////
//////        // NAVIGATE MOVIE INFO
//////        infoBtn.setOnClickListener {
//////            startActivity(Intent(this, MovieInfoActivity::class.java))
//////        }
//////
//////        setupSpinners(restrictSpinner, abusiveSpinner)
//////
//////        // SAFE VIDEO LOAD
//////        playIcon.setOnClickListener {
//////            val videoUrl = intent.getStringExtra("videoUrl")
//////
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this,"Video missing",Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            initializePlayer(videoUrl)
//////            playIcon.visibility = View.VISIBLE
//////        }
//////
//////        btnSubmit.setOnClickListener {
//////            btnSubmit.setOnClickListener { submitMetadata() }
//////            Log.d("AddMetadataActivity", "")
//////            Toast.makeText(this,"Metadata Saved",Toast.LENGTH_SHORT).show()
//////        }
//////
//////        val restrictvalue=Rating.values()[restrictSpinner.selectedItemPosition].value
//////       // Toast.makeText(this,restrictvalue.toString(),Toast.LENGTH_SHORT).show()
//////
//////        val abusivevalue=Rating.values()[abusiveSpinner.selectedItemPosition].value
//////       // Toast.makeText(this,abusivevalue.toString(),Toast.LENGTH_SHORT).show()
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        movieId = intent.getIntExtra("movieId",0)
//////
//////    }
//////
//////    private fun setupSpinners(restrict: Spinner, abusive: Spinner) {
//////
//////        val restrictOptions = listOf("G","PG","PG-13","R","NC-17")
//////        restrict.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, restrictOptions)
//////
//////        val abusiveOptions = listOf("AH","AX","AXX","AXXX","AXXXX")
//////        abusive.adapter =
//////            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, abusiveOptions)
//////    }
//////
//////
//////    private fun initializePlayer(url: String) {
//////        player?.release()
//////
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////        player!!.prepare()
//////        player!!.play()
//////    }
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString()
//////        val endTime = endTimeInput.text.toString()
//////        val date = dateInput.text.toString()
//////
//////        if(startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()){
//////            Toast.makeText(this,"Fill required fields",Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if(mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null }
//////        )
//////
//////        lifecycleScope.launch {
//////
//////            try{
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    body = request,
//////                    role = Editor_login_session.getRole(this@AddMetadataActivity),       // dynamic later
//////                    userId = Editor_login_session.getUserId(this@AddMetadataActivity).toString()         // dynamic later
//////                )
//////
//////                if(response.success){
//////                    Toast.makeText(this@AddMetadataActivity,"Metadata Added",Toast.LENGTH_SHORT).show()
//////                    Log.d("AddMetadata","Metadata Added\n${request.movieId} \n event ${request.eventName} Rating ${request.mpaRating}, ${request.abusiveRating}, ${request.mustWatch},${request.startTime},${request.endTime},${request.locationName},${request.people}")
//////                    finish()
//////                }else{
//////                    Toast.makeText(this@AddMetadataActivity,"Error: ${response.movieId}",Toast.LENGTH_LONG).show()
//////                }
//////
//////            }catch(e:Exception){
//////                Toast.makeText(this@AddMetadataActivity,e.message,Toast.LENGTH_LONG).show()
//////            }
//////        }
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////    }
//////}
////
////
////
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private var player: ExoPlayer? = null
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // Views
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        // Intent data
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        // Spinner setup
//////        setupSpinners()
//////
//////        // Back
//////        backBtn.setOnClickListener { finish() }
//////
//////        // Movie Info
//////        infoBtn.setOnClickListener {
//////            startActivity(Intent(this, MovieInfoActivity::class.java))
//////        }
//////
//////        // Play video
//////        playIcon.setOnClickListener {
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////            initializePlayer(videoUrl!!)
//////            playIcon.visibility = View.GONE
//////        }
//////
//////        // Submit button
//////        btnSubmit.setOnClickListener {
//////            submitMetadata()
//////        }
//////    }
//////
//////    // ---------------- SPINNERS ----------------
//////
//////    private fun setupSpinners() {
//////
//////        val restrictOptions = listOf("G", "PG", "PG-13", "R", "NC-17")
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this,
//////            android.R.layout.simple_spinner_dropdown_item,
//////            restrictOptions
//////        )
//////
//////        val abusiveOptions = listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this,
//////            android.R.layout.simple_spinner_dropdown_item,
//////            abusiveOptions
//////        )
//////    }
//////
//////    // ---------------- PLAYER ----------------
//////
//////    private fun initializePlayer(url: String) {
//////        player?.release()
//////
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////        player!!.prepare()
//////        player!!.play()
//////    }
//////
//////    // ---------------- SUBMIT ----------------
//////
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////
//////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////
//////            // Backend expects int → spinner index is perfect
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this@AddMetadataActivity)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////
//////                if (response.isSuccessful) {
//////
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Metadata Added Successfully",
//////                        Toast.LENGTH_SHORT
//////                    ).show()
//////
//////                    Log.d("METADATA_SENT", request.toString())
//////                    finish()
//////
//////                } else {
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Server Error: ${response.code()}",
//////                        Toast.LENGTH_LONG
//////                    ).show()
//////
//////                }
//////
//////            } catch (e: Exception) {
//////                Toast.makeText(
//////                    this@AddMetadataActivity,
//////                    "Error: ${e.localizedMessage}",
//////                    Toast.LENGTH_LONG
//////                ).show()
//////            }
//////        }
//////    }
//////
//////    // ---------------- LIFECYCLE ----------------
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////    }
//////}
////
//////// working manual
//////
//////package com.example.movie_metadata_fromapi
//////
//////import android.content.Intent
//////import android.net.Uri
//////import android.os.Bundle
//////import android.util.Log
//////import android.view.View
//////import android.widget.*
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import androidx.media3.common.MediaItem
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.ui.PlayerView
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.textfield.TextInputEditText
//////import kotlinx.coroutines.launch
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private var player: ExoPlayer? = null
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // Views
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        // Intent data
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        setupSpinners()
//////
//////        backBtn.setOnClickListener { finish() }
//////        infoBtn.setOnClickListener { startActivity(Intent(this, MovieInfoActivity::class.java)) }
//////
//////        playIcon.setOnClickListener {
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////            initializePlayer(videoUrl!!)
//////            playIcon.visibility = View.GONE
//////        }
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    private fun setupSpinners() {
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("G", "PG", "PG-13", "R", "NC-17")
//////        )
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        )
//////    }
//////
//////    private fun initializePlayer(url: String) {
//////        player?.release()
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////        player!!.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
//////        player!!.prepare()
//////        player!!.play()
//////    }
//////
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////
//////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////
//////                if (response.isSuccessful) {
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Metadata Added Successfully",
//////                        Toast.LENGTH_SHORT
//////                    ).show()
//////                    Log.d("METADATA_SENT", request.toString())
//////                    finish()
//////                } else {
//////                    // Print server error body for debugging
//////                    val errorBody = response.errorBody()?.string()
//////                    Log.e("SERVER_ERROR", "Code: ${response.code()}, Body: $errorBody")
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Server Error: ${response.code()}",
//////                        Toast.LENGTH_LONG
//////                    ).show()
//////                }
//////
//////            } catch (e: Exception) {
//////                Log.e("NETWORK_ERROR", "Exception: ", e)
//////                Toast.makeText(
//////                    this@AddMetadataActivity,
//////                    "Network Error: ${e.localizedMessage}",
//////                    Toast.LENGTH_LONG
//////                ).show()
//////            }
//////        }
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////    }
//////}
//////
//////package com.example.movie_metadata_fromapi
//////
//////import android.content.Intent
//////import android.graphics.drawable.BitmapDrawable
//////import android.media.MediaMetadataRetriever
//////import android.net.Uri
//////import android.os.Bundle
//////import android.os.Handler
//////import android.os.Looper
//////import android.util.Log
//////import android.widget.*
//////import androidx.annotation.OptIn
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.slider.RangeSlider
//////import com.google.android.material.textfield.TextInputEditText
//////import androidx.media3.common.MediaItem
//////import androidx.media3.common.PlaybackException
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.common.Player
//////import androidx.media3.common.util.UnstableApi
//////import androidx.media3.ui.PlayerView
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import kotlinx.coroutines.launch
//////import java.io.File
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private var player: ExoPlayer? = null
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private lateinit var clipRangeSlider: RangeSlider
//////    private lateinit var seekBar: SeekBar
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////    private var isUserSliding = false
//////    private val handler = Handler(Looper.getMainLooper())
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // Views
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////        seekBar = findViewById(R.id.add_seekBar)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        dateInput.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
//////        setupSpinners()
//////
//////        backBtn.setOnClickListener { finish() }
//////        infoBtn.setOnClickListener { startActivity(Intent(this, MovieInfoActivity::class.java)) }
//////
//////        playIcon.setOnClickListener {
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////            initializePlayer(videoUrl!!)
//////            playIcon.visibility = ImageView.GONE
//////        }
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    private fun setupSpinners() {
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("G", "PG", "PG-13", "R", "NC-17")
//////        )
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        )
//////    }
//////
//////    private fun initializePlayer(url: String) {
//////        player?.release()
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////        player!!.prepare()
//////
//////        // Listen for player ready
//////        player!!.addListener(object : Player.Listener {
//////            override fun onPlaybackStateChanged(state: Int) {
//////                if (state == Player.STATE_READY) {
//////                    setupSeekBarAndSlider()
//////                    player!!.play()
//////                }
//////            }
//////
//////            override fun onPlayerError(error: PlaybackException) {
//////                Toast.makeText(this@AddMetadataActivity, "Error playing video", Toast.LENGTH_SHORT).show()
//////                Log.e("PLAYER_ERROR", "ExoPlayer error", error)
//////            }
//////        })
//////    }
//////
//////    private fun setupSeekBarAndSlider() {
//////        val p = player ?: return
//////
//////        if (p.duration <= 0) return // wait until duration is valid
//////
//////        seekBar.max = p.duration.toInt()
//////        clipRangeSlider.values = listOf(0f, 100f)
//////
//////        // Update SeekBar periodically
//////        handler.post(object : Runnable {
//////            override fun run() {
//////                if (!isUserSliding) {
//////                    seekBar.progress = p.currentPosition.toInt()
//////                    updateRangeSliderFromPlayer(p.currentPosition)
//////                }
//////                handler.postDelayed(this, 200)
//////            }
//////        })
//////
//////        // SeekBar listener
//////        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
//////            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
//////                if (fromUser) p.seekTo(progress.toLong())
//////            }
//////            override fun onStartTrackingTouch(sb: SeekBar?) { isUserSliding = true }
//////            override fun onStopTrackingTouch(sb: SeekBar?) { isUserSliding = false }
//////        })
//////
//////        // RangeSlider listener
//////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
//////            if (!fromUser) return@addOnChangeListener
//////            val duration = p.duration.toFloat()
//////            val startMillis = (slider.values[0] / 100f * duration).toLong()
//////            val endMillis = (slider.values[1] / 100f * duration).toLong()
//////
//////            startTimeInput.setText(formatTimeHMS(startMillis))
//////            endTimeInput.setText(formatTimeHMS(endMillis))
//////            p.seekTo(startMillis)
//////            updateThumbnailSafe(startMillis)
//////        }
//////    }
//////
//////    private fun updateRangeSliderFromPlayer(positionMs: Long) {
//////        val p = player ?: return
//////        val duration = p.duration.toFloat()
//////        val startPercent = (positionMs.toFloat() / duration) * 100f
//////        val endPercent = clipRangeSlider.values[1]
//////        clipRangeSlider.values = listOf(startPercent, endPercent)
//////        startTimeInput.setText(formatTimeHMS(positionMs))
//////    }
//////
//////    private fun formatTimeHMS(millis: Long): String {
//////        val totalSecs = millis / 1000
//////        val hours = totalSecs / 3600
//////        val mins = (totalSecs % 3600) / 60
//////        val secs = totalSecs % 60
//////        return String.format("%02d:%02d:%02d", hours, mins, secs)
//////    }
//////
//////    @OptIn(UnstableApi::class)
//////    private fun updateThumbnailSafe(positionMs: Long) {
//////        try {
//////            videoUrl?.let { url ->
//////                val retriever = MediaMetadataRetriever()
//////                val uri = if (url.startsWith("http")) Uri.parse(url) else Uri.fromFile(File(url))
//////                retriever.setDataSource(this, uri)
//////                val bmp = retriever.getFrameAtTime(positionMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST)
//////                bmp?.let { playerView.defaultArtwork = BitmapDrawable(resources, it) }
//////                retriever.release()
//////            }
//////        } catch (e: Exception) {
//////            Log.e("THUMBNAIL_ERROR", "Failed to get frame", e)
//////        }
//////    }
//////
//////    private fun submitMetadata() {
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////                if (response.isSuccessful) {
//////                    Toast.makeText(this@AddMetadataActivity, "Metadata Added Successfully", Toast.LENGTH_SHORT).show()
//////                    finish()
//////                } else {
//////                    val errorBody = response.errorBody()?.string()
//////                    Log.e("SERVER_ERROR", "Code: ${response.code()}, Body: $errorBody")
//////                    Toast.makeText(this@AddMetadataActivity, "Server Error: ${response.code()}", Toast.LENGTH_LONG).show()
//////                }
//////            } catch (e: Exception) {
//////                Log.e("NETWORK_ERROR", "Exception: ", e)
//////                Toast.makeText(this@AddMetadataActivity, "Network Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
//////            }
//////        }
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////        handler.removeCallbacksAndMessages(null)
//////    }
//////}
////
////////new
//////package com.example.movie_metadata_fromapi
//////
//////import android.content.Intent
//////import android.net.Uri
//////import android.os.Bundle
//////import android.os.Handler
//////import android.os.Looper
//////import android.view.View
//////import android.widget.*
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import androidx.media3.common.MediaItem
//////import androidx.media3.common.Player
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.ui.PlayerView
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.slider.RangeSlider
//////import com.google.android.material.textfield.TextInputEditText
//////import kotlinx.coroutines.launch
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private lateinit var seekBar: SeekBar
//////    private lateinit var clipRangeSlider: RangeSlider
//////    private var player: ExoPlayer? = null
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////
//////    private val handler = Handler(Looper.getMainLooper())
//////    private var isUserSeeking = false
//////    private var videoDuration: Long = 0
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // -------- Views --------
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        seekBar = findViewById(R.id.add_seekBar)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        // -------- Auto Fill Date --------
//////        val currentDate = SimpleDateFormat("dd-mm-yyyy", Locale.getDefault()).format(Date())
//////        dateInput.setText(currentDate)
//////
//////        setupSpinners()
//////
//////        backBtn.setOnClickListener { finish() }
//////        infoBtn.setOnClickListener {
//////            startActivity(Intent(this, MovieInfoActivity::class.java))
//////        }
//////
//////        playIcon.setOnClickListener {
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////            initializePlayer(videoUrl!!)
//////            playIcon.visibility = View.GONE
//////        }
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    // ---------------- SPINNERS ----------------
//////
//////    private fun setupSpinners() {
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this,
//////            android.R.layout.simple_spinner_dropdown_item,
//////            listOf("G", "PG", "PG-13", "R", "NC-17")
//////        )
//////
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this,
//////            android.R.layout.simple_spinner_dropdown_item,
//////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        )
//////    }
//////
//////    // ---------------- PLAYER ----------------
//////
//////    private fun initializePlayer(url: String) {
//////
//////        player?.release()
//////
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////
//////        player!!.prepare()
//////        player!!.playWhenReady = true
//////
//////        player!!.addListener(object : Player.Listener {
//////
//////            override fun onPlaybackStateChanged(state: Int) {
//////                if (state == Player.STATE_READY) {
//////
//////                    videoDuration = player!!.duration
//////
//////                    if (videoDuration > 0) {
//////                        setupSeekBar()
//////                        setupRangeSlider()
//////                    }
//////                }
//////            }
//////        })
//////    }
//////
//////    // ---------------- SEEK BAR ----------------
//////
//////    private fun setupSeekBar() {
//////
//////        val p = player ?: return
//////
//////        seekBar.max = videoDuration.toInt()
//////
//////        handler.post(object : Runnable {
//////            override fun run() {
//////                if (!isUserSeeking && p.isPlaying) {
//////                    seekBar.progress = p.currentPosition.toInt()
//////                }
//////                handler.postDelayed(this, 300)
//////            }
//////        })
//////
//////        seekBar.setOnSeekBarChangeListener(object :
//////            SeekBar.OnSeekBarChangeListener {
//////
//////            override fun onProgressChanged(
//////                sb: SeekBar?,
//////                progress: Int,
//////                fromUser: Boolean
//////            ) {
//////                if (fromUser) {
//////                    p.seekTo(progress.toLong())
//////                }
//////            }
//////
//////            override fun onStartTrackingTouch(sb: SeekBar?) {
//////                isUserSeeking = true
//////            }
//////
//////            override fun onStopTrackingTouch(sb: SeekBar?) {
//////                isUserSeeking = false
//////            }
//////        })
//////    }
//////
//////    // ---------------- RANGE SLIDER ----------------
//////
//////    private fun setupRangeSlider() {
//////
//////        val p = player ?: return
//////
//////        clipRangeSlider.valueFrom = 0f
//////        clipRangeSlider.valueTo = videoDuration.toFloat()
//////        clipRangeSlider.values =
//////            listOf(0f, videoDuration.toFloat())
//////
//////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
//////
//////            if (!fromUser) return@addOnChangeListener
//////
//////            val startMillis = slider.values[0].toLong()
//////            val endMillis = slider.values[1].toLong()
//////
//////            startTimeInput.setText(formatTime(startMillis))
//////            endTimeInput.setText(formatTime(endMillis))
//////
//////            p.seekTo(startMillis)
//////        }
//////    }
//////
//////    // ---------------- FORMAT TIME ----------------
//////
//////    private fun formatTime(millis: Long): String {
//////        val totalSeconds = millis / 1000
//////        val hours = totalSeconds / 3600
//////        val minutes = (totalSeconds % 3600) / 60
//////        val seconds = totalSeconds % 60
//////        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
//////    }
//////
//////    // ---------------- SUBMIT METADATA ----------------
//////
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////
//////        if (movieId <= 0 ||
//////            startTime.isEmpty() ||
//////            endTime.isEmpty() ||
//////            date.isEmpty()
//////        ) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////
//////                if (response.isSuccessful) {
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Metadata Added Successfully",
//////                        Toast.LENGTH_SHORT
//////                    ).show()
//////                    finish()
//////                } else {
//////                    Toast.makeText(
//////                        this@AddMetadataActivity,
//////                        "Server Error: ${response.code()}",
//////                        Toast.LENGTH_LONG
//////                    ).show()
//////                }
//////
//////            } catch (e: Exception) {
//////                Toast.makeText(
//////                    this@AddMetadataActivity,
//////                    "Network Error: ${e.localizedMessage}",
//////                    Toast.LENGTH_LONG
//////                ).show()
//////            }
//////        }
//////    }
//////
//////    // ---------------- LIFECYCLE ----------------
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////        handler.removeCallbacksAndMessages(null)
//////    }
//////}
//////package com.example.movie_metadata_fromapi
//////
//////import android.content.Intent
//////import android.net.Uri
//////import android.os.Bundle
//////import android.os.Handler
//////import android.os.Looper
//////import android.view.View
//////import android.widget.*
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import androidx.media3.common.MediaItem
//////import androidx.media3.common.Player
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.ui.PlayerView
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.slider.RangeSlider
//////import com.google.android.material.textfield.TextInputEditText
//////import kotlinx.coroutines.launch
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////    private lateinit var seekBar: SeekBar
//////    private lateinit var clipRangeSlider: RangeSlider
//////
//////    private var player: ExoPlayer? = null
//////    private val handler = Handler(Looper.getMainLooper())
//////    private var isUserSeeking = false
//////    private var videoDuration: Long = 0L
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        // Views
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////        seekBar = findViewById(R.id.add_seekBar)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        // ✅ Correct Date Format (MM not mm)
//////        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
//////        dateInput.setText(currentDate)
//////
//////        setupSpinners()
//////
//////        backBtn.setOnClickListener { finish() }
//////        infoBtn.setOnClickListener {
//////            startActivity(Intent(this, MovieInfoActivity::class.java))
//////        }
//////
//////        playIcon.setOnClickListener {
//////            if (videoUrl.isNullOrEmpty()) {
//////              Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////            initializePlayer(videoUrl!!)
//////            playIcon.visibility = View.VISIBLE
//////       }
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    private fun setupSpinners() {
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("G", "PG", "PG-13", "R", "NC-17")
//////        )
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        )
//////    }
//////
//////    private fun initializePlayer(url: String) {
//////
//////        player?.release()
//////
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////        player!!.prepare()
//////        player!!.playWhenReady = true
//////
//////        player!!.addListener(object : Player.Listener {
//////
//////            override fun onPlaybackStateChanged(state: Int) {
//////                if (state == Player.STATE_READY) {
//////                    videoDuration = player!!.duration
//////                    if (videoDuration > 0) {
//////                        setupSeekBar()
//////                        setupRangeSlider()
//////                    }
//////                }
//////            }
//////        })
//////    }
//////
//////    // ---------------- SEEK BAR ----------------
//////
//////    private fun setupSeekBar() {
//////
//////        val p = player ?: return
//////
//////        seekBar.max = videoDuration.toInt()
//////
//////        handler.post(object : Runnable {
//////            override fun run() {
//////                if (!isUserSeeking && p.isPlaying) {
//////                    seekBar.progress = p.currentPosition.toInt()
//////                }
//////                handler.postDelayed(this, 300)
//////            }
//////        })
//////
//////        seekBar.setOnSeekBarChangeListener(object :
//////            SeekBar.OnSeekBarChangeListener {
//////
//////            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
//////                if (fromUser) {
//////                    p.seekTo(progress.toLong())
//////                }
//////            }
//////
//////            override fun onStartTrackingTouch(sb: SeekBar?) {
//////                isUserSeeking = true
//////            }
//////
//////            override fun onStopTrackingTouch(sb: SeekBar?) {
//////                isUserSeeking = false
//////            }
//////        })
//////    }
//////
//////    // ---------------- RANGE SLIDER ----------------
//////
//////    private fun setupRangeSlider() {
//////
//////        val p = player ?: return
//////
//////        clipRangeSlider.valueFrom = 0f
//////        clipRangeSlider.valueTo = videoDuration.toFloat()
//////        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
//////
//////        // Set initial time values
//////        startTimeInput.setText(formatTime(0))
//////        endTimeInput.setText(formatTime(videoDuration))
//////
//////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
//////
//////            if (!fromUser) return@addOnChangeListener
//////
//////            val startMillis = slider.values[0].toLong()
//////            val endMillis = slider.values[1].toLong()
//////
//////            startTimeInput.setText(formatTime(startMillis))
//////            endTimeInput.setText(formatTime(endMillis))
//////
//////            p.seekTo(startMillis)
//////        }
//////    }
//////
//////    private fun formatTime(millis: Long): String {
//////        val totalSeconds = millis / 1000
//////        val hours = totalSeconds / 3600
//////        val minutes = (totalSeconds % 3600) / 60
//////        val seconds = totalSeconds % 60
//////        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
//////    }
//////
//////    // ---------------- SUBMIT ----------------
//////
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////
//////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////
//////                if (response.isSuccessful) {
//////                    Toast.makeText(this@AddMetadataActivity,
//////                        "Metadata Added Successfully",
//////                        Toast.LENGTH_SHORT).show()
//////                    finish()
//////                } else {
//////                    Toast.makeText(this@AddMetadataActivity,
//////                        "Server Error: ${response.code()}",
//////                        Toast.LENGTH_LONG).show()
//////                }
//////
//////            } catch (e: Exception) {
//////                Toast.makeText(this@AddMetadataActivity,
//////                    "Network Error: ${e.localizedMessage}",
//////                    Toast.LENGTH_LONG).show()
//////            }
//////        }
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////        handler.removeCallbacksAndMessages(null)
//////    }
//////}
//////
//////
//////package com.example.movie_metadata_fromapi
//////
//////import android.content.Intent
//////import android.net.Uri
//////import android.os.Bundle
//////import android.os.Handler
//////import android.os.Looper
//////import android.util.Log
//////import android.view.View
//////import android.widget.*
//////import androidx.appcompat.app.AppCompatActivity
//////import androidx.lifecycle.lifecycleScope
//////import androidx.media3.common.MediaItem
//////import androidx.media3.common.Player
//////import androidx.media3.exoplayer.ExoPlayer
//////import androidx.media3.ui.PlayerView
//////import com.example.movie_metadata_fromapi.api.RetrofitClient
//////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//////import com.google.android.material.button.MaterialButton
//////import com.google.android.material.slider.RangeSlider
//////import com.google.android.material.textfield.TextInputEditText
//////import kotlinx.coroutines.launch
//////import java.text.SimpleDateFormat
//////import java.util.*
//////
//////class AddMetadataActivity : AppCompatActivity() {
//////
//////    private lateinit var playerView: PlayerView
//////    private lateinit var playIcon: ImageView
//////   // private lateinit var seekBar: SeekBar
//////    // private var isUserSeeking = false
//////
//////    private lateinit var clipRangeSlider: RangeSlider
//////
//////    private var player: ExoPlayer? = null
//////    private val handler = Handler(Looper.getMainLooper())
//////    private var videoDuration: Long = 0L
//////    private var isPlaying = false
//////
//////    private var startRange: Long = 0L
//////    private var endRange: Long = 0L
//////
//////    private lateinit var restrictSpinner: Spinner
//////    private lateinit var abusiveSpinner: Spinner
//////    private lateinit var startTimeInput: TextInputEditText
//////    private lateinit var endTimeInput: TextInputEditText
//////    private lateinit var dateInput: TextInputEditText
//////    private lateinit var mustWatchCheck: CheckBox
//////    private lateinit var eventInput: TextInputEditText
//////    private lateinit var locationInput: TextInputEditText
//////    private lateinit var peopleInput: TextInputEditText
//////
//////    private var movieId: Int = 0
//////    private var videoUrl: String? = null
//////
//////    override fun onCreate(savedInstanceState: Bundle?) {
//////        super.onCreate(savedInstanceState)
//////        setContentView(R.layout.editor_add_metadata)
//////
//////        playerView = findViewById(R.id.playerView)
//////        playIcon = findViewById(R.id.playIcon)
//////       // seekBar = findViewById(R.id.add_seekBar)
//////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//////
//////        restrictSpinner = findViewById(R.id.restrictSpinner)
//////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//////        startTimeInput = findViewById(R.id.startTime)
//////        endTimeInput = findViewById(R.id.endTime)
//////        dateInput = findViewById(R.id.dateCreated)
//////        mustWatchCheck = findViewById(R.id.checkMustWatch)
//////        eventInput = findViewById(R.id.eventInput)
//////        locationInput = findViewById(R.id.locationInput)
//////        peopleInput = findViewById(R.id.peopleInput)
//////
//////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//////
//////        movieId = intent.getIntExtra("movieId", 0)
//////        videoUrl = intent.getStringExtra("videoUrl")
//////
//////        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
//////        dateInput.setText(currentDate)
//////
//////        setupSpinners()
//////
//////        backBtn.setOnClickListener { finish() }
//////        infoBtn.setOnClickListener {
//////            startActivity(Intent(this, MovieInfoActivity::class.java))
//////        }
//////
//////        // PLAY / PAUSE ONLY FROM ICON
//////        playIcon.setOnClickListener {
//////
//////            if (videoUrl.isNullOrEmpty()) {
//////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
//////            }
//////
//////            if (player == null) {
//////                initializePlayer(videoUrl!!)
//////                return@setOnClickListener
//////            }
//////
//////            togglePlayback()
//////        }
//////
//////        btnSubmit.setOnClickListener { submitMetadata() }
//////    }
//////
//////    // ---------------- SPINNERS ----------------
//////
//////    private fun setupSpinners() {
//////        restrictSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("G", "PG", "PG-13", "R", "NC-17")
//////        )
//////
//////        abusiveSpinner.adapter = ArrayAdapter(
//////            this, android.R.layout.simple_spinner_dropdown_item,
//////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//////        )
//////    }
//////
//////    // ---------------- PLAYER ----------------
//////
//////    private fun initializePlayer(url: String) {
//////
//////        player?.release()
//////
//////        player = ExoPlayer.Builder(this).build()
//////        playerView.player = player
//////        playerView.useController = false // disable default touch controls
//////
//////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//////        player!!.setMediaItem(mediaItem)
//////        player!!.prepare()
//////
//////        player!!.addListener(object : Player.Listener {
//////
//////            override fun onPlaybackStateChanged(state: Int) {
//////                if (state == Player.STATE_READY) {
//////                    videoDuration = player!!.duration
//////                    if (videoDuration > 0) {
//////                        //setupSeekBar()
//////                        setupRangeSlider()
//////                    }
//////                }
//////            }
//////        })
//////
//////        togglePlayback() // start playing first time
//////    }
//////
////////    private fun togglePlayback() {
////////        player?.let {
////////            isPlaying = !isPlaying
////////            it.playWhenReady = isPlaying
////////
////////
////////            playIcon.setImageResource(
////////                if (isPlaying) android.R.drawable.ic_media_pause
////////                else android.R.drawable.ic_media_play
////////            )
////////        }
////////    }
//////
////////    private fun togglePlayback() {
////////        player?.let {
////////
////////            // Always start from selected range
////////            if (!isPlaying) {
////////                it.seekTo(startRange)
////////            }
////////
////////            isPlaying = !isPlaying
////////            it.playWhenReady = isPlaying
////////
////////            playIcon.setImageResource(
////////                if (isPlaying) android.R.drawable.ic_media_pause
////////                else android.R.drawable.ic_media_play
////////            )
////////        }
////////    }
//////private fun togglePlayback() {
//////    player?.let {
//////
//////        if (!isPlaying) {
//////            // Start from valid range
//////            if (it.currentPosition < startRange || it.currentPosition >= endRange) {
//////                it.seekTo(startRange)
//////            }
//////        }
//////
//////        isPlaying = !isPlaying
//////        it.playWhenReady = isPlaying
//////
//////        playIcon.setImageResource(
//////            if (isPlaying) android.R.drawable.ic_media_pause
//////            else android.R.drawable.ic_media_play
//////        )
//////    }
//////}
//////
//////    // ---------------- SEEK BAR ----------------
//////
////////    private fun setupSeekBar() {
////////
////////        val p = player ?: return
////////
////////        seekBar.max = videoDuration.toInt()
////////
////////        handler.post(object : Runnable {
////////            override fun run() {
////////                if (!isUserSeeking && p.isPlaying) {
////////                    seekBar.progress = p.currentPosition.toInt()
////////                }
////////                handler.postDelayed(this, 300)
////////            }
////////        })
////////
////////        seekBar.setOnSeekBarChangeListener(object :
////////            SeekBar.OnSeekBarChangeListener {
////////
////////            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
////////                if (fromUser) {
////////                    p.seekTo(progress.toLong())
////////                }
////////            }
////////
////////            override fun onStartTrackingTouch(sb: SeekBar?) {
////////                isUserSeeking = true
////////            }
////////
////////            override fun onStopTrackingTouch(sb: SeekBar?) {
////////                isUserSeeking = false
////////            }
////////        })
////////    }
//////
//////    // ---------------- RANGE SLIDER ----------------
//////
////////    private fun setupRangeSlider() {
////////
////////        clipRangeSlider.valueFrom = 0f
////////        clipRangeSlider.valueTo = videoDuration.toFloat()
////////        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
////////
////////        startTimeInput.setText(formatTime(0))
////////        endTimeInput.setText(formatTime(videoDuration))
////////
////////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
////////
////////            if (!fromUser) return@addOnChangeListener
////////
////////            val startMillis = slider.values[0].toLong()
////////            val endMillis = slider.values[1].toLong()
////////
////////            // ONLY UPDATE TEXT — DO NOT SEEK VIDEO
////////            startTimeInput.setText(formatTime(startMillis))
////////            endTimeInput.setText(formatTime(endMillis))
////////        }
////////    }
////////private fun setupRangeSlider() {
////////
////////    clipRangeSlider.valueFrom = 0f
////////    clipRangeSlider.valueTo = videoDuration.toFloat()
////////    clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
////////
////////    startRange = 0L
////////    endRange = videoDuration
////////
////////    startTimeInput.setText(formatTime(startRange))
////////    endTimeInput.setText(formatTime(endRange))
////////
////////    clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
////////
////////        if (!fromUser) return@addOnChangeListener
////////
////////        startRange = slider.values[0].toLong()
////////        endRange = slider.values[1].toLong()
////////
////////        startTimeInput.setText(formatTime(startRange))
////////        endTimeInput.setText(formatTime(endRange))
////////
////////        // 🔥 SEEK to start when user changes range
////////        player?.seekTo(startRange)
////////    }
////////
////////    // 🔥 LOOP PLAYBACK INSIDE RANGE
////////    handler.post(object : Runnable {
////////        override fun run() {
////////
////////            val p = player ?: return
////////
////////            if (p.isPlaying) {
////////                val current = p.currentPosition
////////
////////                // If reached end → go back to start
////////                if (current >= endRange) {
////////                    p.seekTo(startRange)
////////                }
////////            }
////////
////////            handler.postDelayed(this, 200)
////////        }
////////    })
////////}
//////private var isUserDragging = false
//////
//////    private fun setupRangeSlider() {
//////
//////        clipRangeSlider.valueFrom = 0f
//////        clipRangeSlider.valueTo = videoDuration.toFloat()
//////        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
//////
//////        startRange = 0L
//////        endRange = videoDuration
//////
//////        startTimeInput.setText(formatTime(startRange))
//////        endTimeInput.setText(formatTime(endRange))
//////
//////        // ✅ Update values ONLY (no seek here)
//////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
//////
//////            if (!fromUser) return@addOnChangeListener
//////
//////            startRange = slider.values[0].toLong()
//////            endRange = slider.values[1].toLong()
//////
//////            startTimeInput.setText(formatTime(startRange))
//////            endTimeInput.setText(formatTime(endRange))
//////        }
//////
//////        // ✅ Handle drag start/stop properly
//////        clipRangeSlider.addOnSliderTouchListener(object :
//////            RangeSlider.OnSliderTouchListener {
//////
//////            override fun onStartTrackingTouch(slider: RangeSlider) {
//////                isUserDragging = true
//////                player?.pause()
//////            }
//////
//////            override fun onStopTrackingTouch(slider: RangeSlider) {
//////                isUserDragging = false
//////
//////                // 🔥 Seek ONLY once when user releases
//////                player?.seekTo(startRange)
//////                player?.playWhenReady = true
//////                isPlaying = true
//////
//////                playIcon.setImageResource(android.R.drawable.ic_media_pause)
//////            }
//////        })
//////
//////        // ✅ SMOOTH RANGE CONTROL (NO FORCE LOOP)
//////        handler.post(object : Runnable {
//////            override fun run() {
//////
//////                val p = player ?: return
//////
//////                if (p.isPlaying && !isUserDragging) {
//////
//////                    val current = p.currentPosition
//////
//////                    // ✅ ONLY handle END boundary (not start)
//////                    if (current >= endRange) {
//////                        p.pause()
//////                        p.seekTo(startRange)
//////                        isPlaying = false
//////
//////                        playIcon.setImageResource(android.R.drawable.ic_media_play)
//////                    }
//////                }
//////
//////                handler.postDelayed(this, 300)
//////            }
//////        })
//////    }
//////    private fun formatTime(millis: Long): String {
//////        val totalSeconds = millis / 1000
//////        val hours = totalSeconds / 3600
//////        val minutes = (totalSeconds % 3600) / 60
//////        val seconds = totalSeconds % 60
//////        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
//////    }
//////
//////    // ---------------- SUBMIT ----------------
//////
//////    private fun submitMetadata() {
//////
//////        val startTime = startTimeInput.text.toString().trim()
//////        val endTime = endTimeInput.text.toString().trim()
//////        val date = dateInput.text.toString().trim()
//////
//////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//////            return
//////        }
//////
//////        val request = CreateMetadataRequest(
//////            movieId = movieId,
//////            startTime = startTime,
//////            endTime = endTime,
//////            dateCreated = date,
//////            mpaRating = restrictSpinner.selectedItemPosition,
//////            abusiveRating = abusiveSpinner.selectedItemPosition,
//////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//////            eventName = eventInput.text.toString().ifBlank { null },
//////            locationName = locationInput.text.toString().ifBlank { null },
//////            people = peopleInput.text.toString()
//////                .split(",")
//////                .map { it.trim() }
//////                .filter { it.isNotEmpty() }
//////                .ifEmpty { null },
//////            addedBy = Editor_login_session.getUserId(this)
//////        )
//////
//////        lifecycleScope.launch {
//////            try {
//////                val response = RetrofitClient.api.postMovieMetadata(
//////                    request,
//////                    Editor_login_session.getRole(this@AddMetadataActivity),
//////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//////                )
//////
//////                if (response.isSuccessful) {
//////                    Toast.makeText(this@AddMetadataActivity,
//////                        "Metadata Added Successfully",
//////                        Toast.LENGTH_SHORT).show()
//////                    Log.d("SUBMIT", "${response.body()
//////                    }Metadata Added Successfully")
//////                    finish()
//////                } else {
//////                    Toast.makeText(this@AddMetadataActivity,
//////                        "Server Error: ${response.code()}",
//////                        Toast.LENGTH_LONG).show()
//////                }
//////
//////            } catch (e: Exception) {
//////                Toast.makeText(this@AddMetadataActivity,
//////                    "Network Error: ${e.localizedMessage}",
//////                    Toast.LENGTH_LONG).show()
//////            }
//////        }
//////    }
//////
//////    override fun onStop() {
//////        super.onStop()
//////        player?.release()
//////        player = null
//////        handler.removeCallbacksAndMessages(null)
//////    }
//////}
////
////
////package com.example.movie_metadata_fromapi
////
////import android.content.Intent
////import android.net.Uri
////import android.os.Bundle
////import android.widget.*
////import androidx.appcompat.app.AppCompatActivity
////import androidx.lifecycle.lifecycleScope
////import androidx.media3.common.MediaItem
////import androidx.media3.common.Player
////import androidx.media3.exoplayer.ExoPlayer
////import androidx.media3.ui.PlayerView
////import com.example.movie_metadata_fromapi.api.RetrofitClient
////import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
////import com.google.android.material.button.MaterialButton
////import com.google.android.material.slider.RangeSlider
////import com.google.android.material.textfield.TextInputEditText
////import kotlinx.coroutines.launch
////import java.text.SimpleDateFormat
////import java.util.*
////
////class AddMetadataActivity : AppCompatActivity() {
////
////    private lateinit var playerView: PlayerView
////    private lateinit var playIcon: ImageView
////    private lateinit var clipRangeSlider: RangeSlider
////
////    private var player: ExoPlayer? = null
////    private var videoDuration: Long = 0L
////    private var isPlaying = false
////    private var isSliderInitialized = false
////
////    private var startRange: Long = 0L
////    private var endRange: Long = 0L
////
////    private lateinit var restrictSpinner: Spinner
////    private lateinit var abusiveSpinner: Spinner
////    private lateinit var startTimeInput: TextInputEditText
////    private lateinit var endTimeInput: TextInputEditText
////    private lateinit var dateInput: TextInputEditText
////    private lateinit var mustWatchCheck: CheckBox
////    private lateinit var eventInput: TextInputEditText
////    private lateinit var locationInput: TextInputEditText
////    private lateinit var peopleInput: TextInputEditText
////
////    private var movieId: Int = 0
////    private var videoUrl: String? = null
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.editor_add_metadata)
////
////        playerView = findViewById(R.id.playerView)
////        playIcon = findViewById(R.id.playIcon)
////        clipRangeSlider = findViewById(R.id.clipRangeSlider)
////
////        restrictSpinner = findViewById(R.id.restrictSpinner)
////        abusiveSpinner = findViewById(R.id.abusiveSpinner)
////        startTimeInput = findViewById(R.id.startTime)
////        endTimeInput = findViewById(R.id.endTime)
////        dateInput = findViewById(R.id.dateCreated)
////        mustWatchCheck = findViewById(R.id.checkMustWatch)
////        eventInput = findViewById(R.id.eventInput)
////        locationInput = findViewById(R.id.locationInput)
////        peopleInput = findViewById(R.id.peopleInput)
////
////        val backBtn = findViewById<ImageButton>(R.id.backBtn)
////        val infoBtn = findViewById<ImageButton>(R.id.add_info)
////        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
////
////        movieId = intent.getIntExtra("movieId", 0)
////        videoUrl = intent.getStringExtra("videoUrl")
////
////        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
////        dateInput.setText(currentDate)
////
////        setupSpinners()
////
////        backBtn.setOnClickListener { finish() }
////        infoBtn.setOnClickListener {
////            startActivity(Intent(this, MovieInfoActivity::class.java))
////        }
////
////        playIcon.setOnClickListener {
////            if (videoUrl.isNullOrEmpty()) {
////                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
////                return@setOnClickListener
////            }
////
////            if (player == null) {
////                initializePlayer(videoUrl!!)
////            } else {
////                togglePlayback()
////            }
////        }
////
////        btnSubmit.setOnClickListener { submitMetadata() }
////    }
////
////    // ---------------- SPINNERS ----------------
////
////    private fun setupSpinners() {
////        restrictSpinner.adapter = ArrayAdapter(
////            this, android.R.layout.simple_spinner_dropdown_item,
////            listOf("G", "PG", "PG-13", "R", "NC-17")
////        )
////
////        abusiveSpinner.adapter = ArrayAdapter(
////            this, android.R.layout.simple_spinner_dropdown_item,
////            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
////        )
////    }
////
////    // ---------------- PLAYER ----------------
////
////    private fun initializePlayer(url: String) {
////
////        player?.release()
////
////        player = ExoPlayer.Builder(this).build()
////        playerView.player = player
////        playerView.useController = false
////
////        val mediaItem = MediaItem.fromUri(Uri.parse(url))
////        player!!.setMediaItem(mediaItem)
////        player!!.prepare()
////
////        player!!.addListener(object : Player.Listener {
////
////            override fun onPlaybackStateChanged(state: Int) {
////                if (state == Player.STATE_READY && !isSliderInitialized) {
////
////                    videoDuration = player!!.duration
////
////                    if (videoDuration > 0) {
////                        setupRangeSlider()
////                        isSliderInitialized = true
////                    }
////                }
////            }
////
////            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
////                val p = player ?: return
////
////                if (isPlayingNow) {
////                    if (p.currentPosition >= endRange) {
////                        p.pause()
////                        p.seekTo(startRange)
////                        isPlaying = false
////                        playIcon.setImageResource(android.R.drawable.ic_media_play)
////                    }
////                }
////            }
////        })
////
////        togglePlayback()
////    }
////
////    private fun togglePlayback() {
////        player?.let {
////
////            if (!isPlaying) {
////                if (it.currentPosition < startRange || it.currentPosition >= endRange) {
////                    it.seekTo(startRange)
////                }
////            }
////
////            isPlaying = !isPlaying
////            it.playWhenReady = isPlaying
////
////            playIcon.setImageResource(
////                if (isPlaying) android.R.drawable.ic_media_pause
////                else android.R.drawable.ic_media_play
////            )
////        }
////    }
////
////    // ---------------- RANGE SLIDER ----------------
////
////    private fun setupRangeSlider() {
////
////        clipRangeSlider.valueFrom = 0f
////        clipRangeSlider.valueTo = videoDuration.toFloat()
////        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
////
////        startRange = 0L
////        endRange = videoDuration
////
////        startTimeInput.setText(formatTime(startRange))
////        endTimeInput.setText(formatTime(endRange))
////
////        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
////            if (!fromUser) return@addOnChangeListener
////
////            startRange = slider.values[0].toLong()
////            endRange = slider.values[1].toLong()
////
////            startTimeInput.setText(formatTime(startRange))
////            endTimeInput.setText(formatTime(endRange))
////        }
////
////        clipRangeSlider.addOnSliderTouchListener(object :
////            RangeSlider.OnSliderTouchListener {
////
////            override fun onStartTrackingTouch(slider: RangeSlider) {
////                player?.pause()
////            }
////
////            override fun onStopTrackingTouch(slider: RangeSlider) {
////                player?.seekTo(startRange)
////                player?.playWhenReady = true
////                isPlaying = true
////
////                playIcon.setImageResource(android.R.drawable.ic_media_pause)
////            }
////        })
////    }
////
////    private fun formatTime(millis: Long): String {
////        val totalSeconds = millis / 1000
////        val hours = totalSeconds / 3600
////        val minutes = (totalSeconds % 3600) / 60
////        val seconds = totalSeconds % 60
////        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
////    }
////
////    // ---------------- SUBMIT ----------------
////
////    private fun submitMetadata() {
////
////        val startTime = startTimeInput.text.toString().trim()
////        val endTime = endTimeInput.text.toString().trim()
////        val date = dateInput.text.toString().trim()
////
////        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
////            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
////            return
////        }
////
////        val request = CreateMetadataRequest(
////            movieId = movieId,
////            startTime = startTime,
////            endTime = endTime,
////            dateCreated = date,
////            mpaRating = restrictSpinner.selectedItemPosition,
////            abusiveRating = abusiveSpinner.selectedItemPosition,
////            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
////            eventName = eventInput.text.toString().ifBlank { null },
////            locationName = locationInput.text.toString().ifBlank { null },
////            people = peopleInput.text.toString()
////                .split(",")
////                .map { it.trim() }
////                .filter { it.isNotEmpty() }
////                .ifEmpty { null },
////            addedBy = Editor_login_session.getUserId(this)
////        )
////
////        lifecycleScope.launch {
////            try {
////                val response = RetrofitClient.api.postMovieMetadata(
////                    request,
////                    Editor_login_session.getRole(this@AddMetadataActivity),
////                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
////                )
////
////                if (response.isSuccessful) {
////                    Toast.makeText(this@AddMetadataActivity,
////                        "Metadata Added Successfully",
////                        Toast.LENGTH_SHORT).show()
////                    finish()
////                } else {
////                    Toast.makeText(this@AddMetadataActivity,
////                        "Server Error: ${response.code()}",
////                        Toast.LENGTH_LONG).show()
////                }
////
////            } catch (e: Exception) {
////                Toast.makeText(this@AddMetadataActivity,
////                    "Network Error: ${e.localizedMessage}",
////                    Toast.LENGTH_LONG).show()
////            }
////        }
////    }
////
////    override fun onStop() {
////        super.onStop()
////        player?.release()
////        player = null
////    }
////}
//
//package com.example.movie_metadata_fromapi
//
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.widget.*
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import androidx.media3.common.MediaItem
//import androidx.media3.common.Player
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//import com.example.movie_metadata_fromapi.api.RetrofitClient
//import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
//import com.google.android.material.button.MaterialButton
//import com.google.android.material.slider.RangeSlider
//import com.google.android.material.textfield.TextInputEditText
//import kotlinx.coroutines.launch
//import java.text.SimpleDateFormat
//import java.util.*
//
//class AddMetadataActivity : AppCompatActivity() {
//
//    private lateinit var playerView: PlayerView
//    private lateinit var playIcon: ImageView
//    private lateinit var clipRangeSlider: RangeSlider
//    private lateinit var addTimeText: TextView
//
//    private var player: ExoPlayer? = null
//    private var videoDuration: Long = 0L
//    private var isPlaying = false
//    private var isSliderInitialized = false
//
//    private var startRange: Long = 0L
//    private var endRange: Long = 0L
//
//    private val handler = Handler(Looper.getMainLooper())
//
//    private lateinit var restrictSpinner: Spinner
//    private lateinit var abusiveSpinner: Spinner
//    private lateinit var startTimeInput: TextInputEditText
//    private lateinit var endTimeInput: TextInputEditText
//    private lateinit var dateInput: TextInputEditText
//    private lateinit var mustWatchCheck: CheckBox
//    private lateinit var eventInput: TextInputEditText
//    private lateinit var locationInput: TextInputEditText
//    private lateinit var peopleInput: TextInputEditText
//
//    private var movieId: Int = 0
//    private var videoUrl: String? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.editor_add_metadata)
//
//        playerView = findViewById(R.id.playerView)
//        playIcon = findViewById(R.id.playIcon)
//        clipRangeSlider = findViewById(R.id.clipRangeSlider)
//        addTimeText = findViewById(R.id.addtimeText)
//
//        restrictSpinner = findViewById(R.id.restrictSpinner)
//        abusiveSpinner = findViewById(R.id.abusiveSpinner)
//        startTimeInput = findViewById(R.id.startTime)
//        endTimeInput = findViewById(R.id.endTime)
//        dateInput = findViewById(R.id.dateCreated)
//        mustWatchCheck = findViewById(R.id.checkMustWatch)
//        eventInput = findViewById(R.id.eventInput)
//        locationInput = findViewById(R.id.locationInput)
//        peopleInput = findViewById(R.id.peopleInput)
//
//        val backBtn = findViewById<ImageButton>(R.id.backBtn)
//        val infoBtn = findViewById<ImageButton>(R.id.add_info)
//        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)
//
//        movieId = intent.getIntExtra("movieId", 0)
//        videoUrl = intent.getStringExtra("videoUrl")
//
//        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
//        dateInput.setText(currentDate)
//
//        setupSpinners()
//
//        backBtn.setOnClickListener { finish() }
//        infoBtn.setOnClickListener {
//            startActivity(Intent(this, MovieInfoActivity::class.java))
//        }
//
//        playIcon.setOnClickListener {
//            if (videoUrl.isNullOrEmpty()) {
//                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            if (player == null) {
//                initializePlayer(videoUrl!!)
//            } else {
//                togglePlayback()
//            }
//        }
//
//        btnSubmit.setOnClickListener { submitMetadata() }
//    }
//
//    // ---------------- SPINNERS ----------------
//
//    private fun setupSpinners() {
//        restrictSpinner.adapter = ArrayAdapter(
//            this, android.R.layout.simple_spinner_dropdown_item,
//            listOf("G", "PG", "PG-13", "R", "NC-17")
//        )
//
//        abusiveSpinner.adapter = ArrayAdapter(
//            this, android.R.layout.simple_spinner_dropdown_item,
//            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
//        )
//    }
//
//    // ---------------- PLAYER ----------------
//
//    private fun initializePlayer(url: String) {
//
//        player?.release()
//
//        player = ExoPlayer.Builder(this).build()
//        playerView.player = player
//        playerView.useController = false
//
//        val mediaItem = MediaItem.fromUri(Uri.parse(url))
//        player!!.setMediaItem(mediaItem)
//        player!!.prepare()
//
//        player!!.addListener(object : Player.Listener {
//            override fun onPlaybackStateChanged(state: Int) {
//                if (state == Player.STATE_READY && !isSliderInitialized) {
//
//                    videoDuration = player!!.duration
//
//                    if (videoDuration > 0) {
//                        setupRangeSlider()
//                        isSliderInitialized = true
//                    }
//                }
//            }
//        })
//
//        togglePlayback()
//        startTrackingPlayback()
//    }
//
//    private fun togglePlayback() {
//        player?.let {
//
//            if (!isPlaying) {
//                if (it.currentPosition < startRange || it.currentPosition >= endRange) {
//                    it.seekTo(startRange)
//                }
//            }
//
//            isPlaying = !isPlaying
//            it.playWhenReady = isPlaying
//
//            playIcon.setImageResource(
//                if (isPlaying) android.R.drawable.ic_media_pause
//                else android.R.drawable.ic_media_play
//            )
//        }
//    }
//
//    // ---------------- RANGE SLIDER ----------------
//
//    private fun setupRangeSlider() {
//
//        clipRangeSlider.valueFrom = 0f
//        clipRangeSlider.valueTo = videoDuration.toFloat()
//        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())
//
//        startRange = 0L
//        endRange = videoDuration
//
//        startTimeInput.setText(formatTime(startRange))
//        endTimeInput.setText(formatTime(endRange))
//
//        addTimeText.text = "${formatTime(startRange)} / ${formatTime(endRange)}"
//
//        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
//            if (!fromUser) return@addOnChangeListener
//
//            startRange = slider.values[0].toLong()
//            endRange = slider.values[1].toLong()
//
//            startTimeInput.setText(formatTime(startRange))
//            endTimeInput.setText(formatTime(endRange))
//
//            // 🔥 update range text
//            addTimeText.text = "${formatTime(startRange)} / ${formatTime(endRange)}"
//        }
//
//        clipRangeSlider.addOnSliderTouchListener(object :
//            RangeSlider.OnSliderTouchListener {
//
//            override fun onStartTrackingTouch(slider: RangeSlider) {
//                player?.pause()
//            }
//
//            override fun onStopTrackingTouch(slider: RangeSlider) {
//                player?.seekTo(startRange)
//                player?.playWhenReady = true
//                isPlaying = true
//
//                playIcon.setImageResource(android.R.drawable.ic_media_pause)
//            }
//        })
//    }
//
//    // ---------------- TRACK PLAYBACK ----------------
//
//    private fun startTrackingPlayback() {
//
//        handler.post(object : Runnable {
//            override fun run() {
//
//                val p = player ?: return
//
//                if (p.isPlaying) {
//
//                    val current = p.currentPosition
//
//                    // 🔥 STOP AT END RANGE
//                    if (current >= endRange) {
//                        p.pause()
//                        p.seekTo(startRange)
//                        isPlaying = false
//
//                        playIcon.setImageResource(android.R.drawable.ic_media_play)
//                        return
//                    }
//
//                    // 🔥 LIVE TIME UPDATE
//                    addTimeText.text =
//                        "${formatTime(current)} / ${formatTime(endRange)}"
//                }
//
//                handler.postDelayed(this, 300)
//            }
//        })
//    }
//
//    private fun formatTime(millis: Long): String {
//        val totalSeconds = millis / 1000
//        val hours = totalSeconds / 3600
//        val minutes = (totalSeconds % 3600) / 60
//        val seconds = totalSeconds % 60
//        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
//    }
//
//    // ---------------- SUBMIT ----------------
//
//    private fun submitMetadata() {
//
//        val startTime = startTimeInput.text.toString().trim()
//        val endTime = endTimeInput.text.toString().trim()
//        val date = dateInput.text.toString().trim()
//
//        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
//            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val request = CreateMetadataRequest(
//            movieId = movieId,
//            startTime = startTime,
//            endTime = endTime,
//            dateCreated = date,
//            mpaRating = restrictSpinner.selectedItemPosition,
//            abusiveRating = abusiveSpinner.selectedItemPosition,
//            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
//            eventName = eventInput.text.toString().ifBlank { null },
//            locationName = locationInput.text.toString().ifBlank { null },
//            people = peopleInput.text.toString()
//                .split(",")
//                .map { it.trim() }
//                .filter { it.isNotEmpty() }
//                .ifEmpty { null },
//            addedBy = Editor_login_session.getUserId(this)
//        )
//
//        lifecycleScope.launch {
//            try {
//                val response = RetrofitClient.api.postMovieMetadata(
//                    request,
//                    Editor_login_session.getRole(this@AddMetadataActivity),
//                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
//                )
//
//                if (response.isSuccessful) {
//                    Toast.makeText(this@AddMetadataActivity,
//                        "Metadata Added Successfully",
//                        Toast.LENGTH_SHORT).show()
//                    finish()
//                } else {
//                    Toast.makeText(this@AddMetadataActivity,
//                        "Server Error: ${response.code()}",
//                        Toast.LENGTH_LONG).show()
//                }
//
//            } catch (e: Exception) {
//                Toast.makeText(this@AddMetadataActivity,
//                    "Network Error: ${e.localizedMessage}",
//                    Toast.LENGTH_LONG).show()
//            }
//        }
//    }
//
//    override fun onStop() {
//        super.onStop()
//        player?.release()
//        player = null
//        handler.removeCallbacksAndMessages(null)
//    }
//}

package com.example.movie_metadata_fromapi

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.RangeSlider
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddMetadataActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var playIcon: ImageView
    private lateinit var clipRangeSlider: RangeSlider
    private lateinit var addTimeText: TextView

    private var player: ExoPlayer? = null
    private var videoDuration: Long = 0L
    private var isPlaying = false
    private var isSliderInitialized = false

    private var startRange: Long = 0L
    private var endRange: Long = 0L

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var restrictSpinner: Spinner
    private lateinit var abusiveSpinner: Spinner
    private lateinit var startTimeInput: TextInputEditText
    private lateinit var endTimeInput: TextInputEditText
    private lateinit var dateInput: TextInputEditText
    private lateinit var mustWatchCheck: CheckBox
    private lateinit var eventInput: TextInputEditText
    private lateinit var locationInput: TextInputEditText
    private lateinit var peopleInput: TextInputEditText

    private var movieId: Int = 0
    private var videoUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editor_add_metadata)

        playerView = findViewById(R.id.playerView)
        playIcon = findViewById(R.id.playIcon)
        clipRangeSlider = findViewById(R.id.clipRangeSlider)
        addTimeText = findViewById(R.id.addtimeText)

        restrictSpinner = findViewById(R.id.restrictSpinner)
        abusiveSpinner = findViewById(R.id.abusiveSpinner)
        startTimeInput = findViewById(R.id.startTime)
        endTimeInput = findViewById(R.id.endTime)
        dateInput = findViewById(R.id.dateCreated)
        mustWatchCheck = findViewById(R.id.checkMustWatch)
        eventInput = findViewById(R.id.eventInput)
        locationInput = findViewById(R.id.locationInput)
        peopleInput = findViewById(R.id.peopleInput)

        val backBtn = findViewById<ImageButton>(R.id.backBtn)
        val infoBtn = findViewById<ImageButton>(R.id.add_info)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)

        movieId = intent.getIntExtra("movieId", 0)
        videoUrl = intent.getStringExtra("videoUrl")

        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        dateInput.setText(currentDate)

        setupSpinners()

        backBtn.setOnClickListener { finish() }
        infoBtn.setOnClickListener {
            startActivity(Intent(this, MovieInfoActivity::class.java))
        }

        playIcon.setOnClickListener {
            if (videoUrl.isNullOrEmpty()) {
                Toast.makeText(this, "Video missing", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (player == null) initializePlayer(videoUrl!!) else togglePlayback()
        }

        btnSubmit.setOnClickListener { submitMetadata() }
    }

    // ---------------- SPINNERS ----------------

    private fun setupSpinners() {
        restrictSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            listOf("G", "PG", "PG-13", "R", "NC-17")
        )
        abusiveSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            listOf("AH", "AX", "AXX", "AXXX", "AXXXX")
        )
    }

    // ---------------- PLAYER ----------------

    private fun initializePlayer(url: String) {
        player?.release()
        player = ExoPlayer.Builder(this).build()
        playerView.player = player
        playerView.useController = false

        val mediaItem = MediaItem.fromUri(Uri.parse(url))
        player!!.setMediaItem(mediaItem)
        player!!.prepare()

        player!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY && !isSliderInitialized) {
                    videoDuration = player!!.duration
                    if (videoDuration > 0) {
                        setupRangeSlider()
                        isSliderInitialized = true
                    }
                }
            }
        })

        togglePlayback()
        startTrackingPlayback()
    }

    private fun togglePlayback() {
        player?.let {
            if (!isPlaying && (it.currentPosition < startRange || it.currentPosition >= endRange)) {
                it.seekTo(startRange)
            }
            isPlaying = !isPlaying
            it.playWhenReady = isPlaying
            playIcon.setImageResource(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            )
        }
    }

    // ---------------- RANGE SLIDER ----------------

    private fun setupRangeSlider() {
        clipRangeSlider.valueFrom = 0f
        clipRangeSlider.valueTo = videoDuration.toFloat()
        clipRangeSlider.values = listOf(0f, videoDuration.toFloat())

        startRange = 0L
        endRange = videoDuration

        startTimeInput.setText(formatTime(startRange))
        endTimeInput.setText(formatTime(endRange))
        addTimeText.text = "${formatTime(startRange)} / ${formatTime(endRange)}"

        clipRangeSlider.addOnChangeListener { slider, _, fromUser ->
            if (!fromUser) return@addOnChangeListener
            startRange = slider.values[0].toLong()
            endRange = slider.values[1].toLong()
            startTimeInput.setText(formatTime(startRange))
            endTimeInput.setText(formatTime(endRange))
            addTimeText.text = "${formatTime(startRange)} / ${formatTime(endRange)}"
        }

        clipRangeSlider.addOnSliderTouchListener(object :
            RangeSlider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: RangeSlider) {
                player?.pause()
                isPlaying = false
            }

            override fun onStopTrackingTouch(slider: RangeSlider) {
                player?.seekTo(startRange)
                player?.playWhenReady = true
                isPlaying = true
                playIcon.setImageResource(android.R.drawable.ic_media_pause)
            }
        })
    }

    // ---------------- TRACK PLAYBACK ----------------

    private fun startTrackingPlayback() {
        handler.removeCallbacksAndMessages(null)

        handler.post(object : Runnable {
            override fun run() {
                val p = player ?: return
                if (p.isPlaying) {
                    val current = p.currentPosition
                    if (current >= endRange) {
                        p.pause()
                        p.seekTo(startRange)
                        isPlaying = false
                        playIcon.setImageResource(android.R.drawable.ic_media_play)
                    }
                    addTimeText.text = "${formatTime(current)} / ${formatTime(endRange)}"
                }
                handler.postDelayed(this, 200)
            }
        })
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    // ---------------- SUBMIT ----------------

    private fun submitMetadata() {
        val startTime = startTimeInput.text.toString().trim()
        val endTime = endTimeInput.text.toString().trim()
        val date = dateInput.text.toString().trim()

        if (movieId <= 0 || startTime.isEmpty() || endTime.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val request = CreateMetadataRequest(
            movieId = movieId,
            startTime = startTime,
            endTime = endTime,
            dateCreated = date,
            mpaRating = restrictSpinner.selectedItemPosition,
            abusiveRating = abusiveSpinner.selectedItemPosition,
            mustWatch = if (mustWatchCheck.isChecked) 1 else 0,
            eventName = eventInput.text.toString().ifBlank { null },
            locationName = locationInput.text.toString().ifBlank { null },
            people = peopleInput.text.toString().split(",").map { it.trim() }
                .filter { it.isNotEmpty() }.ifEmpty { null },
            addedBy = Editor_login_session.getUserId(this)
        )

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.postMovieMetadata(
                    request,
                    Editor_login_session.getRole(this@AddMetadataActivity),
                    Editor_login_session.getUserId(this@AddMetadataActivity).toString()
                )
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@AddMetadataActivity,
                        "Metadata Added Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@AddMetadataActivity,
                        "Server Error: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@AddMetadataActivity,
                    "Network Error: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
        handler.removeCallbacksAndMessages(null)
    }
}