package com.shahacademy.app.ui.onboarding

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.Insets
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.viewpager2.widget.ViewPager2
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.databinding.ActivityOnboardingBinding
import com.shahacademy.app.ui.auth.AuthActivity
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.dp
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import kotlin.math.abs

class OnboardingActivity : BaseActivity<ActivityOnboardingBinding>(ActivityOnboardingBinding::inflate) {

    override val lightStatusBar = false
    override val applyBottomInset = false

    private data class Page(@StringRes val title: Int, @StringRes val body: Int)

    private val pages = listOf(
        Page(R.string.onb_title_1, R.string.onb_body_1),
        Page(R.string.onb_title_2, R.string.onb_body_2),
        Page(R.string.onb_title_3, R.string.onb_body_3)
    )

    private val heroAdapter = HeroAdapter()
    private val dots = mutableListOf<View>()
    private var current = 0
    private var sheetPadding = 0
    private var dotsAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sheetPadding = binding.sheet.paddingBottom
        setupDots()
        setupPager()
        binding.header.tvSkip.setDebouncedClickListener { finishOnboarding() }
        binding.btnNext.setDebouncedClickListener(300) {
            if (current < pages.lastIndex) binding.vpHero.currentItem = current + 1 else finishOnboarding()
        }
        playEntrance()
    }

    override fun onSystemInsets(bars: Insets, ime: Insets) {
        binding.sheet.updatePadding(bottom = sheetPadding + bars.bottom)
    }

    private fun setupPager() = with(binding.vpHero) {
        adapter = heroAdapter
        offscreenPageLimit = 2
        (getChildAt(0) as? androidx.recyclerview.widget.RecyclerView)?.overScrollMode = View.OVER_SCROLL_NEVER
        setPageTransformer { page, position ->
            val a = abs(position).coerceAtMost(1f)
            page.translationX = -position * page.width * 0.35f
            page.alpha = 1f - a
            page.scaleX = 1f - 0.08f * a
            page.scaleY = 1f - 0.08f * a
        }
        registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == current) return
                val old = current
                current = position
                heroAdapter.play(position)
                animateDots(old, position)
                swapText(binding.tvTitle, getString(pages[position].title))
                swapText(binding.tvBody, getString(pages[position].body), 40)
                updateCta()
            }
        })
    }

    private fun setupDots() {
        val inactive = ContextCompat.getColor(this, R.color.handle)
        val active = ContextCompat.getColor(this, R.color.primary)
        pages.indices.forEach { i ->
            val dot = View(this).apply {
                setBackgroundResource(R.drawable.bg_dot)
                backgroundTintList = ColorStateList.valueOf(if (i == 0) active else inactive)
            }
            val lp = LinearLayout.LayoutParams(if (i == 0) dotActiveWidth() else dotSize(), LinearLayout.LayoutParams.MATCH_PARENT)
            if (i > 0) lp.marginStart = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp)
            binding.dots.addView(dot, lp)
            dots += dot
        }
    }

    private fun dotSize() = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._5sdp)
    private fun dotActiveWidth() = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._16sdp)

    private fun animateDots(from: Int, to: Int) {
        val inactive = ContextCompat.getColor(this, R.color.handle)
        val active = ContextCompat.getColor(this, R.color.primary)
        val small = dotSize()
        val big = dotActiveWidth()
        val argb = ArgbEvaluator()
        dotsAnimator?.end()
        dotsAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 360
            interpolator = EaseOut
            addUpdateListener {
                val f = it.animatedFraction
                dots[from].updateLayoutParams { width = (big + (small - big) * f).toInt() }
                dots[to].updateLayoutParams { width = (small + (big - small) * f).toInt() }
                dots[from].backgroundTintList = ColorStateList.valueOf(argb.evaluate(f, active, inactive) as Int)
                dots[to].backgroundTintList = ColorStateList.valueOf(argb.evaluate(f, inactive, active) as Int)
            }
            start()
        }
    }

    private fun swapText(view: TextView, text: CharSequence, delay: Long = 0) {
        view.animate().cancel()
        view.animate().alpha(0f).translationY(-6.dp).setStartDelay(delay).setDuration(140).withEndAction {
            view.text = text
            view.translationY = 12.dp
            view.animate().alpha(1f).translationY(0f).setStartDelay(0).setDuration(320).setInterpolator(EaseOut).start()
        }.start()
    }

    private fun updateCta() {
        val last = current == pages.lastIndex
        val label = getString(if (last) R.string.get_started else R.string.next)
        if (binding.btnNext.text != label) swapText(binding.btnNext, label)
        val skip = binding.header.tvSkip
        skip.animate().alpha(if (last) 0f else 1f).setDuration(220).start()
        skip.isClickable = !last
    }

    private fun playEntrance() {
        binding.sheet.post {
            binding.sheet.translationY = binding.sheet.height * 0.6f
            binding.sheet.animate().translationY(0f).setDuration(640).setInterpolator(EaseOut).start()
            binding.header.root.alpha = 0f
            binding.header.root.animate().alpha(1f).setDuration(500).setStartDelay(120).start()
            heroAdapter.play(0)
        }
    }

    private fun finishOnboarding() {
        prefs.isOnboardingCompleted = true
        fadeTo<AuthActivity>()
    }

    override fun onDestroy() {
        heroAdapter.release()
        dotsAnimator?.cancel()
        super.onDestroy()
    }
}
