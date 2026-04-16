//package com.example.movie_metadata_fromapi
//
//
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import android.widget.Button
//import android.widget.GridView
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import com.example.movie_metadata_fromapi.api.RetrofitClient
//import com.example.movie_metadata_fromapi.data.MovieResponse
//import com.google.android.material.button.MaterialButton
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//
////class MovieGalleryActivity : AppCompatActivity() {
////
////    private lateinit var loginBtn: MaterialButton
////    private lateinit var advanceBtn: Button
////    private lateinit var movieGrid: GridView
////    private lateinit var movieAdapter: MovieGalleryAdopter
////
////    private val movieThumbnails = mutableListOf<String>()
////    private var loginUserID: Int = -1
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.movie_gallary)
////
////        loginBtn = findViewById(R.id.btn_login)
////        advanceBtn = findViewById(R.id.advanceButton)
////        movieGrid = findViewById(R.id.videoGridView)
////
////        loginUserID = Editor_login_session.getUserId(this)
////
////
////        movieAdapter = MovieGalleryAdopter(this, movieThumbnails, loginUserID!=-1,
////            Editor_login_session.getRole(this)
////            )
////        movieGrid.adapter = movieAdapter
////
////        // check login state
////        loginUserID = Editor_login_session.getUserId(this)
////        val loginrole=Editor_login_session.getRole(this)
////
////        if (loginUserID == -1) {
////            loginBtn.text = "Login"
////            loadMoviesFromApi()
////        } else {
////            loginBtn.text = "Logout"
////            when(loginrole){
////                "editor"->{
////                    loadMoviesByEditorID(loginUserID)
////                }
////                "user"->{
////                    loadMoviesFromApi()
////                }
////                else->{
////                    loadMoviesFromApi()
////                }
////
////
////            }
////        }
////
//////        loginBtn.setOnClickListener {
//////            if (loginUserID == -1) {
//////                startActivity(Intent(this, EditorLoginActivity::class.java))
//////                finish()
//////            } else {
//////                Editor_login_session.logout(this)
//////                loginUserID = -1
//////                loginBtn.text = "Login"
//////                movieAdapter.updateLoginState(false) // ⭐ IMPORTANT
//////
//////
//////                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
//////                loadMoviesFromApi()
//////            }
//////        }
////        loginBtn.setOnClickListener {
////
////            if (!Editor_login_session.isLoggedIn(this)) {
////                startActivity(Intent(this, EditorLoginActivity::class.java))
////                finish()
////                return@setOnClickListener
////            }
////
////            Editor_login_session.logout(this)
////            movieAdapter.updateLoginState(false)
////
////            loginBtn.text = "Login"
////            loadMoviesFromApi()
////
////            Toast.makeText(this,"Logged out",Toast.LENGTH_SHORT).show()
////        }
////    }
////    override fun onResume() {
////        super.onResume()
////
////        val id = Editor_login_session.getUserId(this)
////
////        movieAdapter.updateLoginState(id != -1)
////    }
////
////
////    // ---------- LOAD ALL MOVIES ----------
////    private fun loadMoviesFromApi() {
////        lifecycleScope.launch {
////            try {
////                val movies = withContext(Dispatchers.IO) {
////                    RetrofitClient.api.getallmovies()
////                }
////
////                movieThumbnails.clear()
////
////                for (m in movies) {
////                    val path = m.filePath ?: continue
////                    val fullUrl = "http://192.168.8.102:5084/" + path.replace("\\", "/")
////                    movieThumbnails.add(fullUrl)
////                    Log.d("Movie_path",m.filePath)
////
////                }
////
////                movieAdapter.updateList(movieThumbnails)
////               // movieAdapter.updateLoginState(true)
////
////                Log.d("API_DATA", movies.toString())
////
////            } catch (e: Exception) {
////                Log.e("API_ERROR", "Failed loading movies", e)
////                Toast.makeText(this@MovieGalleryActivity,
////                    "Error loading movies",
////                    Toast.LENGTH_LONG).show()
////            }
////        }
////    }
////
////    // ---------- LOAD EDITOR MOVIES ----------
////    private fun loadMoviesByEditorID(editorId: Int) {
////        lifecycleScope.launch {
////            try {
////                val movies = withContext(Dispatchers.IO) {
////                    RetrofitClient.api.getmoviesbyeditorid(editorId)
////                }
////
////                movieThumbnails.clear()
////
////                for (m in movies) {
////                    val path = m.filePath ?: continue
////                    val fullUrl = "http://192.168.8.102:5084/" + path.replace("\\", "/")
////                    movieThumbnails.add(fullUrl)
////                    movieAdapter.setMovieId(fullUrl, m.id)
////                }
////
////                movieAdapter.updateList(movieThumbnails)
////                Log.d("API_SUCCESS", "Editor movies loaded")
////
////            } catch (e: Exception) {
////                Log.e("API_ERROR", "Editor movie load failed", e)
////                Toast.makeText(this@MovieGalleryActivity,
////                    "Failed loading assigned movies",
////                    Toast.LENGTH_SHORT).show()
////            }
////        }
////    }
////}
//class MovieGalleryActivity : AppCompatActivity() {
//
//    private lateinit var loginBtn: MaterialButton
//    private lateinit var movieGrid: GridView
//    private lateinit var movieAdapter: MovieGalleryAdopter
//
//    private val movieThumbnails = mutableListOf<String>()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.movie_gallary)
//
//        loginBtn = findViewById(R.id.btn_login)
//        movieGrid = findViewById(R.id.videoGridView)
//
//        movieAdapter = MovieGalleryAdopter(
//            this,
//            movieThumbnails,
//            Editor_login_session.getUserId(this),
//            Editor_login_session.getRole(this)
//        )
//
//        movieGrid.adapter = movieAdapter
//
//        updateScreen()
//
//        loginBtn.setOnClickListener {
//
//            if (!Editor_login_session.isLoggedIn(this)) {
//                startActivity(Intent(this, EditorLoginActivity::class.java))
//                return@setOnClickListener
//            }
//
//            Editor_login_session.logout(this)
//            Toast.makeText(this,"Logged out",Toast.LENGTH_SHORT).show()
//
//            updateScreen()
//        }
//        val advanceBtn=findViewById<Button>(R.id.advanceButton)
//        advanceBtn.setOnClickListener {
//            startActivity(Intent(this,Advance_Search_Activity::class.java))
//            val movies = intent.getSerializableExtra("movies") as? ArrayList<MovieResponse>
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        updateScreen()
//    }
//
//    private fun updateScreen() {
//
//        val userId = Editor_login_session.getUserId(this)
//        val role = Editor_login_session.getRole(this)
//
//        movieAdapter.updateUser(userId, role)
//
//        if (userId == -1) {
//            loginBtn.text = "Login"
//            loadAllMovies()
//            return
//        }
//
//        loginBtn.text = "Logout"
//
//        if (role.equals("editor", true))
//            loadEditorMovies(userId)
//        else
//            loadAllMovies()
//    }
//
//    // ---------------- LOAD ALL MOVIES ----------------
//    private fun loadAllMovies() {
//
//        lifecycleScope.launch {
//
//            try {
//                val movies = withContext(Dispatchers.IO) {
//                    RetrofitClient.api.getallmovies()
//                }
//
//                movieThumbnails.clear()
//
//                for (m in movies) {
//                    val path = m.filePath ?: continue
//                    val url = "http://192.168.8.102:5084/" + path.replace("\\", "/")
//                    movieThumbnails.add(url)
//                    movieAdapter.setMovieId(url, m.id)
//                }
//
//                movieAdapter.updateList(movieThumbnails)
//
//            } catch (e: Exception) {
//                Toast.makeText(this@MovieGalleryActivity,"Load failed",Toast.LENGTH_LONG).show()
//            }
//        }
//    }
//
//    // ---------------- EDITOR MOVIES ----------------
//    private fun loadEditorMovies(editorId: Int) {
//
//        lifecycleScope.launch {
//
//            try {
//                val movies = withContext(Dispatchers.IO) {
//                    RetrofitClient.api.getmoviesbyeditorid(editorId)
//                }
//
//                movieThumbnails.clear()
//
//                for (m in movies) {
//                    val path = m.filePath ?: continue
//                    val url = "http://192.168.8.102:5084/" + path.replace("\\", "/")
//                    movieThumbnails.add(url)
//                    movieAdapter.setMovieId(url, m.id)
//                }
//
//                movieAdapter.updateList(movieThumbnails)
//
//            } catch (e: Exception) {
//                Toast.makeText(this@MovieGalleryActivity,"Assigned movies failed",Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//}

