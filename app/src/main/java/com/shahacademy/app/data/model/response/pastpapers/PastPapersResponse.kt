package com.shahacademy.app.data.model.response.pastpapers

import com.shahacademy.app.data.model.response.home.PastPaperYear

data class PastPapersResponse(
    val commissionCode: String,
    val postTitle: String,
    val logo: String?,
    val total: Int = 0,
    val years: List<PastPaperYear>? = null
)
