package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.request.UpdateProfileRequest
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.data.model.response.profile.UserProfileResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _profile = MutableStateFlow<Resource<UserProfileResponse>>(Resource.Loading)
    val profile: StateFlow<Resource<UserProfileResponse>> = _profile

    private val _commissions = MutableStateFlow<List<Commission>>(emptyList())
    val commissions: StateFlow<List<Commission>> = _commissions

    var draft: ProfileDraft? = null

    fun load(withCommissions: Boolean = false) {
        viewModelScope.launch {
            repository.getProfile().collect { _profile.value = it }
        }
        if (withCommissions && _commissions.value.isEmpty()) {
            viewModelScope.launch {
                repository.getOnboardingData().collect { res ->
                    if (res is Resource.Success) _commissions.value = res.data.commissions.orEmpty()
                }
            }
        }
    }

    fun save(body: UpdateProfileRequest) = repository.updateProfile(body)
}

data class ProfileDraft(
    var name: String,
    var email: String,
    var phone: String,
    var avatarUrl: String?,
    var gender: String,
    var dateOfBirth: String,
    var city: String,
    var commissionId: Int,
    var postId: Int,
    var targetExamYear: Int
)
