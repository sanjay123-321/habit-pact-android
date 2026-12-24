package com.habitpact.android.data.repository

import com.habitpact.android.data.remote.CreatePactRequest
import com.habitpact.android.data.remote.HabitPactApi
import com.habitpact.android.data.remote.PactDto

class PactRepository(private val api: HabitPactApi) {

    suspend fun getMyPacts(): Result<List<PactDto>> = safeCall { api.getMyPacts() }

    suspend fun createPact(partnerUsername: String, habitName: String): Result<PactDto> =
        safeCall { api.createPact(CreatePactRequest(partnerUsername.trim(), habitName.trim())) }

    suspend fun checkIn(pactId: Long): Result<PactDto> = safeCall { api.checkIn(pactId) }
}
