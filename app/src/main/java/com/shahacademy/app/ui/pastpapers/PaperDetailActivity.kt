package com.shahacademy.app.ui.pastpapers

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.response.pastpapers.PaperDetailResponse
import com.shahacademy.app.data.viewmodel.PaperDetailViewModel
import com.shahacademy.app.databinding.ActivityPaperDetailBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.dp
import com.shahacademy.app.ui.extensions.enterUp
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class PaperDetailActivity : BaseActivity<ActivityPaperDetailBinding>(ActivityPaperDetailBinding::inflate) {

    private val viewModel: PaperDetailViewModel by viewModels()
    private var detail: PaperDetailResponse? = null
    private var playback: ValueAnimator? = null
    private var playedFraction = 0f
    private var shownSession = -1

    private val primary by lazy { ContextCompat.getColor(this, R.color.primary) }
    private val muted by lazy { ContextCompat.getColor(this, R.color.textMuted) }
    private val semiBold by lazy { ResourcesCompat.getFont(this, R.font.font_semi_bold) }
    private val regular by lazy { ResourcesCompat.getFont(this, R.font.font_regular) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.load(intent.getIntExtra(EXTRA_PAPER_ID, 0))
        binding.btnBack.setDebouncedClickListener { finish() }
        binding.btnPlay.setOnClickListener { togglePlay() }
        binding.tabMorning.setOnClickListener { viewModel.sessionIndex.value = 0 }
        binding.tabEvening.setOnClickListener { viewModel.sessionIndex.value = 1 }
        binding.btnPdf.setDebouncedClickListener { toast(getString(R.string.coming_soon)) }
        binding.btnMock.setDebouncedClickListener {
            val session = detail?.sessions.orEmpty().sortedBy { it.position }.getOrNull(shownSession)
            start<com.shahacademy.app.ui.quiz.QuizActivity> {
                putExtra(com.shahacademy.app.ui.quiz.QuizActivity.EXTRA_TEST_ID, session?.mockTestId ?: 0)
            }
        }
        binding.content.alpha = 0f

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.detail.collect { res ->
                        when (res) {
                            is Resource.Success -> bind(res.data)
                            is Resource.Error -> toast(getString(R.string.something_wrong))
                            is Resource.Loading -> Unit
                        }
                    }
                }
                launch { viewModel.sessionIndex.collect { showSession(it) } }
            }
        }
    }

    private fun bind(data: PaperDetailResponse) {
        if (detail != null) return
        detail = data
        binding.tvLabel.text = getString(R.string.paper_label, data.commissionCode, data.postTitle).uppercase()
        binding.tvTitle.text = data.title
        binding.tvSubtitle.text = data.subtitle

        val inflater = LayoutInflater.from(this)
        data.subjects.orEmpty().sortedBy { it.position }.forEach { subject ->
            val pill = inflater.inflate(R.layout.item_tag_pill, binding.subjects, false) as TextView
            pill.text = subject.name
            binding.subjects.addView(pill)
        }

        binding.content.alpha = 1f
        binding.tvLabel.enterUp(duration = 420, distanceDp = 10f)
        binding.tvTitle.enterUp(delay = 50, duration = 460, distanceDp = 12f)
        binding.tvSubtitle.enterUp(delay = 100, duration = 460, distanceDp = 12f)
        binding.segment.enterUp(delay = 150, duration = 460, distanceDp = 12f)
        binding.btnPlay.alpha = 0f
        binding.btnPlay.scaleX = 0.7f
        binding.btnPlay.scaleY = 0.7f
        binding.btnPlay.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(EaseOut).start()

        shownSession = -1
        showSession(viewModel.sessionIndex.value)
    }

    private fun showSession(index: Int) {
        val data = detail ?: return
        val sessions = data.sessions.orEmpty().sortedBy { it.position }
        val session = sessions.getOrNull(index) ?: return
        val animate = shownSession != -1 && shownSession != index
        shownSession = index

        stopPlayback(reset = true)
        binding.tvTotal.text = formatTime(session.durationSeconds)

        binding.segment.doOnLayout {
            val half = (binding.segment.width - binding.segment.paddingLeft - binding.segment.paddingRight) / 2
            binding.segIndicator.updateLayoutParams { width = half }
            val target = if (index == 0) 0f else half.toFloat()
            if (animate) binding.segIndicator.animate().translationX(target).setDuration(320).setInterpolator(EaseOut).start()
            else binding.segIndicator.translationX = target
        }
        styleTab(binding.tvMorning, index == 0, animate)
        styleTab(binding.tvEvening, index == 1, animate)

        if (animate) {
            binding.tvAbout.animate().alpha(0f).translationY(-4.dp).setDuration(120).withEndAction {
                binding.tvAbout.text = session.about
                binding.tvAbout.translationY = 8.dp
                binding.tvAbout.animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(EaseOut).start()
            }.start()
        } else {
            binding.tvAbout.text = session.about
        }
    }

    private fun styleTab(tab: TextView, selected: Boolean, animate: Boolean) {
        tab.typeface = if (selected) semiBold else regular
        val to = if (selected) primary else muted
        if (!animate) {
            tab.setTextColor(to)
            return
        }
        val from = tab.currentTextColor
        val argb = ArgbEvaluator()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 260
            addUpdateListener { tab.setTextColor(argb.evaluate(it.animatedFraction, from, to) as Int) }
            start()
        }
    }

    private fun togglePlay() {
        val session = detail?.sessions.orEmpty().sortedBy { it.position }.getOrNull(shownSession) ?: return
        if (playback?.isRunning == true) {
            stopPlayback(reset = false)
            return
        }
        setPlayIcon(playing = true)
        val total = session.durationSeconds.coerceAtLeast(1)
        playback = ValueAnimator.ofFloat(playedFraction, 1f).apply {
            duration = ((1f - playedFraction) * total * 1000).toLong()
            interpolator = null
            addUpdateListener {
                playedFraction = it.animatedValue as Float
                binding.progress.updateLayoutParams { width = (binding.track.width * playedFraction).toInt() }
                binding.tvCurrent.text = formatTime((total * playedFraction).toInt())
            }
            start()
        }
    }

    private fun stopPlayback(reset: Boolean) {
        playback?.cancel()
        playback = null
        setPlayIcon(playing = false)
        if (reset) {
            playedFraction = 0f
            binding.progress.updateLayoutParams { width = 0 }
            binding.tvCurrent.text = formatTime(0)
        }
    }

    private fun setPlayIcon(playing: Boolean) {
        val res = if (playing) R.drawable.ic_pause_filled else R.drawable.ic_play_filled
        binding.ivPlay.animate().scaleX(0.6f).scaleY(0.6f).alpha(0f).setDuration(90).withEndAction {
            binding.ivPlay.setImageResource(res)
            binding.ivPlay.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(160).setInterpolator(EaseOut).start()
        }.start()
    }

    private fun formatTime(seconds: Int) = "%d:%02d".format(seconds / 60, seconds % 60)

    override fun onDestroy() {
        playback?.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PAPER_ID = "paper_id"
    }
}
