package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuizViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _test = MutableStateFlow<Resource<McqTestResponse>>(Resource.Loading)
    val test: StateFlow<Resource<McqTestResponse>> = _test

    var index = 0
    var selectedKey: String? = null
    var checked = false
    private var loaded = false

    fun load(testId: Int) {
        if (loaded) return
        loaded = true
        viewModelScope.launch {
            repository.getMcqTest(testId).collect { _test.value = it }
        }
    }
}
