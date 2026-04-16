package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movie_metadata_fromapi.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewActivity:AppCompatActivity() {
    private lateinit var recycler:RecyclerView
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editor_view_metadata)
        recycler = findViewById(R.id.metadataRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        val movieid = intent.getIntExtra("movieId", 0)
        loadMetadata(movieid)
    }
    private fun loadMetadata(id: Int) {

        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getMovieMetadata(id)
                }

                recycler.adapter = MetadataAdapter(result)

            } catch (e: Exception) {
                Toast.makeText(this@ViewActivity,
                    "Failed: ${e.message}",
                    Toast.LENGTH_LONG).show()
            }
        }
    }
}