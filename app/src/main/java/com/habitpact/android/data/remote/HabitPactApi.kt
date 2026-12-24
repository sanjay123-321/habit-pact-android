package com.habitpact.android.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface HabitPactApi {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("pacts")
    suspend fun getMyPacts(): List<PactDto>

    @POST("pacts")
    suspend fun createPact(@Body body: CreatePactRequest): PactDto

    @POST("pacts/{id}/checkin")
    suspend fun checkIn(@Path("id") pactId: Long): PactDto
}
