package com.shahacademy.app.data.model.response.home

data class HomeResponse(
    val banners: List<HomeBanner>? = null,
    val subjects: List<Subject>? = null,
    val prepare: List<PrepareItem>? = null
)

data class HomeBanner(
    val id: String,
    val title: String,
    val body: String,
    val cta: String,
    val image: String?
)

data class Subject(
    val id: Int,
    val name: String,
    val code: String,
    val teacher: String,
    val image: String?
)

data class PrepareItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String?,
    val style: String? = null
)
