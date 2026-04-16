package com.example.movie_metadata_fromapi
//
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.Toast
import com.bumptech.glide.Glide

class MovieGalleryAdopter(
    private val context: Context,
    private var thumbnails: MutableList<String>,
    private var userId: Int,
    private var role: String
) : BaseAdapter() {

    private val movieIdMap = HashMap<String, Int>()

    override fun getCount() = thumbnails.size
    override fun getItem(position: Int) = thumbnails[position]
    override fun getItemId(position: Int) = position.toLong()

    fun updateList(newList: MutableList<String>) {
        thumbnails = newList
        notifyDataSetChanged()
    }

    fun setMovieId(url: String, id: Int) {
        movieIdMap[url] = id
    }

    fun updateUser(id: Int, r: String) {
        userId = id
        role = r
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.thumbnailview, parent, false)

        val thumb = view.findViewById<ImageView>(R.id.Movie_Thumbnail)
        val play = view.findViewById<ImageView>(R.id.Play_ICON)

        val url = thumbnails[position]

        Glide.with(context)
            .load(url)
            .placeholder(R.drawable.loading)
            .error(R.drawable.error)
            .centerCrop()
            .into(thumb)

        play.setOnClickListener {

            val movieId = movieIdMap[url] ?: -1

            // ---------- NOT LOGGED IN ----------
            if (userId == -1) {
                val intent = Intent(context, MoviePlayerActivity::class.java)
                intent.putExtra("videoUrl", url)
                context.startActivity(intent)
                return@setOnClickListener
            }

            // ---------- LOGGED IN (USER OR EDITOR) ----------
            val dialogView = LayoutInflater.from(context)
                .inflate(R.layout.popup, null)

            val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
                .setView(dialogView)
                .create()

            // WATCH
            dialogView.findViewById<View>(R.id.btnWatch).setOnClickListener {
                context.startActivity(
                    Intent(context, MoviePlayerActivity::class.java)
                        .putExtra("videoUrl", url)
                        .putExtra("movieId", movieId)
                )
                dialog.dismiss()
            }

            // ADD METADATA (editor only)
//            dialogView.findViewById<View>(R.id.btnMetadata).setOnClickListener {
//
//                if (!role.equals("editor", true)) {
//                    Toast.makeText(context,"Only editor allowed",Toast.LENGTH_SHORT).show()
//                    return@setOnClickListener
//                }
//
//                context.startActivity(
//                    Intent(context, AddMetadataActivity::class.java)
//                        .putExtra("movieId", movieId)
//                )
//                dialog.dismiss()
//            }
            // ADD METADATA (user + editor allowed)
            dialogView.findViewById<View>(R.id.btnMetadata).setOnClickListener {

                context.startActivity(
                    Intent(context, AddMetadataActivity::class.java)
                        .putExtra("movieId", movieId)
                        .putExtra("videoUrl", url) // optional if player preview needed
                )

                dialog.dismiss()
            }

            // VIEW FILTERED METADATA
            dialogView.findViewById<View>(R.id.btnView).setOnClickListener {
                context.startActivity(
                    Intent(context, ViewActivity::class.java)
                        .putExtra("movieId", movieId)
                )
                dialog.dismiss()
            }

            // VIEW ALL METADATA
            dialogView.findViewById<View>(R.id.btnViewfullmetadata).setOnClickListener {
                context.startActivity(
                    Intent(context, ViewAllMetadataActivity::class.java)
                        .putExtra("movieId", movieId)
                )
                dialog.dismiss()
            }

            dialogView.findViewById<View>(R.id.btnCancel)
                .setOnClickListener { dialog.dismiss() }

            dialog.show()
        }

        return view
    }
}
//class MovieGalleryAdopter(
//    private val context: Context,
//    private var thumbnails: MutableList<String>,
//    private var isEditorLoggedIn: Boolean,
//    private var userRole:String
//
//) : BaseAdapter() {
//
//    // store movieId against url
//    private val movieIdMap = HashMap<String, Int>()
//
//    override fun getCount(): Int = thumbnails.size
//
//    override fun getItem(position: Int): Any = thumbnails[position]
//
//    override fun getItemId(position: Int): Long = position.toLong()
//
//    fun updateList(newList: MutableList<String>) {
//        thumbnails = newList
//        notifyDataSetChanged()
//    }
//
//    fun setMovieId(url: String, id: Int) {
//        movieIdMap[url] = id
//    }
//    fun updateLoginState(isLoggedIn: Boolean) {
//        this.isEditorLoggedIn = isLoggedIn
//    }
//
//
//    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
//
//        val view: View
//        val holder: ViewHolder
//
//        if (convertView == null) {
//            view = LayoutInflater.from(context)
//                .inflate(R.layout.thumbnailview, parent, false)
//
//            holder = ViewHolder()
//            holder.thumbnail = view.findViewById(R.id.Movie_Thumbnail)
//            holder.playIcon = view.findViewById(R.id.Play_ICON)
//
//
//
//            view.tag = holder
//        } else {
//            view = convertView
//            holder = view.tag as ViewHolder
//        }
//
//        val url = thumbnails[position]
//
//        // load thumbnail
//        Glide.with(context)
//            .load(url)
//            .placeholder(R.drawable.loading)
//            .error(R.drawable.error)
//            .centerCrop()
//            .into(holder.thumbnail!!)
//
//        // 👉 PLAY ICON CLICK
////        holder.playIcon?.setOnClickListener {
////
////            val movieId = movieIdMap[url] ?: -1
////
////            if (isEditorLoggedIn) {
////
////                val options = arrayOf("Add Metadata", "Watch", "View Metadata")
////
////                val builder = androidx.appcompat.app.AlertDialog.Builder(context)
////                builder.setTitle("Choose Option")
////
////                builder.setItems(options) { _, which ->
////
////                    when (which) {
////
////                        0 -> {  // Add Metadata
//////                            val intent = Intent(context, AddMetadataActivity::class.java)
//////                            intent.putExtra("movieId", movieId)
//////                            context.startActivity(intent)
////                            Toast.makeText(context, "Feature not available", Toast.LENGTH_SHORT)
////                                .show()
////                        }
////
////                        1 -> {  // Watch
////                            val intent = Intent(context, MoviePlayerActivity::class.java)
////                            intent.putExtra("videoUrl", url)
////                            intent.putExtra("movieId", movieId)
////                            context.startActivity(intent)
////                        }
////
////                        2 -> {  // View Metadata
//////                            val intent = Intent(context, ViewMetadataActivity::class.java)
//////                            intent.putExtra("movieId", movieId)
//////                            context.startActivity(intent)
////                            Toast.makeText(context, "Feature not available", Toast.LENGTH_SHORT)
////                                .show()
////                        }
////                    }
////                }
////
////                builder.show()
////
////            } else {
////
////                // Not logged in → Directly play
////                val intent = Intent(context, MoviePlayerActivity::class.java)
////                intent.putExtra("videoUrl", url)
////                context.startActivity(intent)
////            }
////        }
//
////
////        holder.playIcon?.setOnClickListener {
////
////            val intent = Intent(context, MoviePlayerActivity::class.java)
////            intent.putExtra("videoUrl", url)
////
////            // send movieId if exists
////            movieIdMap[url]?.let {
////                intent.putExtra("movieId", it)
////            }
////
////            context.startActivity(intent)
////        }
//        holder.playIcon?.setOnClickListener {
//
//            val movieId = movieIdMap[url] ?: -1
//
//            // NORMAL USER → DIRECT PLAY
//            if (!isEditorLoggedIn) {
//                val intent = Intent(context, MoviePlayerActivity::class.java)
//                intent.putExtra("videoUrl", url)
//                context.startActivity(intent)
//                return@setOnClickListener
//            }
//
//            // EDITOR → SHOW POPUP
//            val dialogView = LayoutInflater.from(context)
//                .inflate(R.layout.popup, null)
//
//            val dialog = androidx.appcompat.app.AlertDialog.Builder(context)
//                .setView(dialogView)
//                .setCancelable(true)
//                .create()
//
//            val watchBtn = dialogView.findViewById<View>(R.id.btnWatch)
//            val addBtn = dialogView.findViewById<View>(R.id.btnMetadata)
//            val viewBtn = dialogView.findViewById<View>(R.id.btnView)
//            val viewfullBtn = dialogView.findViewById<View>(R.id.btnViewfullmetadata)
//            val cancelBtn = dialogView.findViewById<View>(R.id.btnCancel)
//
//            // WATCH MOVIE
//            watchBtn.setOnClickListener {
//                val intent = Intent(context, MoviePlayerActivity::class.java)
//                intent.putExtra("videoUrl", url)
//                intent.putExtra("movieId", movieId)
//                context.startActivity(intent)
//                dialog.dismiss()
//            }
//
//            // ADD METADATA
//            addBtn.setOnClickListener {
//               val intent = Intent(context, AddMetadataActivity::class.java)
//                intent.putExtra("movieId", movieId)
//              context.startActivity(intent)
//                Toast.makeText(context, "Feature not available", Toast.LENGTH_SHORT).show()
//                dialog.dismiss()
//            }
//
//            // VIEW METADATA
//            viewBtn.setOnClickListener {
//                val intent = Intent(context, ViewActivity::class.java)
//                intent.putExtra("movieId", movieId)
//               context.startActivity(intent)
//                Toast.makeText(context, "Metadata according to must watch", Toast.LENGTH_SHORT).show()
//                dialog.dismiss()
//            }
//            viewfullBtn.setOnClickListener{
//                val intent = Intent(context, ViewAllMetadataActivity::class.java)
//                intent.putExtra("movieId", movieId)
//                context.startActivity(intent)
//                Toast.makeText(context, "Metadata according to all", Toast.LENGTH_SHORT).show()
//                dialog.dismiss()
//
//            }
//
//
//            cancelBtn.setOnClickListener {
//                dialog.dismiss()
//            }
//
//            dialog.show()
//        }
//
//
//        return view
//
//    }
//
//    private class ViewHolder {
//        var thumbnail: ImageView? = null
//        var playIcon: ImageView? = null
//
//    }
//
//}

