package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.lectures.LecturesResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CoursesViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _lectures = MutableStateFlow<Resource<LecturesResponse>>(Resource.Loading)
    val lectures: StateFlow<Resource<LecturesResponse>> = _lectures

    init {
        viewModelScope.launch {
            repository.getLectures().collect { _lectures.value = it }
        }
    }
}
