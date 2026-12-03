package com.shahacademy.app.data.network

import com.shahacademy.app.data.model.request.GoogleSignInRequest
import com.shahacademy.app.data.model.request.SendOtpRequest
import com.shahacademy.app.data.model.request.VerifyOtpRequest
import com.shahacademy.app.data.model.response.auth.AuthResponse
import com.shahacademy.app.data.model.response.auth.SendOtpResponse
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.model.response.pastpapers.PastPapersResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @GET("onboarding")
    suspend fun getOnboardingData(): Response<OnboardingDataResponse>

    @GET("home")
    suspend fun getHome(): Response<HomeResponse>

    @GET("past-papers")
    suspend fun getPastPapers(@Query("postId") postId: Int): Response<PastPapersResponse>

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): Response<AuthResponse>

    @POST("auth/otp/send")
    suspend fun sendOtp(@Body body: SendOtpRequest): Response<SendOtpResponse>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): Response<AuthResponse>
}
