package com.shahacademy.app.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.ChangeBounds
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.response.quiz.McqQuestion
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import com.shahacademy.app.data.viewmodel.QuizViewModel
import com.shahacademy.app.databinding.ActivityQuizBinding
import com.shahacademy.app.databinding.ItemOptionBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.dp
import com.shahacademy.app.ui.extensions.Haptic
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class QuizActivity : BaseActivity<ActivityQuizBinding>(ActivityQuizBinding::inflate) {

    private val viewModel: QuizViewModel by viewModels()
    private val rows = mutableListOf<Pair<String, ItemOptionBinding>>()
    private var started = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.load(intent.getIntExtra(EXTRA_TEST_ID, 0))
        binding.btnBack.setDebouncedClickListener { it.haptic(); finish() }
        binding.btnFlag.setOnClickListener { it.haptic(); toggleFlag() }
        binding.btnPrimary.setDebouncedClickListener(300) {
            if (viewModel.checked) {
                it.haptic()
                next()
            } else check()
        }
        binding.btnSkip.setDebouncedClickListener(300) { it.haptic(); skip() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.test.collect { res ->
                    when (res) {
                        is Resource.Success -> begin(res.data)
                        is Resource.Error -> toast(getString(R.string.something_wrong))
                        is Resource.Loading -> Unit
                    }
                }
            }
        }
    }

    private fun begin(test: McqTestResponse) {
        if (started) return
        started = true
        if (QuizSession.test?.id != test.id || !intent.getBooleanExtra(EXTRA_RESUME, false)) QuizSession.start(test)
        binding.tvTitle.text = test.title
        binding.tvCommission.text = test.commissionCode
        if (viewModel.index == 0) viewModel.index = intent.getIntExtra(EXTRA_START_INDEX, 0)
        showQuestion(animate = false)
    }

    private val current: McqQuestion? get() = QuizSession.questions.getOrNull(viewModel.index)

    private fun showQuestion(animate: Boolean) {
        val q = current ?: return
        val total = QuizSession.questions.size
        binding.tvCounter.text = getString(R.string.question_of, viewModel.index + 1, total)
        binding.track.post {
            val target = (binding.track.width * (viewModel.index + 1f) / total).toInt()
            val from = binding.progress.width
            android.animation.ValueAnimator.ofInt(from, target).apply {
                duration = if (animate) 420 else 0
                interpolator = EaseOut
                addUpdateListener { binding.progress.updateLayoutParams { width = it.animatedValue as Int } }
                start()
            }
        }
        updateFlagIcon(pop = false)

        val bind = {
            binding.tvQuestion.text = q.text
            bindRepeated(binding.repeatedCard, binding.tvRepeated, binding.repeatedChips, q)
            bindOptions(q)
            binding.rowExplain.isVisible = false
            setFooter(checked = false)
            binding.scroll.scrollTo(0, 0)
        }

        if (!animate) {
            bind()
            return
        }
        binding.questionBlock.animate().cancel()
        binding.questionBlock.animate().alpha(0f).translationX(-24.dp).setDuration(150).withEndAction {
            bind()
            binding.questionBlock.translationX = 32.dp
            binding.questionBlock.animate().alpha(1f).translationX(0f).setDuration(320).setInterpolator(EaseOut).start()
        }.start()
    }

    private fun bindOptions(q: McqQuestion) {
        binding.options.layoutTransition = null
        binding.options.removeAllViews()
        rows.clear()
        val inflater = LayoutInflater.from(this)
        q.options.orEmpty().forEach { option ->
            val row = ItemOptionBinding.inflate(inflater, binding.options, false)
            row.tvLetter.text = option.key
            row.tvText.text = option.text
            row.root.setOnClickListener { select(option.key) }
            binding.options.addView(row.root)
            rows += option.key to row
        }
        binding.options.layoutTransition = android.animation.LayoutTransition().apply {
            setDuration(260)
            enableTransitionType(android.animation.LayoutTransition.CHANGING)
        }
        viewModel.selectedKey = null
        viewModel.checked = false
    }

    private fun select(key: String) {
        if (viewModel.checked || viewModel.selectedKey == key) return
        viewModel.selectedKey = key
        binding.root.haptic(Haptic.TICK)
        rows.forEach { (k, row) -> row.applyState(if (k == key) OptionState.SELECTED else OptionState.IDLE) }
        rows.firstOrNull { it.first == key }?.second?.tvLetter?.let { letter ->
            letter.scaleX = 0.8f
            letter.scaleY = 0.8f
            letter.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(OvershootInterpolator(2f)).start()
        }
        binding.btnPrimary.isEnabled = true
    }

    private fun check() {
        val q = current ?: return
        val selected = viewModel.selectedKey ?: return
        viewModel.checked = true
        QuizSession.answers[q.id] = selected
        QuizSession.skipped.remove(q.id)
        binding.btnPrimary.haptic(if (selected == q.correctKey) Haptic.SUCCESS else Haptic.ERROR)

        rows.forEach { (key, row) ->
            when {
                key == q.correctKey -> row.applyState(OptionState.RIGHT)
                key == selected -> row.applyState(OptionState.WRONG)
                else -> row.root.animate().alpha(0f).setDuration(160).withEndAction { row.root.visibility = View.GONE }.start()
            }
        }
        binding.root.postDelayed({
            if (isFinishing) return@postDelayed
            binding.rowExplain.alpha = 0f
            binding.rowExplain.isVisible = true
            binding.rowExplain.animate().alpha(1f).setDuration(260).start()
            setFooter(checked = true)
        }, 180)
    }

    private fun skip() {
        current?.let { QuizSession.skipped += it.id }
        next()
    }

    private fun next() {
        if (viewModel.index >= QuizSession.questions.lastIndex) {
            QuizSession.finish()
            startActivity(android.content.Intent(this, QuizResultActivity::class.java))
            applyOpenTransition(R.anim.fade_in, R.anim.fade_out)
            super.finish()
            return
        }
        viewModel.index += 1
        showQuestion(animate = true)
    }

    private fun setFooter(checked: Boolean) {
        TransitionManager.beginDelayedTransition(binding.root, TransitionSet().apply {
            addTransition(ChangeBounds())
            addTransition(Fade())
            excludeTarget(binding.scroll, true)
            duration = 260
            interpolator = FastOutSlowInInterpolator()
        })
        binding.btnSkip.isVisible = !checked
        binding.btnPrimary.text = getString(if (checked) R.string.next else R.string.check_answer)
        binding.btnPrimary.isEnabled = checked || viewModel.selectedKey != null
    }

    private fun toggleFlag() {
        val q = current ?: return
        if (!QuizSession.flagged.add(q.id)) QuizSession.flagged.remove(q.id)
        updateFlagIcon(pop = true)
    }

    private fun updateFlagIcon(pop: Boolean) {
        val flagged = current?.id in QuizSession.flagged
        binding.ivFlag.setImageResource(if (flagged) R.drawable.ic_flag_filled else R.drawable.ic_flag)
        if (pop) {
            binding.ivFlag.scaleX = 0.7f
            binding.ivFlag.scaleY = 0.7f
            binding.ivFlag.animate().scaleX(1f).scaleY(1f).setDuration(280).setInterpolator(OvershootInterpolator(2.5f)).start()
        }
    }

    companion object {
        const val EXTRA_TEST_ID = "test_id"
        const val EXTRA_START_INDEX = "start_index"
        const val EXTRA_RESUME = "resume"
    }
}
