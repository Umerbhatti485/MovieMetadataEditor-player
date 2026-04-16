package com.example.movie_metadata_fromapi.data

data class Movies_data( val id: Int,
                        val title: String?,
                        val filePath: String?,
                        val dateCreated: String?,
                        val duration: String?)
data class MovieInfo(
    val event: String?,
    val location: String?,
    val people: List<String>?
)
//
//data class MovieMetadata(
//    val id: Int,
//    val movieId: Int,
//    val startTime: String,
//    val endTime: String,
//    val dateCreated: String?,
//    val mpaRating: Int,
//    val mustWatch: Int,
//    val abusiveRating: Int,
//    val movie: Movie,
//    val movieInfo: MovieInfo? = null
//)
//
//
//    data class Movie(
//        val id: Int,
//        val title: String?,
//        val filePath: String?,
//        val dateCreated: String?,
//        val duration: String?,
//        val userId: Int
//    )

data class MovieMetadata(
    val id: Int,
    val movieId: Int,
    val startTime: String,
    val endTime: String,
    val dateCreated: String?,
    val mpaRating: Int,
    val mustWatch: Int,
    val abusiveRating: Int,
    val movie: Movie,
    val movieInfo: MovieInfo? = null,
    val addedBy: Int,



    ) : java.io.Serializable {
}

data class Movie(
    val id: Int,
    val title: String?,
    val filePath: String?,
    val dateCreated: String?,
    val duration: String?,
    val userId: Int
) : java.io.Serializable

data class FilterFields(
    val events: List<String> = emptyList(),
    val locations: List<String> = emptyList(),
    val people: List<String> = emptyList(),
    val startDate: String? = null,
    val endDate: String? = null,
    val level: Int = 0,
    val mpaRating: Int = 0
): java.io.Serializable

// --- Response classes ---
data class MovieResponse(
    val metadata: Metadata,
    val relations: Relations,
    val duration: Int,
    val movie: Movie
): java.io.Serializable

data class Metadata(val id: Int, val movieId: Int, val startTime: String, val endTime: String): java.io.Serializable
data class Relations(val event: Event?, val people: List<Person>?, val location: Location?): java.io.Serializable
data class Event(val id: Int, val name: String): java.io.Serializable
data class Person(val id: Int, val name: String): java.io.Serializable
data class Location(val id: Int, val name: String): java.io.Serializable



