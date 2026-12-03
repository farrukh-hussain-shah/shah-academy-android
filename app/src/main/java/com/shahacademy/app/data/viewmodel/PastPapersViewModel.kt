package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.pastpapers.PastPapersResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.AppPrefs
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PastPapersViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _papers = MutableStateFlow<Resource<PastPapersResponse>>(Resource.Loading)
    val papers: StateFlow<Resource<PastPapersResponse>> = _papers

    val selectedYear = MutableStateFlow<Int?>(null)
    val query = MutableStateFlow("")

    init {
        viewModelScope.launch {
            repository.getPastPapers(AppPrefs.postId).collect { _papers.value = it }
        }
    }
}
