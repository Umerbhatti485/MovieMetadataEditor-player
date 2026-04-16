package com.example.movie_metadata_fromapi.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "http://192.168.8.102:5084/api/"
   // private const val BASE_URL = "http://192.168.0.128:5084/api/"

//    private val okHttpClient = OkHttpClient.Builder()
//        .connectTimeout(30, TimeUnit.SECONDS)   // connect timeout
//        .readTimeout(60, TimeUnit.SECONDS)      // server response timeout
//        .writeTimeout(60, TimeUnit.SECONDS)     // request sending timeout
//        .build()
//
//    private val retrofit = Retrofit.Builder()
//        .baseUrl(BASE_URL)
//        .client(okHttpClient)
//        .addConverterFactory(GsonConverterFactory.create())
//        .build().create(Apiservice::class.java)

    //val api: ApiService = retrofit.create(ApiService::class.java)




//    val api: Apiservice by lazy {
//        Retrofit.Builder()
//            .baseUrl(BASE_URL)
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//            .create(Apiservice::class.java)
//    }
private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)   // connecting to server
    .readTimeout(120, TimeUnit.SECONDS)     // waiting for server response
    .writeTimeout(120, TimeUnit.SECONDS)    // sending request
    .build()

    val api: Apiservice by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Apiservice::class.java)
    }
}
