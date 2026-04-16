package com.example.movie_metadata_fromapi.api

import com.example.movie_metadata_fromapi.data.CreateMetadataRequest
import com.example.movie_metadata_fromapi.data.FilterFields
import com.example.movie_metadata_fromapi.data.LoginRequest
import com.example.movie_metadata_fromapi.data.LoginResponse
import com.example.movie_metadata_fromapi.data.MovieMetadata
import com.example.movie_metadata_fromapi.data.MovieMetadataResponse
import com.example.movie_metadata_fromapi.data.MovieResponse
import com.example.movie_metadata_fromapi.data.Movies_data
import com.example.movie_metadata_fromapi.data.MustWatchscenes
import com.example.movie_metadata_fromapi.data.RegisterRequest
import com.example.movie_metadata_fromapi.data.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface Apiservice{
    // for all movies load
    @GET("Movies")
    suspend fun getallmovies():List<Movies_data>
    // for assigned movies load

    @GET("Movies/User/{userId}")
    suspend fun getmoviesbyeditorid(@Path("userId") userId: Int): List<Movies_data>


    //    @GET("api/MovieMetadatas/movie/{movieId}")
//    suspend fun getMustWatchScenes(
//        @Path("movieId") movieId: Int
//    ):List<MustWatchscenes>
    // for must watch
@GET("MovieMetadatas/movie/{movieId}")
suspend fun getMustWatchScenes(
    @Path("movieId") movieId: Int,
    @Query("mustwatch") mustWatch: Int
): List<MustWatchscenes>

@GET("MovieMetadatas/movie/{id}")
suspend fun getMovieMetadata(
    @Path("id") id: Int
): List<MustWatchscenes>


@GET("MovieMetadatas/metadata/{movieId}")
suspend fun getAllMetadata(
    @Path("movieId") movieId: Int
): List<MovieMetadata>


// for Login Editor
@POST("Auth/Login")
suspend fun loginUser(
    @Body request: LoginRequest
):LoginResponse
//for register editor

   @POST("Auth/Register")
   suspend fun registerUser(
       @Body request: RegisterRequest
    ): RegisterResponse
//
//    @POST("MovieMetadatas")
//    suspend fun postMovieMetadata(
//        @Body body: CreateMetadataRequest,
//        @Header("X-User-Role") role: String,
//        @Header("X-User-Id") userId: String
//    ): MovieMetadataResponse

    @POST("MovieMetadatas")
    suspend fun postMovieMetadata(
        @Body body: CreateMetadataRequest,
        @Header("X-User-Role") role: String?,
        @Header("X-User-Id") userId: String?
    ): Response<MovieMetadataResponse>
////
//    @DELETE("MovieMetadatas/{id}")
//    suspend fun deleteMetadata(
//        @Path("id") id: Int,
//        @Header("X-User-Role") role: String,
//        @Header("X-User-Id") userId: String): Response<Unit>
@DELETE("MovieMetadatas/{id}")
suspend fun deleteMetadata(
    @Query("id") id: Int,
    @Query("role") role: String,
    @Query("userId") userId: Int
): Response<Unit>
//@DELETE("MovieMetadata/{id}")
//suspend fun deleteMetadata(
//    @Path("id") id: Int,
//    @Header("X-User-Role") role: String,
//    @Header("X-User-Id") userId: String
//): Response<Unit>
    @PUT("MovieMetadatas/{id}")
    suspend fun updateMetadata(
        @Path("id") id: Int,
        @Body metadata: MovieMetadata,
        @Header("X-User-Role") role: String,
        @Header("X-User-Id") userId: String
    ): Response<Unit>

    @POST("MovieMetadatas/AdvanceFilter")
    suspend fun advanceFilter(@Body filter: FilterFields): List<MovieResponse>







}