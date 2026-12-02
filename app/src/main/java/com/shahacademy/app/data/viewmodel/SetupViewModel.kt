package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import com.shahacademy.app.data.model.response.onboarding.Post
import com.shahacademy.app.data.model.response.onboarding.ReferralSource
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SetupViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _data = MutableStateFlow<Resource<OnboardingDataResponse>>(Resource.Loading)
    val data: StateFlow<Resource<OnboardingDataResponse>> = _data

    val step = MutableStateFlow(1)
    val commission = MutableStateFlow<Commission?>(null)
    val post = MutableStateFlow<Post?>(null)
    val source = MutableStateFlow<ReferralSource?>(null)

    val canContinue = combine(step, commission, post, source) { s, c, p, r ->
        when (s) {
            1 -> c != null
            2 -> p != null
            else -> r != null
        }
    }

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            repository.getOnboardingData().collect { _data.value = it }
        }
    }

    fun selectCommission(item: Commission) {
        if (commission.value?.id != item.id) post.value = null
        commission.value = item
    }
}
