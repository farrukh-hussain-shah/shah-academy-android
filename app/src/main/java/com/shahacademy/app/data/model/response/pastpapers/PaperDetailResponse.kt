package com.shahacademy.app.data.model.response.pastpapers

data class PaperDetailResponse(
    val id: Int,
    val year: Int,
    val commissionCode: String,
    val postTitle: String,
    val title: String,
    val subtitle: String,
    val sessions: List<PaperSession>? = null,
    val subjects: List<PaperSubject>? = null
)

data class PaperSession(
    val id: String,
    val position: Int = 0,
    val name: String,
    val icon: String?,
    val videoUrl: String?,
    val durationSeconds: Int = 0,
    val about: String,
    val pdfUrl: String?,
    val mockTestId: Int? = null
)

data class PaperSubject(
    val code: String,
    val position: Int = 0,
    val name: String
)
