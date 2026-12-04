package com.shahacademy.app.data.model.response.profile

data class UserProfileResponse(
    val id: Int = 0,
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val avatarUrl: String? = null,
    val gender: String? = null,
    val dateOfBirth: String? = null,
    val city: String? = null,
    val commissionId: Int? = null,
    val commissionCode: String? = null,
    val postId: Int? = null,
    val postTitle: String? = null,
    val targetExamYear: Int? = null,
    val isPremium: Boolean = false,
    val options: ProfileOptions? = null
) {
    val initials: String
        get() = name.orEmpty().trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

data class ProfileOptions(
    val genders: List<String>? = null,
    val cities: List<String>? = null,
    val targetExamYears: List<Int>? = null
)
