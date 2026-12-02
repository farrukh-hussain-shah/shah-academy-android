package com.shahacademy.app.utils

import retrofit2.Response

suspend inline fun <T> safeApiCall(crossinline apiCall: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = apiCall()
        val body = response.body()
        when {
            response.isSuccessful && body != null -> Resource.Success(body)
            response.isSuccessful -> Resource.Error("Response body is null", response.code())
            else -> Resource.Error("HTTP ${response.code()}: ${response.message()}", response.code())
        }
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Unknown error")
    }
}
