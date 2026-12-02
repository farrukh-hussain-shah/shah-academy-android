package com.shahacademy.app.ui

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.ViewAnimationUtils
import android.view.animation.OvershootInterpolator
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.lifecycleScope
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.databinding.ActivitySplashBinding
import com.shahacademy.app.ui.auth.AuthActivity
import com.shahacademy.app.ui.extensions.enterUp
import com.shahacademy.app.ui.home.MainActivity
import com.shahacademy.app.ui.onboarding.OnboardingActivity
import com.shahacademy.app.ui.setup.SetupActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity<ActivitySplashBinding>(ActivitySplashBinding::inflate) {

    override val watchNetwork = false
    override val applyTopInset = false
    override val applyBottomInset = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isBackPress = false
        playIntro()
        lifecycleScope.launch {
            delay(REVEAL_AT_MS)
            reveal()
            delay(TOTAL_MS - REVEAL_AT_MS)
            route()
        }
    }

    private fun playIntro() = with(binding) {
        cardLogo.alpha = 0f
        cardLogo.scaleX = 0.6f
        cardLogo.scaleY = 0.6f
        cardLogo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(620)
            .setInterpolator(OvershootInterpolator(1.5f)).start()
        tvTitle.enterUp(delay = 260, duration = 560, distanceDp = 14f)
    }

    private fun reveal() = with(binding) {
        if (!root.isLaidOut) return@with
        val cx = (cardLogo.left + cardLogo.width / 2f).toInt()
        val cy = (cardLogo.top + cardLogo.height / 2f).toInt()
        val radius = hypot(max(cx, root.width - cx).toFloat(), max(cy, root.height - cy).toFloat())
        viewReveal.isVisible = true
        ViewAnimationUtils.createCircularReveal(viewReveal, cx, cy, cardLogo.width * 0.45f, radius).apply {
            duration = 760
            interpolator = FastOutSlowInInterpolator()
            start()
        }

        val green = ContextCompat.getColor(this@SplashActivity, R.color.primary)
        val white = ContextCompat.getColor(this@SplashActivity, R.color.white)
        val dark = ContextCompat.getColor(this@SplashActivity, R.color.textColor)
        val argb = ArgbEvaluator()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 520
            startDelay = 140
            interpolator = FastOutSlowInInterpolator()
            addUpdateListener {
                val f = it.animatedFraction
                cardLogo.setCardBackgroundColor(argb.evaluate(f, green, white) as Int)
                ivCap.imageTintList = ColorStateList.valueOf(argb.evaluate(f, white, green) as Int)
                tvTitle.setTextColor(argb.evaluate(f, dark, white) as Int)
            }
            start()
        }
        cardLogo.animate().scaleX(1.06f).scaleY(1.06f).setDuration(260).withEndAction {
            cardLogo.animate().scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(OvershootInterpolator(2f)).start()
        }.start()
        root.postDelayed({ setSystemBarsLight(false) }, 220)
    }

    private fun route() {
        val target = when {
            !prefs.isOnboardingCompleted -> OnboardingActivity::class.java
            !prefs.isLoggedIn -> AuthActivity::class.java
            !prefs.isSetupCompleted -> SetupActivity::class.java
            else -> MainActivity::class.java
        }
        fadeTo(target)
    }

    companion object {
        private const val REVEAL_AT_MS = 1150L
        private const val TOTAL_MS = 2500L
    }
}
