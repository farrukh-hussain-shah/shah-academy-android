package com.shahacademy.app.data.network

import com.shahacademy.app.BuildConfig
import com.shahacademy.app.utils.AppPrefs
import okhttp3.Interceptor
import okhttp3.Response

class HeaderInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder().header("Accept", "application/json")
        if (BuildConfig.API_KEY.isNotBlank()) builder.header("X-Api-Key", BuildConfig.API_KEY)
        AppPrefs.authToken.takeIf { it.isNotBlank() }?.let { builder.header("Authorization", "Bearer $it") }
        return chain.proceed(builder.build())
    }
}
