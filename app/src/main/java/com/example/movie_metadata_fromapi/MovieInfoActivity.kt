package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MovieInfoActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_info)

        val saveBtn = findViewById<Button>(R.id.saveMovieInfo)

        saveBtn.setOnClickListener {
            Toast.makeText(this,"Movie Info Saved",Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}