package com.shahacademy.app.data.model.response.auth

data class AuthResponse(
    val token: String,
    val isNewUser: Boolean,
    val name: String? = null,
    val email: String? = null
)

data class SendOtpResponse(
    val success: Boolean,
    val resendAfterSeconds: Int = 45
)
