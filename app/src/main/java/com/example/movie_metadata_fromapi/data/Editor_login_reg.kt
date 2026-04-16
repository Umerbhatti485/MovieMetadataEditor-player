package com.example.movie_metadata_fromapi.data
data class RegisterRequest(
    val userName: String,
    val userPassword: String,
    val userRole: String
)
data class LoginRequest(
    val username: String,
    val password: String,
    val userRole: String
)
data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val username: String,
    val role: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val username: String,
    val role: String,
    val userId: Int
)

