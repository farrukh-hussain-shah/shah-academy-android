package com.shahacademy.app.data.model.request

data class GoogleSignInRequest(val idToken: String)

data class SendOtpRequest(val phone: String)

data class VerifyOtpRequest(val phone: String, val code: String)
