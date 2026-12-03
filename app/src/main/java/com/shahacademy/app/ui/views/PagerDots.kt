package com.shahacademy.app.ui.views

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.updateLayoutParams
import com.shahacademy.app.R
import com.shahacademy.app.ui.extensions.EaseOut

class PagerDots @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val dots = mutableListOf<View>()
    private var current = 0
    private var animator: ValueAnimator? = null
    private val small get() = height.takeIf { it > 0 } ?: resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp)
    private val big get() = small * 7 / 2
    private val active = ContextCompat.getColor(context, R.color.primary)
    private val inactive = ContextCompat.getColor(context, R.color.handle)

    init {
        orientation = HORIZONTAL
    }

    fun setCount(count: Int) {
        removeAllViews()
        dots.clear()
        current = 0
        val size = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp)
        repeat(count) { i ->
            val dot = View(context).apply {
                setBackgroundResource(R.drawable.bg_dot)
                backgroundTintList = ColorStateList.valueOf(if (i == 0) active else inactive)
            }
            val lp = LayoutParams(if (i == 0) size * 7 / 2 else size, LayoutParams.MATCH_PARENT)
            if (i > 0) lp.marginStart = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._4sdp)
            addView(dot, lp)
            dots += dot
        }
    }

    fun select(position: Int) {
        if (position == current || position !in dots.indices) return
        val from = current
        current = position
        val argb = ArgbEvaluator()
        val s = small
        val b = big
        animator?.end()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 360
            interpolator = EaseOut
            addUpdateListener {
                val f = it.animatedFraction
                dots[from].updateLayoutParams { width = (b + (s - b) * f).toInt() }
                dots[position].updateLayoutParams { width = (s + (b - s) * f).toInt() }
                dots[from].backgroundTintList = ColorStateList.valueOf(argb.evaluate(f, active, inactive) as Int)
                dots[position].backgroundTintList = ColorStateList.valueOf(argb.evaluate(f, inactive, active) as Int)
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
