//
//
//package com.example.movie_metadata_fromapi
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//import com.example.movie_metadata_fromapi.data.MovieMetadata
//
//class FullMetadataAdapter(private val list: List<MovieMetadata>,private val onDeleteClick: (MovieMetadata,Int) -> Unit) :
//    RecyclerView.Adapter<FullMetadataAdapter.VH>() {
//
//    class VH(v: View) : RecyclerView.ViewHolder(v) {
//        val title: TextView = v.findViewById(R.id.titleTxt)
//        val time: TextView = v.findViewById(R.id.timeTxt)
//        val rating: TextView = v.findViewById(R.id.ratingTxt)
//        val watch: TextView = v.findViewById(R.id.watchTxt)
//        val abusive: TextView = v.findViewById(R.id.abusiveTxt)
//        val deletebtn: View = v.findViewById(R.id.deleteBtn)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_full_metadata, parent, false)
//        return VH(view)
//    }
//
//    override fun getItemCount() = list.size
//
//    override fun onBindViewHolder(holder: VH, position: Int) {
//        val item = list[position]
//
//        holder.title.text = item.movie.title ?: "No Title"
//        holder.time.text = "${item.startTime} → ${item.endTime}"
//        holder.rating.text = "MPA: ${item.mpaRating}"
//        holder.watch.text = if (item.mustWatch == 1) "Must Watch" else "Optional"
//        holder.abusive.text = "Abusive: ${item.abusiveRating}"
//        holder.deletebtn.setOnClickListener {
//            onDeleteClick(item,position)
//            // Handle delete button click
//        }
//    }
//    fun removeAt(position: Int) {
//        list.removeAt(position)
//        notifyItemRemoved(position)
//    }
//
//}
package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movie_metadata_fromapi.data.MovieMetadata

//class FullMetadataAdapter(
//    private val list: MutableList<MovieMetadata>,
//    private val onDeleteClick: (MovieMetadata, Int) -> Unit,
//    private val onEditClick: (MovieMetadata, Int) -> Unit       // NEW: Edit callback
//) : RecyclerView.Adapter<FullMetadataAdapter.VH>() {
//
//    class VH(v: View) : RecyclerView.ViewHolder(v) {
//        val title: TextView = v.findViewById(R.id.titleTxt)
//        val time: TextView = v.findViewById(R.id.timeTxt)
//        val rating: TextView = v.findViewById(R.id.ratingTxt)
//        val watch: TextView = v.findViewById(R.id.watchTxt)
//        val abusive: TextView = v.findViewById(R.id.abusiveTxt)
//        val deletebtn: View = v.findViewById(R.id.deleteBtn)
//        val editbtn: View = v.findViewById(R.id.editBtn)       // NEW
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_full_metadata, parent, false)
//        return VH(view)
//    }
//
//    override fun getItemCount() = list.size
//
//    override fun onBindViewHolder(holder: VH, position: Int) {
//        val item = list[position]
//
//        holder.title.text = item.movie.title ?: "No Title"
//        holder.time.text = "${item.startTime} → ${item.endTime}"
//        holder.rating.text = "MPA: ${item.mpaRating}"
//        holder.watch.text = if (item.mustWatch == 1) "Must Watch" else "Optional"
//        holder.abusive.text = "Abusive: ${item.abusiveRating}"
//
//        holder.deletebtn.setOnClickListener { onDeleteClick(item, position) }
//        holder.editbtn.setOnClickListener { onEditClick(item, position) }   // Call edit
//    }
//
//    fun removeAt(position: Int) {
//        list.removeAt(position)
//        notifyItemRemoved(position)
//    }
//
//    fun updateAt(position: Int, updatedItem: MovieMetadata) {
//        list[position] = updatedItem
//        notifyItemChanged(position)
//    }
//}
//
class FullMetadataAdapter(
    private val role : String,
    private val list: MutableList<MovieMetadata>,
    private val onDeleteClick: (MovieMetadata, Int) -> Unit,
    private val onEditClick: (MovieMetadata, Int) -> Unit
) : RecyclerView.Adapter<FullMetadataAdapter.VH>() {



    class VH(view: View) : RecyclerView.ViewHolder(view) {

        val title: TextView = view.findViewById(R.id.titleTxt)
        val file: TextView = view.findViewById(R.id.fileTxt)
        val duration: TextView = view.findViewById(R.id.durationTxt)
        val movieUser: TextView = view.findViewById(R.id.movieUserTxt)
        val movieDate: TextView = view.findViewById(R.id.movieDateTxt)

        val release: TextView = view.findViewById(R.id.releaseTxt)
        val genre: TextView = view.findViewById(R.id.genreTxt)
        val origin: TextView = view.findViewById(R.id.originTxt)

        val time: TextView = view.findViewById(R.id.timeTxt)
        val mpa: TextView = view.findViewById(R.id.mpaTxt)
        val watch: TextView = view.findViewById(R.id.watchTxt)
        val abusive: TextView = view.findViewById(R.id.abusiveTxt)
        val added: TextView = view.findViewById(R.id.addedTxt)
        val metaDate: TextView = view.findViewById(R.id.metaDateTxt)

        val deleteBtn: View = view.findViewById(R.id.deleteBtn)
        val editBtn: View = view.findViewById(R.id.editBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_full_metadata, parent, false)
        return VH(view)
    }

    override fun getItemCount() = list.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]
        val movie = item.movie
        val info = item.movieInfo

        // ---------- MOVIE ----------
        holder.title.text = "Title: ${movie.title}"
        holder.file.text = "Path: ${movie.filePath}"
        holder.duration.text = "Duration: ${movie.duration}"

        holder.movieUser.text = "Uploaded By: ${role}"
        holder.movieDate.text = "Movie Created: ${movie.dateCreated}"

        // ---------- MOVIE INFO ----------
        holder.release.text = "Release Year: --"
        holder.genre.text = "Genre: --"
        holder.origin.text = "Origin: --"

        // ---------- METADATA ----------
        holder.time.text = "Time: ${item.startTime} → ${item.endTime}"
        holder.mpa.text = "MPA Rating: ${item.mpaRating}"
        holder.watch.text =
            if (item.mustWatch == 1) "Must Watch Scene" else "Optional"
        holder.abusive.text = "Abusive Rating: ${item.abusiveRating}"
        holder.added.text = "Added By UserId: ${item.addedBy}"
        holder.metaDate.text = "Metadata Created: ${item.dateCreated}"

        // ---------- BUTTONS ----------
        holder.deleteBtn.setOnClickListener {
            onDeleteClick(item, position)
        }

        holder.editBtn.setOnClickListener {
            onEditClick(item, position)
        }
    }

    // remove item
    fun removeAt(position: Int) {
        list.removeAt(position)
        notifyItemRemoved(position)
    }

    // update item
    fun updateAt(position: Int, updatedItem: MovieMetadata) {
        list[position] = updatedItem
        notifyItemChanged(position)
    }
}
