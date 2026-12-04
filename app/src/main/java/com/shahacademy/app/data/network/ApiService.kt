package com.shahacademy.app.data.network

import com.shahacademy.app.data.model.request.GoogleSignInRequest
import com.shahacademy.app.data.model.request.SendOtpRequest
import com.shahacademy.app.data.model.request.VerifyOtpRequest
import com.shahacademy.app.data.model.request.UpdateProfileRequest
import com.shahacademy.app.data.model.response.auth.AuthResponse
import com.shahacademy.app.data.model.response.auth.SendOtpResponse
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.model.response.lectures.LecturesResponse
import com.shahacademy.app.data.model.response.pastpapers.PastPapersResponse
import com.shahacademy.app.data.model.response.pastpapers.PaperDetailResponse
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import com.shahacademy.app.data.model.response.profile.UserProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("onboarding")
    suspend fun getOnboardingData(): Response<OnboardingDataResponse>

    @GET("home")
    suspend fun getHome(): Response<HomeResponse>

    @GET("me")
    suspend fun getProfile(): Response<UserProfileResponse>

    @PUT("me")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<UserProfileResponse>

    @GET("lectures")
    suspend fun getLectures(): Response<LecturesResponse>

    @GET("past-papers")
    suspend fun getPastPapers(@Query("postId") postId: Int): Response<PastPapersResponse>

    @GET("past-papers/{paperId}")
    suspend fun getPaperDetail(@Path("paperId") paperId: Int): Response<PaperDetailResponse>

    @GET("mcq-tests/{testId}")
    suspend fun getMcqTest(@Path("testId") testId: Int): Response<McqTestResponse>

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): Response<AuthResponse>

    @POST("auth/otp/send")
    suspend fun sendOtp(@Body body: SendOtpRequest): Response<SendOtpResponse>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): Response<AuthResponse>
}
