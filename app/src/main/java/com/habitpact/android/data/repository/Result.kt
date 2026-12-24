package com.habitpact.android.data.repository

import com.google.gson.Gson
import com.habitpact.android.data.remote.ErrorResponse
import retrofit2.HttpException
import java.io.IOException

/** Runs an API call and turns failures into a short message the UI can show. */
suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: HttpException) {
    val serverMessage = try {
        e.response()?.errorBody()?.string()?.let {
            Gson().fromJson(it, ErrorResponse::class.java)?.message
        }
    } catch (_: Exception) {
        null
    }
    val message = serverMessage ?: when (e.code()) {
        401, 403 -> "Your session has expired. Please sign in again."
        404 -> "Not found."
        else -> "Server error (${e.code()})."
    }
    Result.failure(ApiException(message, e.code()))
} catch (e: IOException) {
    Result.failure(ApiException("Can't reach the server. Is the backend running?", null))
}

class ApiException(message: String, val code: Int?) : Exception(message)
