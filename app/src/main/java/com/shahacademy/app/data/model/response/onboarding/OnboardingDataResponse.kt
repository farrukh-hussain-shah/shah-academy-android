package com.shahacademy.app.data.model.response.onboarding

data class OnboardingDataResponse(
    val commissions: List<Commission>? = null,
    val referralSources: List<ReferralSource>? = null
)

data class Commission(
    val id: Int,
    val code: String,
    val name: String,
    val logo: String?,
    val posts: List<Post>? = null
)

data class Post(
    val id: Int,
    val title: String
)

data class ReferralSource(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String?
)
