package com.example.movie_metadata_fromapi.data

data class CreateMetadataRequest(
    val movieId:Int,
    val startTime:String,
    val endTime:String,
    val dateCreated:String,
    val mpaRating:Int,
    val mustWatch:Int,
    val abusiveRating:Int,
    val eventName:String?,
    val locationName:String?,
    val people:List<String>?,
    val addedBy: Int
)
//data class MovieMetadataResponse(
//    val success: Boolean,
//    val id: Int,
//    val movieId: Int,
//    val startTime: String,
//    val endTime: String
//)
data class MovieMetadataResponse(
    val id: Int,
    val movieId: Int,
    val startTime: String,
    val endTime: String,
    val dateCreated: String,
    val mpaRating: Int,
    val mustWatch: Int,
    val abusiveRating: Int,
    val addedBy: Int?
)

