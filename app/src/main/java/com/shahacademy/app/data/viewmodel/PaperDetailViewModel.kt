package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.pastpapers.PaperDetailResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaperDetailViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _detail = MutableStateFlow<Resource<PaperDetailResponse>>(Resource.Loading)
    val detail: StateFlow<Resource<PaperDetailResponse>> = _detail

    val sessionIndex = MutableStateFlow(0)
    private var loadedId: Int? = null

    fun load(paperId: Int) {
        if (loadedId == paperId) return
        loadedId = paperId
        viewModelScope.launch {
            repository.getPaperDetail(paperId).collect { _detail.value = it }
        }
    }
}
