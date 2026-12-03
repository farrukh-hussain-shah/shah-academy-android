package com.shahacademy.app.data.network

import com.shahacademy.app.data.model.request.GoogleSignInRequest
import com.shahacademy.app.data.model.request.SendOtpRequest
import com.shahacademy.app.data.model.request.VerifyOtpRequest
import com.shahacademy.app.data.model.response.auth.AuthResponse
import com.shahacademy.app.data.model.response.auth.SendOtpResponse
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.model.response.home.HomeResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("onboarding")
    suspend fun getOnboardingData(): Response<OnboardingDataResponse>

    @GET("home")
    suspend fun getHome(): Response<HomeResponse>

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): Response<AuthResponse>

    @POST("auth/otp/send")
    suspend fun sendOtp(@Body body: SendOtpRequest): Response<SendOtpResponse>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): Response<AuthResponse>
}
