package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.MovieMetadata
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.RangeSlider
import com.google.android.material.textfield.TextInputEditText
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditMetadataActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var playIcon: ImageView
    private lateinit var startTimeInput: TextInputEditText
    private lateinit var endTimeInput: TextInputEditText
    private lateinit var dateInput: TextInputEditText
    private lateinit var restrictSpinner: Spinner
    private lateinit var abusiveSpinner: Spinner
    private lateinit var mustWatchCheck: CheckBox
    private lateinit var eventInput: TextInputEditText
    private lateinit var locationInput: TextInputEditText
    private lateinit var peopleInput: TextInputEditText
    private lateinit var clipRangeSlider: RangeSlider
    private lateinit var btnSubmit: MaterialButton

    private var metadata: MovieMetadata? = null

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.updatescreen)

        // Bind views
        playerView = findViewById(R.id.playerView)
        playIcon = findViewById(R.id.playIcon)
        startTimeInput = findViewById(R.id.startTime)
        endTimeInput = findViewById(R.id.endTime)
        dateInput = findViewById(R.id.dateCreated)
        restrictSpinner = findViewById(R.id.restrictSpinner)
        abusiveSpinner = findViewById(R.id.abusiveSpinner)
        mustWatchCheck = findViewById(R.id.checkMustWatch)
        eventInput = findViewById(R.id.eventInput)
        locationInput = findViewById(R.id.locationInput)
        peopleInput = findViewById(R.id.peopleInput)
        clipRangeSlider = findViewById(R.id.clipRangeSlider)
        btnSubmit = findViewById(R.id.btnSubmit)

        // ✅ Initialize spinner options first
        setupSpinners()

        val metadataId = intent.getIntExtra("metadataId", 0)
        loadMetadata(metadataId)

        btnSubmit.setOnClickListener {
            updateMetadata()
        }
    }

    private fun setupSpinners() {
        val restrictOptions = listOf(
            "General Audience (G)",
            "Parental Guidance (PG)",
            "Parents Strongly Cautioned (PG-13)",
            "Restricted (R)",
            "No One 17 & Under Admitted (NC-17)"
        )
        val abusiveOptions = listOf("AH", "AX", "AXX", "AXXX", "AXXXX")

        restrictSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            restrictOptions
        )

        abusiveSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            abusiveOptions
        )
    }

    private fun loadMetadata(id: Int) {
        lifecycleScope.launch {
            try {
                metadata = withContext(Dispatchers.IO) {
                    val list = RetrofitClient.api.getAllMetadata(id)
                    list.firstOrNull()
                }

                metadata?.let { meta ->
                    // Fill UI with existing metadata
                    startTimeInput.setText(meta.startTime)
                    endTimeInput.setText(meta.endTime)
                    dateInput.setText(meta.dateCreated)
                    mustWatchCheck.isChecked = meta.mustWatch == 1

                    restrictSpinner.setSelection(meta.mpaRating)
                    abusiveSpinner.setSelection(meta.abusiveRating)

                    eventInput.setText(meta.movieInfo?.event ?: "")
                    locationInput.setText(meta.movieInfo?.location ?: "")
                    peopleInput.setText(meta.movieInfo?.people?.joinToString(",") ?: "")

                    setupVideo(meta.movie.filePath ?: "")
                    setupRangeSlider(meta.startTime, meta.endTime)
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditMetadataActivity, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupVideo(path: String) {
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        val mediaItem = MediaItem.fromUri("file:///android_asset/$path")
        player.setMediaItem(mediaItem)
        player.prepare()

        playIcon.setOnClickListener {
            if (player.isPlaying) player.pause() else player.play()
        }
    }

    private fun setupRangeSlider(start: String, end: String) {
        clipRangeSlider.valueFrom = 0f
        clipRangeSlider.valueTo = 100f
        clipRangeSlider.values = listOf(timeToFloat(start), timeToFloat(end))

        clipRangeSlider.addOnChangeListener { slider, _, _ ->
            val values = slider.values
            startTimeInput.setText(floatToTime(values[0]))
            endTimeInput.setText(floatToTime(values[1]))
        }
    }

    private fun updateMetadata() {
        val meta = metadata ?: return

        val updated = meta.copy(
            startTime = startTimeInput.text.toString(),
            endTime = endTimeInput.text.toString(),
            dateCreated = dateInput.text.toString(),
            mpaRating = restrictSpinner.selectedItemPosition,
            abusiveRating = abusiveSpinner.selectedItemPosition,
            mustWatch = if (mustWatchCheck.isChecked) 1 else 0
        )

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.api.updateMetadata(meta.id, updated, "Editor", "1")
                }
                Toast.makeText(this@EditMetadataActivity, "Metadata updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@EditMetadataActivity, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun timeToFloat(time: String): Float {
        val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
        return parts[0] * 3600f + parts[1] * 60f + parts[2]
    }

    private fun floatToTime(seconds: Float): String {
        val h = (seconds / 3600).toInt()
        val m = ((seconds % 3600) / 60).toInt()
        val s = (seconds % 60).toInt()
        return "%02d:%02d:%02d".format(h, m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}
