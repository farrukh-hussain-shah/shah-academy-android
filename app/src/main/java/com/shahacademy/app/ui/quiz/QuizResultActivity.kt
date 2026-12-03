package com.shahacademy.app.ui.quiz

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.databinding.ActivityQuizResultBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.enterUp
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.home.MainActivity

class QuizResultActivity : BaseActivity<ActivityQuizResultBinding>(ActivityQuizResultBinding::inflate) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val total = QuizSession.questions.size
        val correct = QuizSession.correctCount
        val percent = if (total == 0) 0 else correct * 100 / total

        binding.tvTitle.text = QuizSession.test?.title
        binding.tvTotal.text = "/$total"
        binding.tvPercent.text = getString(R.string.percent_correct, percent)
        binding.tvMessage.setText(
            when {
                percent >= 90 -> R.string.result_great
                percent >= 60 -> R.string.result_good
                else -> R.string.result_low
            }
        )
        binding.tvCorrect.text = correct.toString()
        binding.tvIncorrect.text = QuizSession.incorrectCount.toString()
        binding.tvSkipped.text = QuizSession.skippedCount.toString()
        binding.tvFlagged.text = QuizSession.flaggedCount.toString()
        val seconds = (QuizSession.elapsedMs / 1000).toInt()
        binding.tvTime.text = "%d:%02d".format(seconds / 60, seconds % 60)

        binding.btnReview.setDebouncedClickListener { it.haptic(); start<ReviewAnswersActivity>() }
        binding.btnHome.setDebouncedClickListener { it.haptic(); fadeTo<MainActivity>(clearTask = true) }

        binding.tvScore.text = "0"
        ValueAnimator.ofInt(0, correct).apply {
            duration = 900
            startDelay = 150
            interpolator = EaseOut
            addUpdateListener { binding.tvScore.text = it.animatedValue.toString() }
            start()
        }
        listOf<View>(binding.scoreRow, binding.tvPercent, binding.tvMessage, binding.stats)
            .forEachIndexed { i, v -> v.enterUp(delay = i * 90L, duration = 520, distanceDp = 14f) }
    }
}