//////////////////////
//
////class MovieGalleryAdopter(
////    private val context: Context,
////    private var thumbnails: MutableList<String>
////) : BaseAdapter() {
////
////    // Optional: Store movie IDs if needed for navigation
////    private val movieIds = mutableMapOf<String, Int>()
////
////    override fun getCount(): Int = thumbnails.size
////
////    override fun getItem(position: Int): Any = thumbnails[position]
////
////    override fun getItemId(position: Int): Long = position.toLong()
////
////    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
////        val view = convertView ?: LayoutInflater.from(context)
////            .inflate(R.layout.thumbnailview, parent, false)
////
////        val thumbnailImage = view.findViewById<ImageView>(R.id.Movie_Thumbnail)
////        val playIcon = view.findViewById<ImageView>(R.id.Play_ICON)
////
////        val url = thumbnails[position]
////
////        // Load thumbnail using Glide
////        Glide.with(context)
////            .load(url)
////            .placeholder(R.drawable.loading)
////            .error(R.drawable.error)
////            .into(thumbnailImage)
////
////        // Click listener for the thumbnail or play icon
////        view.setOnClickListener {
////            navigateToPlayer(url)
////        }
////
////        playIcon.setOnClickListener {
////            navigateToPlayer(url)
////        }
////
////        return view
////    }
////
////    // Update the list dynamically
////    fun updateList(newThumbnails: MutableList<String>) {
////        thumbnails.clear()
////        thumbnails.addAll(newThumbnails)
////        notifyDataSetChanged()
////    }
////
////    // Optionally associate movie ID with URL
////    fun setMovieId(url: String, id: Int) {
////        movieIds[url] = id
////    }
////
////    private fun navigateToPlayer(url: String) {
////        val intent = Intent(context, MoviePlayerActivity::class.java)
////        intent.putExtra("video_url", url)
////
////        // Optional: pass movie ID if needed
////        movieIds[url]?.let {
////            intent.putExtra("movie_id", it)
////        }
////
////        context.startActivity(intent)
////    }
////}
////
////
//
//
//import android.content.Context
//import android.content.Intent
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.BaseAdapter
//import android.widget.ImageView
//import android.widget.Toast
//import com.bumptech.glide.Glide
//
//class MovieGalleryAdopter(
//    private val context: Context,
//    private var thumbnails: MutableList<String>,
//    private var loginEditorId: Int = -1
//) : BaseAdapter() {
//
//    // store movieId against url
//    private val movieIdMap = HashMap<String, Int>()
//
//    override fun getCount(): Int = thumbnails.size
//
//    override fun getItem(position: Int): Any = thumbnails[position]
//
//    override fun getItemId(position: Int): Long = position.toLong()
//
//    fun updateList(newList: MutableList<String>) {
//        thumbnails = newList
//        notifyDataSetChanged()
//    }
//
//    fun setMovieId(url: String, id: Int) {
//        movieIdMap[url] = id
//    }
//
//    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
//
//        val view: View
//        val holder: ViewHolder
//
//        if (convertView == null) {
//            view = LayoutInflater.from(context)
//                .inflate(R.layout.thumbnailview, parent, false)
//
//            holder = ViewHolder()
//            holder.thumbnail = view.findViewById(R.id.Movie_Thumbnail)
//            holder.playIcon = view.findViewById(R.id.Play_ICON)
//            holder.infoicon = view.findViewById(R.id.info)
//
//
//            view.tag = holder
//        } else {
//            view = convertView
//            holder = view.tag as ViewHolder
//        }
//
//        val url = thumbnails[position]
//
//        // load thumbnail
//        Glide.with(context)
//            .load(url)
//            .placeholder(R.drawable.loading)
//            .error(R.drawable.error)
//            .centerCrop()
//            .into(holder.thumbnail!!)
//
//        // 👉 PLAY ICON CLICK
//        holder.playIcon?.setOnClickListener {
//
//            val intent = Intent(context, MoviePlayerActivity::class.java)
//            intent.putExtra("videoUrl", url)
//
//            // send movieId if exists
//            movieIdMap[url]?.let {
//                intent.putExtra("movieId", it)
//            }
//
//            context.startActivity(intent)
//        }
//
//
//
//        return view
//        // get local reference to info icon
//        val infoIcon = holder.infoicon
//
//// disable/enable based on login state
//        infoIcon?.isEnabled = loginEditorId != -1
//        infoIcon?.alpha = if (loginEditorId != -1) 1.0f else 0.5f
//
//// click listener
//        infoIcon?.setOnClickListener {
//            if (loginEditorId == -1) {
//                Toast.makeText(context, "Please login to access this feature", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val popup = androidx.appcompat.widget.PopupMenu(context, infoIcon)
//            popup.menu.add("Add Metadata")
//            popup.menu.add("View Metadata")
//
//            popup.setOnMenuItemClickListener { item ->
//                val movieId = movieIdMap[url] ?: return@setOnMenuItemClickListener false
//
//                when(item.title) {
//                    "Add Metadata" -> {
////                        val intent = Intent(context, MetadataActivity::class.java)
////                        intent.putExtra("movieId", movieId)
////                        context.startActivity(intent)
//                        Toast.makeText(context, "Feature not available", Toast.LENGTH_SHORT).show()
//                    }
//                    "View Metadata" -> {
////                        val intent = Intent(context, ViewMetadataActivity::class.java)
////                        intent.putExtra("movieId", movieId)
////                        context.startActivity(intent)
//                        Toast.makeText(context, "Feature not available", Toast.LENGTH_SHORT).show()
//                    }
//                }
//                true
//            }
//            popup.show()
//        }
//
//
//    }
//
//
//    private class ViewHolder {
//        var thumbnail: ImageView? = null
//        var playIcon: ImageView? = null
//        var infoicon: ImageView? = null
//    }
//
//}
//
