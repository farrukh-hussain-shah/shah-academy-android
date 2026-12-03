package com.shahacademy.app.data.model.response.quiz

data class McqTestResponse(
    val id: Int,
    val title: String,
    val commissionCode: String,
    val durationMinutes: Int = 0,
    val questions: List<McqQuestion>? = null
)

data class McqQuestion(
    val id: Int,
    val position: Int = 0,
    val text: String,
    val options: List<McqOption>? = null,
    val correctKey: String,
    val repeated: List<RepeatedCount>? = null,
    val explanationUrl: String? = null
) {
    fun option(key: String?) = options.orEmpty().firstOrNull { it.key == key }
}

data class McqOption(
    val key: String,
    val text: String
)

data class RepeatedCount(
    val code: String,
    val count: Int
)
