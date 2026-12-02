package com.shahacademy.app.data.viewmodel

import androidx.lifecycle.ViewModel
import com.shahacademy.app.data.repository.Repository

class AuthViewModel(private val repository: Repository = Repository()) : ViewModel() {

    var phone: String = ""

    fun googleSignIn(idToken: String) = repository.googleSignIn(idToken)

    fun sendOtp(phone: String) = repository.sendOtp(phone)

    fun verifyOtp(code: String) = repository.verifyOtp(phone, code)
}
