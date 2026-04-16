////package com.example.movie_metadata_fromapi
////
////import android.annotation.SuppressLint
////import android.os.Bundle
////import android.widget.Toast
////import androidx.appcompat.app.AppCompatActivity
////import androidx.lifecycle.lifecycleScope
////import androidx.recyclerview.widget.LinearLayoutManager
////import androidx.recyclerview.widget.RecyclerView
////import com.example.movie_metadata_fromapi.api.RetrofitClient
////import kotlinx.coroutines.Dispatchers
////import kotlinx.coroutines.launch
////import kotlinx.coroutines.withContext
////
////class ViewAllMetadataActivity : AppCompatActivity() {
////
////    private lateinit var recycler: RecyclerView
////
////    @SuppressLint("MissingInflatedId")
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        setContentView(R.layout.view_all_metadata)
////
////        recycler = findViewById(R.id.metadataRecycler)
////        recycler.layoutManager = LinearLayoutManager(this)
////
////        val movieId = intent.getIntExtra("movieId", 0)
////
////        loadAllMetadata(movieId)
////    }
////
////    private fun loadAllMetadata(id: Int) {
////
////        lifecycleScope.launch {
////
////            try {
////
////                val list = withContext(Dispatchers.IO) {
////                    RetrofitClient.api.getAllMetadata(id)
////                }
////
////                recycler.adapter = FullMetadataAdapter(list)
////
////            } catch (e: Exception) {
////                Toast.makeText(this@ViewAllMetadataActivity,
////                    e.message,
////                    Toast.LENGTH_LONG).show()
////            }
////        }
////    }
////}
//package com.example.movie_metadata_fromapi
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.movie_metadata_fromapi.api.RetrofitClient
//import com.example.movie_metadata_fromapi.data.MovieMetadata
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import retrofit2.HttpException
//
//class ViewAllMetadataActivity : AppCompatActivity() {
//
//    private lateinit var recycler: RecyclerView
//    private lateinit var adapter: FullMetadataAdapter
//    private var metadataList = mutableListOf<MovieMetadata>()
//
//
//    @SuppressLint("MissingInflatedId")
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.view_all_metadata)
//
//        recycler = findViewById(R.id.metadataRecycler)
//        recycler.layoutManager = LinearLayoutManager(this)
//
//        val movieId = intent.getIntExtra("movieId", 0)
//        loadAllMetadata(movieId)
//    }
//
//    private fun loadAllMetadata(movieId: Int) {
//        lifecycleScope.launch {
//            try {
//                val list = withContext(Dispatchers.IO) {
//                    RetrofitClient.api.getAllMetadata(movieId)
//                }
//                val role=Editor_login_session.getRole(this@ViewAllMetadataActivity)
//                metadataList = list.toMutableList()
//                adapter = FullMetadataAdapter(
//                    role,
//                    metadataList,
//                    onDeleteClick = { item, position ->
//                        confirmDelete(item.id, position)
//                    },
//                    onEditClick = { item, position ->
//                        openEditScreen(item, position)
//                    },
//
//                )
//
//                recycler.adapter = adapter
//
//            } catch (e: Exception) {
//                Toast.makeText(
//                    this@ViewAllMetadataActivity,
//                    "Failed to load metadata: ${e.message}",
//                    Toast.LENGTH_LONG
//                ).show()
//            }
//        }
//    }
//
//    // ------------------ DELETE ------------------
//    private fun confirmDelete(metadataId: Int, position: Int) {
//        // Optional: show a confirmation dialog here
//        deleteMetadata(metadataId, position)
//    }
//
//    private fun deleteMetadata(metadataId: Int, position: Int) {
//        lifecycleScope.launch {
//            try {
//                val response = withContext(Dispatchers.IO) {
//
//                    RetrofitClient.api.deleteMetadata(
//                        id = metadataId,
//                        role = Editor_login_session.getRole(this@ViewAllMetadataActivity),
//                        userId = Editor_login_session.getUserId(this@ViewAllMetadataActivity)// Replace with actual user ID from session
//                    )
//
//
//                }
//
//
//                if (response.isSuccessful) {
//                    Toast.makeText(
//                        this@ViewAllMetadataActivity,
//                        "Metadata deleted successfully",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    adapter.removeAt(position)
//                } else {
//
//                    Toast.makeText(
//                        this@ViewAllMetadataActivity,
//                        "Failed to delete metadata: ${response.code()}",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    Log.e("DeleteMedtadata", "Failed to delete metadata: ${response.code()}")
//
//                }
//
//            } catch (e: HttpException) {
//                Toast.makeText(
//                    this@ViewAllMetadataActivity,
//                    "HTTP error: ${e.message}",
//                    Toast.LENGTH_SHORT
//                ).show()
//            } catch (ex: Exception) {
//                Toast.makeText(
//                    this@ViewAllMetadataActivity,
//                    "Error: ${ex.message}",
//                    Toast.LENGTH_SHORT
//                ).show()
//            }
//        }
//    }
//
//    // ------------------ EDIT / UPDATE ------------------
//    private fun openEditScreen(item: MovieMetadata, position: Int) {
//        val intent = Intent(this, EditMetadataActivity::class.java)
//        intent.putExtra("metadataId", item.id)
//        startActivityForResult(intent, EDIT_METADATA_REQUEST)
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        if (requestCode == EDIT_METADATA_REQUEST && resultCode == RESULT_OK && data != null) {
//            val updatedMetadata = data.getSerializableExtra("updatedMetadata") as? MovieMetadata
//            val position = data.getIntExtra("position", -1)
//            if (updatedMetadata != null && position >= 0) {
//                adapter.updateAt(position, updatedMetadata)
//            }
//        }
//    }
//
//    companion object {
//        const val EDIT_METADATA_REQUEST = 1001
//    }
//}
//
package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.MovieMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class ViewAllMetadataActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: FullMetadataAdapter
    private val metadataList = mutableListOf<MovieMetadata>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.view_all_metadata)

        recycler = findViewById(R.id.metadataRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        val movieId = intent.getIntExtra("movieId", 0)
        if (movieId == 0) {
            toast("Invalid movie id")
            finish()
            return
        }

        loadAllMetadata(movieId)
    }

    // ================= LOAD =================

    private fun loadAllMetadata(movieId: Int) {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getAllMetadata(movieId)
                }

                val role = Editor_login_session.getRole(this@ViewAllMetadataActivity)

                metadataList.clear()
                metadataList.addAll(list)

                adapter = FullMetadataAdapter(
                    role = role,
                    list = metadataList,
                    onDeleteClick = { item, pos -> confirmDelete(item.id, pos) },
                    onEditClick = { item, pos -> openEditScreen(item, pos) }
                )

                recycler.adapter = adapter

            } catch (e: Exception) {
                logErr("LOAD ERROR", e)
                toast("Failed to load metadata: ${e.localizedMessage}")
            }
        }
    }

    // ================= DELETE =================

    private fun confirmDelete(id: Int, position: Int) {
        // If you want dialog add here
        deleteMetadata(id, position)
    }

    private fun deleteMetadata(metadataId: Int, position: Int) {
        lifecycleScope.launch {
            try {
                val role = Editor_login_session.getRole(this@ViewAllMetadataActivity)
                val userId = Editor_login_session.getUserId(this@ViewAllMetadataActivity)

                Log.d("DELETE_DEBUG", "id=$metadataId role=$role userId=$userId")

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.deleteMetadata(
                        id = metadataId ,
                        role = role,
                        userId = userId   // ← important fix
                    )
                }

                if (response.isSuccessful) {
                    adapter.removeAt(position)
                    toast("Metadata deleted")
                } else {
                    val error = response.errorBody()?.string()
                    Log.e("DELETE_FAILED", error ?: "Unknown error")
                    toast("Delete failed: ${response.code()}")
                }

            } catch (e: HttpException) {
                logErr("HTTP DELETE", e)
                toast("Server error: ${e.code()}")

            } catch (e: Exception) {
                logErr("DELETE ERROR", e)
                toast("Error: ${e.localizedMessage}")
            }
        }
    }

    // ================= EDIT =================

    private fun openEditScreen(item: MovieMetadata, position: Int) {
        val intent = Intent(this, EditMetadataActivity::class.java).apply {
            putExtra("metadataId", item.id)
            putExtra("position", position)
        }
        startActivityForResult(intent, EDIT_METADATA_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == EDIT_METADATA_REQUEST &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            val updated = data.getSerializableExtra("updatedMetadata") as? MovieMetadata
            val position = data.getIntExtra("position", -1)

            if (updated != null && position >= 0) {
                adapter.updateAt(position, updated)
            }
        }
    }

    // ================= HELPERS =================

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun logErr(tag: String, e: Exception) =
        Log.e(tag, e.message ?: "Unknown error", e)

    companion object {
        const val EDIT_METADATA_REQUEST = 1001
    }
}