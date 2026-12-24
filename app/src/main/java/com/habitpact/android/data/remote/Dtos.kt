package com.habitpact.android.data.remote

// Request and response bodies. Field names match the Spring Boot backend's JSON.

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class LoginRequest(
    val username: String,
    val password: String,
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val username: String,
)

data class CreatePactRequest(
    val partnerUsername: String,
    val habitName: String,
)

data class PactDto(
    val id: Long,
    val habitName: String,
    val partnerUsername: String,
    val streakCount: Int,
    val startDate: String,
    val checkedInToday: Boolean,
    val partnerCheckedInToday: Boolean,
)

data class ErrorResponse(
    val message: String? = null,
)
