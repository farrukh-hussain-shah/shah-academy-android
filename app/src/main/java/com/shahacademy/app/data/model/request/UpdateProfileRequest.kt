package com.shahacademy.app.data.model.request

data class UpdateProfileRequest(
    val name: String,
    val email: String,
    val phone: String,
    val avatarUrl: String?,
    val gender: String,
    val dateOfBirth: String,
    val city: String,
    val commissionId: Int,
    val postId: Int,
    val targetExamYear: Int
)
