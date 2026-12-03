package com.shahacademy.app.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.shahacademy.app.R
import kotlin.math.hypot
import kotlin.math.max

class CircleRevealView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.brandBg) }
    private var cx = 0f
    private var cy = 0f
    private var radius = 0f
    private var animator: ValueAnimator? = null

    fun reveal(centerX: Float, centerY: Float, startRadius: Float, duration: Long) {
        cx = centerX
        cy = centerY
        val end = hypot(max(cx, width - cx), max(cy, height - cy))
        animator?.cancel()
        animator = ValueAnimator.ofFloat(startRadius, end).apply {
            this.duration = duration
            interpolator = FastOutSlowInInterpolator()
            addUpdateListener {
                radius = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (radius > 0f) canvas.drawCircle(cx, cy, radius, paint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
