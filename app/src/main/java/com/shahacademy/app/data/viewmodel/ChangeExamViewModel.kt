package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChangeExamViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _data = MutableStateFlow<Resource<OnboardingDataResponse>>(Resource.Loading)
    val data: StateFlow<Resource<OnboardingDataResponse>> = _data

    var commissionId: Int? = null
    var postId: Int? = null
    var pendingPostId: Int? = null
    var showingPosts = false

    init {
        viewModelScope.launch {
            repository.getOnboardingData().collect { _data.value = it }
        }
    }
}
