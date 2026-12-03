package com.shahacademy.app.data.model.response.home

data class HomeResponse(
    val banners: List<HomeBanner>? = null,
    val subjects: List<Subject>? = null,
    val prepare: List<PrepareItem>? = null
)

data class HomeBanner(
    val id: String,
    val position: Int = 0,
    val title: String,
    val body: String,
    val cta: String,
    val image: String?
)

data class Subject(
    val id: Int,
    val code: String,
    val position: Int = 0,
    val name: String,
    val teacher: String,
    val image: String?
) {
    val badge: String get() = code.filter { it.isLetter() }.take(2).uppercase()
}

data class PrepareItem(
    val id: String,
    val type: String? = null,
    val position: Int = 0,
    val title: String,
    val subtitle: String,
    val icon: String?,
    val style: String? = null
)
