package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.repository.Repository
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: Repository = Repository()) : ViewModel() {

    private val _home = MutableStateFlow<Resource<HomeResponse>>(Resource.Loading)
    val home: StateFlow<Resource<HomeResponse>> = _home

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            repository.getHome().collect { _home.value = it }
        }
    }
}
