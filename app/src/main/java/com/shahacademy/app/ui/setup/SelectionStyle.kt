package com.shahacademy.app.ui.setup

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.google.android.material.card.MaterialCardView
import com.shahacademy.app.R

object SelectionStyle {

    const val PAYLOAD = "selection"

    fun apply(
        card: MaterialCardView,
        radioOn: View,
        selected: Boolean,
        animate: Boolean,
        @ColorRes idleStroke: Int = R.color.border
    ) {
        val ctx = card.context
        val toStroke = ContextCompat.getColor(ctx, if (selected) R.color.primary else idleStroke)
        val toBg = ContextCompat.getColor(ctx, if (selected) R.color.primaryTint else R.color.white)
        val density = ctx.resources.displayMetrics.density
        card.strokeWidth = (density * if (selected) 1.5f else 1f).toInt()

        if (!animate) {
            card.strokeColor = toStroke
            card.setCardBackgroundColor(toBg)
            radioOn.animate().cancel()
            radioOn.alpha = if (selected) 1f else 0f
            radioOn.scaleX = 1f
            radioOn.scaleY = 1f
            return
        }

        val fromStroke = card.strokeColorStateList?.defaultColor ?: toStroke
        val fromBg = card.cardBackgroundColor.defaultColor
        val argb = ArgbEvaluator()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 240
            interpolator = FastOutSlowInInterpolator()
            addUpdateListener {
                val f = it.animatedFraction
                card.strokeColor = argb.evaluate(f, fromStroke, toStroke) as Int
                card.setCardBackgroundColor(argb.evaluate(f, fromBg, toBg) as Int)
            }
            start()
        }

        radioOn.animate().cancel()
        if (selected) {
            radioOn.alpha = 0f
            radioOn.scaleX = 0.5f
            radioOn.scaleY = 0.5f
            radioOn.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320)
                .setInterpolator(OvershootInterpolator(1.8f)).start()
        } else {
            radioOn.animate().alpha(0f).scaleX(0.5f).scaleY(0.5f).setDuration(160).start()
        }
    }
}
