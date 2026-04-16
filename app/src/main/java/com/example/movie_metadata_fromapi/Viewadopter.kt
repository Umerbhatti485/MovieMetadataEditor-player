package com.example.movie_metadata_fromapi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movie_metadata_fromapi.data.MustWatchscenes

class MetadataAdapter(private val list: List<MustWatchscenes>) :
    RecyclerView.Adapter<MetadataAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val time = v.findViewById<TextView>(R.id.timeTxt)
        val mute = v.findViewById<TextView>(R.id.muteTxt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.view_metadata, parent, false)
        return VH(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]

        holder.time.text = "From ${item.startTime} → ${item.endTime}"
        holder.mute.text = if (item.isMute == 1)
            "Muted Segment"
        else
            "Audio Allowed"
    }
}
