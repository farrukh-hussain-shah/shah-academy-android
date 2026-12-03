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
    val style: String? = null,
    val pastPapers: PastPapersSummary? = null,
    val mockTests: MockTestsSummary? = null
)

data class PastPapersSummary(
    val total: Int = 0,
    val years: List<PastPaperYear>? = null
)

data class PastPaperYear(
    val year: Int,
    val position: Int = 0,
    val count: Int = 0,
    val papers: List<PastPaper>? = null
)

data class PastPaper(
    val id: Int,
    val position: Int = 0,
    val title: String,
    val session: String? = null,
    val examDate: String? = null,
    val questions: Int = 0,
    val solved: Boolean = false
)

data class MockTestsSummary(
    val total: Int = 0,
    val attempted: Int = 0,
    val remaining: Int = 0,
    val tests: List<MockTest>? = null
)

data class MockTest(
    val id: Int,
    val position: Int = 0,
    val title: String,
    val questions: Int = 0,
    val durationMinutes: Int = 0,
    val passingPercent: Int = 0,
    val attempted: Boolean = false,
    val bestScore: Int? = null
)
