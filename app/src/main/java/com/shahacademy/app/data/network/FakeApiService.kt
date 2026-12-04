package com.shahacademy.app.data.network

import android.content.Context
import com.google.gson.Gson
import com.shahacademy.app.data.model.request.GoogleSignInRequest
import com.shahacademy.app.data.model.request.SendOtpRequest
import com.shahacademy.app.data.model.request.VerifyOtpRequest
import com.shahacademy.app.data.model.response.auth.AuthResponse
import com.shahacademy.app.data.model.response.auth.SendOtpResponse
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.model.response.lectures.LecturesResponse
import com.shahacademy.app.data.model.response.pastpapers.PastPapersResponse
import com.shahacademy.app.data.model.response.pastpapers.PaperDetailResponse
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeApiService(
    private val context: Context,
    private val gson: Gson = Gson()
) : ApiService {

    override suspend fun getOnboardingData(): Response<OnboardingDataResponse> {
        val json = context.assets.open("fake_api/onboarding.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, OnboardingDataResponse::class.java))
    }

    override suspend fun getLectures(): Response<LecturesResponse> {
        val json = context.assets.open("fake_api/lectures.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, LecturesResponse::class.java))
    }

    override suspend fun getHome(): Response<HomeResponse> {
        val json = context.assets.open("fake_api/home.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, HomeResponse::class.java))
    }

    override suspend fun getPastPapers(postId: Int): Response<PastPapersResponse> {
        val json = context.assets.open("fake_api/past_papers.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, PastPapersResponse::class.java))
    }

    override suspend fun getPaperDetail(paperId: Int): Response<PaperDetailResponse> {
        val json = context.assets.open("fake_api/paper_detail.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, PaperDetailResponse::class.java))
    }

    override suspend fun getMcqTest(testId: Int): Response<McqTestResponse> {
        val json = context.assets.open("fake_api/mcq_test.json").bufferedReader().use { it.readText() }
        return Response.success(gson.fromJson(json, McqTestResponse::class.java))
    }

    override suspend fun googleSignIn(body: GoogleSignInRequest): Response<AuthResponse> {
        delay(900)
        return Response.success(AuthResponse(token = "fake-token", isNewUser = true, name = "Ali Khan", email = "ali.khan@email.com"))
    }

    override suspend fun sendOtp(body: SendOtpRequest): Response<SendOtpResponse> {
        delay(700)
        return Response.success(SendOtpResponse(success = true, resendAfterSeconds = 45))
    }

    override suspend fun verifyOtp(body: VerifyOtpRequest): Response<AuthResponse> {
        delay(800)
        if (body.code == INVALID_CODE) {
            return Response.error(422, """{"message":"Invalid code"}""".toResponseBody("application/json".toMediaType()))
        }
        return Response.success(AuthResponse(token = "fake-token", isNewUser = false))
    }

    companion object {
        const val INVALID_CODE = "000000"
    }
}
