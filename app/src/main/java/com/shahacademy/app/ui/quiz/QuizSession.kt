package com.shahacademy.app.ui.quiz

import android.os.SystemClock
import com.shahacademy.app.data.model.response.quiz.McqQuestion
import com.shahacademy.app.data.model.response.quiz.McqTestResponse

object QuizSession {

    var test: McqTestResponse? = null
        private set
    val answers = mutableMapOf<Int, String>()
    val skipped = mutableSetOf<Int>()
    val flagged = mutableSetOf<Int>()
    var startedAt = 0L
    var elapsedMs = 0L

    val questions: List<McqQuestion> get() = test?.questions.orEmpty().sortedBy { it.position }

    fun start(newTest: McqTestResponse) {
        test = newTest
        answers.clear()
        skipped.clear()
        flagged.clear()
        startedAt = SystemClock.elapsedRealtime()
        elapsedMs = 0L
    }

    fun finish() {
        elapsedMs = SystemClock.elapsedRealtime() - startedAt
    }

    fun isCorrect(q: McqQuestion) = answers[q.id] == q.correctKey
    fun isIncorrect(q: McqQuestion) = answers[q.id] != null && !isCorrect(q)
    fun isSkipped(q: McqQuestion) = answers[q.id] == null

    val correctCount get() = questions.count { isCorrect(it) }
    val incorrectCount get() = questions.count { isIncorrect(it) }
    val skippedCount get() = questions.count { isSkipped(it) }
    val flaggedCount get() = questions.count { it.id in flagged }
}
