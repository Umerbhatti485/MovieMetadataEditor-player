//package com.example.movie_metadata_fromapi.data
//
//data class MustWatchscenes(
//    val StartTime:Long,
//    val EndTime:Long
//)

package com.example.movie_metadata_fromapi.data

import com.google.gson.annotations.SerializedName

data class MustWatchscenes(
    @SerializedName("startTime")
    val startTime: String,

    @SerializedName("endTime")
    val endTime: String,

    @SerializedName("isMute")
    val isMute: Int
)


