package com.shahacademy.app.data.model.response.lectures

import com.shahacademy.app.data.model.response.home.Subject

data class LecturesResponse(
    val subjects: List<Subject>? = null
)
