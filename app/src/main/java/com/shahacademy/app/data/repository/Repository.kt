package com.shahacademy.app.data.repository

import com.shahacademy.app.data.model.request.UpdateProfileRequest
import com.shahacademy.app.data.model.request.GoogleSignInRequest
import com.shahacademy.app.data.model.request.SendOtpRequest
import com.shahacademy.app.data.model.request.VerifyOtpRequest
import com.shahacademy.app.data.network.ApiService
import com.shahacademy.app.data.network.NetworkModule
import com.shahacademy.app.utils.Resource
import com.shahacademy.app.utils.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.Response

class Repository(private val api: ApiService = NetworkModule.api) {

    fun getOnboardingData() = call { api.getOnboardingData() }

    fun getHome() = call { api.getHome() }

    fun getLectures() = call { api.getLectures() }

    fun getProfile() = call { api.getProfile() }

    fun updateProfile(body: UpdateProfileRequest) = call { api.updateProfile(body) }

    fun getPastPapers(postId: Int) = call { api.getPastPapers(postId) }

    fun getPaperDetail(paperId: Int) = call { api.getPaperDetail(paperId) }

    fun getMcqTest(testId: Int) = call { api.getMcqTest(testId) }

    fun googleSignIn(idToken: String) = call { api.googleSignIn(GoogleSignInRequest(idToken)) }

    fun sendOtp(phone: String) = call { api.sendOtp(SendOtpRequest(phone)) }

    fun verifyOtp(phone: String, code: String) = call { api.verifyOtp(VerifyOtpRequest(phone, code)) }

    private fun <T> call(block: suspend () -> Response<T>): Flow<Resource<T>> = flow {
        emit(Resource.Loading)
        emit(safeApiCall { block() })
    }.flowOn(Dispatchers.IO)
}