package com.example.movie_metadata_fromapi

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.GridView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.MovieResponse
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MovieGalleryActivity : AppCompatActivity() {

    private lateinit var loginBtn: MaterialButton
    private lateinit var movieGrid: GridView
    private lateinit var movieAdapter: MovieGalleryAdopter

    private val movieThumbnails = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.movie_gallary)

        loginBtn = findViewById(R.id.btn_login)
        movieGrid = findViewById(R.id.videoGridView)

        movieAdapter = MovieGalleryAdopter(
            this,
            movieThumbnails,
            Editor_login_session.getUserId(this),
            Editor_login_session.getRole(this)
        )
        movieGrid.adapter = movieAdapter

        // Check if this activity received Advance Search movies
        handleAdvanceSearchMovies()

        // ---------------- Login Button ----------------
        loginBtn.setOnClickListener {
            if (!Editor_login_session.isLoggedIn(this)) {
                startActivity(Intent(this, EditorLoginActivity::class.java))
                return@setOnClickListener
            }

            Editor_login_session.logout(this)
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
            updateScreen()
        }

        // ---------------- Advance Search Button ----------------
        val advanceBtn = findViewById<Button>(R.id.advanceButton)
        advanceBtn.setOnClickListener {
            startActivity(Intent(this, Advance_Search_Activity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateScreen()
    }

    // ---------------- Handle Movies from Advance Search ----------------
    private fun handleAdvanceSearchMovies() {
        val moviesFromAdvance =
            intent.getSerializableExtra("movies") as? ArrayList<MovieResponse>
        if (!moviesFromAdvance.isNullOrEmpty()) {
            movieThumbnails.clear()
            for (m in moviesFromAdvance) {
                val path = m.movie.filePath ?: continue
                val url = "http://192.168.8.102:5084/" + path.replace("\\", "/")
                movieThumbnails.add(url)
                movieAdapter.setMovieId(url, m.movie.id)
            }
            movieAdapter.updateList(movieThumbnails)
        } else {
            // If no advance search, continue normal flow
            updateScreen()
        }
    }

    // ---------------- Update Screen Based on Login ----------------
    private fun updateScreen() {
        val userId = Editor_login_session.getUserId(this)
        val role = Editor_login_session.getRole(this)

        movieAdapter.updateUser(userId, role)

        if (userId == -1) {
            loginBtn.text = "Login"
            loadAllMovies()
            return
        }

        loginBtn.text = "Logout"

        if (role.equals("editor", true))
            loadEditorMovies(userId)
        else
            loadAllMovies()
    }

    // ---------------- Load All Movies ----------------
    private fun loadAllMovies() {
        lifecycleScope.launch {
            try {
                val movies = withContext(Dispatchers.IO) { RetrofitClient.api.getallmovies() }
                movieThumbnails.clear()
                for (m in movies) {
                    val path = m.filePath ?: continue
                    val url = "http://192.168.8.102:5084/" + path.replace("\\", "/")
                    movieThumbnails.add(url)
                    movieAdapter.setMovieId(url, m.id)
                }
                movieAdapter.updateList(movieThumbnails)
            } catch (e: Exception) {
                Toast.makeText(this@MovieGalleryActivity, "Load failed", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }

    // ---------------- Load Editor Movies ----------------
    private fun loadEditorMovies(editorId: Int) {
        lifecycleScope.launch {
            try {
                val movies =
                    withContext(Dispatchers.IO) { RetrofitClient.api.getmoviesbyeditorid(editorId) }
                movieThumbnails.clear()
                for (m in movies) {
                    val path = m.filePath ?: continue
                    val url = "http://192.168.8.102:5084/" + path.replace("\\", "/")
                    movieThumbnails.add(url)
                    movieAdapter.setMovieId(url, m.id)
                }
                movieAdapter.updateList(movieThumbnails)
            } catch (e: Exception) {
                Toast.makeText(this@MovieGalleryActivity, "Assigned movies failed", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}
