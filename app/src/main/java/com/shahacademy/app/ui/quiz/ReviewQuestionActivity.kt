package com.shahacademy.app.ui.quiz

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.response.quiz.McqQuestion
import com.shahacademy.app.databinding.ActivityReviewQuestionBinding
import com.shahacademy.app.databinding.ItemOptionBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.dp
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener

class ReviewQuestionActivity : BaseActivity<ActivityReviewQuestionBinding>(ActivityReviewQuestionBinding::inflate) {

    private lateinit var questions: List<McqQuestion>
    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ids = intent.getIntArrayExtra(EXTRA_IDS)?.toList()
        questions = QuizSession.questions.filter { ids == null || it.id in ids }
        if (questions.isEmpty()) {
            finish()
            return
        }
        index = (savedInstanceState?.getInt(STATE_INDEX) ?: intent.getIntExtra(EXTRA_INDEX, 0)).coerceIn(0, questions.lastIndex)

        binding.tvTitle.text = QuizSession.test?.title
        binding.tvCommission.text = QuizSession.test?.commissionCode
        binding.btnFlag.isClickable = false
        binding.btnBack.setDebouncedClickListener { it.haptic(); finish() }
        binding.btnPrev.setDebouncedClickListener(250) {
            it.haptic()
            move(-1)
        }
        binding.btnNext.setDebouncedClickListener(250) {
            it.haptic()
            if (index == questions.lastIndex) finish() else move(1)
        }
        show(direction = 0)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_INDEX, index)
    }

    private fun move(step: Int) {
        val target = index + step
        if (target !in questions.indices) return
        index = target
        show(direction = step)
    }

    private fun show(direction: Int) {
        val q = questions[index]
        binding.tvCounter.text = getString(R.string.question_of, index + 1, questions.size)
        binding.btnPrev.isEnabled = index > 0
        binding.btnPrev.alpha = if (index > 0) 1f else 0.4f
        binding.btnNext.text = getString(if (index == questions.lastIndex) R.string.done else R.string.next)
        binding.ivFlag.setImageResource(R.drawable.ic_flag_filled)
        binding.btnFlag.isInvisible = q.id !in QuizSession.flagged
        updateProgress(animate = direction != 0)

        val bind = {
            binding.tvQuestion.text = q.text
            bindRepeated(binding.repeatedCard, binding.tvRepeated, binding.repeatedChips, q)
            bindOptions(q)
            binding.scroll.scrollTo(0, 0)
        }
        if (direction == 0) {
            bind()
            return
        }
        binding.questionBlock.animate().cancel()
        binding.questionBlock.animate().alpha(0f).translationX(-24.dp * direction).setDuration(150).withEndAction {
            bind()
            binding.questionBlock.translationX = 32.dp * direction
            binding.questionBlock.animate().alpha(1f).translationX(0f).setDuration(320).setInterpolator(EaseOut).start()
        }.start()
    }

    private fun updateProgress(animate: Boolean) {
        binding.track.post {
            val target = (binding.track.width * (index + 1f) / questions.size).toInt()
            ValueAnimator.ofInt(binding.progress.width, target).apply {
                duration = if (animate) 420 else 0
                interpolator = EaseOut
                addUpdateListener { binding.progress.updateLayoutParams { width = it.animatedValue as Int } }
                start()
            }
        }
    }

    private fun bindOptions(q: McqQuestion) {
        val answer = QuizSession.answers[q.id]
        binding.tvStatus.isVisible = answer == null
        binding.options.layoutTransition = null
        binding.options.removeAllViews()
        val inflater = LayoutInflater.from(this)
        q.options.orEmpty().forEach { option ->
            val row = ItemOptionBinding.inflate(inflater, binding.options, false)
            row.tvLetter.text = option.key
            row.tvText.text = option.text
            row.applyState(
                when (option.key) {
                    q.correctKey -> OptionState.RIGHT
                    answer -> OptionState.WRONG
                    else -> OptionState.IDLE
                },
                animate = false
            )
            binding.options.addView(row.root)
        }
    }

    companion object {
        private const val EXTRA_IDS = "ids"
        private const val EXTRA_INDEX = "index"
        private const val STATE_INDEX = "index"

        fun intent(context: Context, ids: List<Int>, index: Int): Intent =
            Intent(context, ReviewQuestionActivity::class.java)
                .putExtra(EXTRA_IDS, ids.toIntArray())
                .putExtra(EXTRA_INDEX, index)
    }
}
