package com.shahacademy.app.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.shahacademy.app.R
import com.shahacademy.app.ui.extensions.EaseOut

class StepProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var segments = 3
        set(value) {
            field = value
            invalidate()
        }

    private var progress = 0f
    private var animator: ValueAnimator? = null
    private val gap = resources.displayMetrics.density * 6
    private val rect = RectF()
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.border) }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.primary) }

    fun setStep(step: Int, animate: Boolean = true) {
        val target = step.toFloat()
        animator?.cancel()
        if (!animate) {
            progress = target
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(progress, target).apply {
            duration = 560
            interpolator = EaseOut
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || segments <= 0) return
        val segWidth = (width - gap * (segments - 1)) / segments
        val radius = height / 2f
        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            rect.set(left, 0f, left + segWidth, height.toFloat())
            canvas.drawRoundRect(rect, radius, radius, trackPaint)
            val fraction = (progress - i).coerceIn(0f, 1f)
            if (fraction > 0f) {
                rect.set(left, 0f, left + segWidth * fraction, height.toFloat())
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
            }
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
