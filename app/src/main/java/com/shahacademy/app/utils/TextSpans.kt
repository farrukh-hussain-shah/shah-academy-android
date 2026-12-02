package com.shahacademy.app.utils

import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.MetricAffectingSpan
import android.view.View
import androidx.annotation.ColorInt

class FontSpan(private val typeface: Typeface) : MetricAffectingSpan() {
    override fun updateDrawState(tp: TextPaint) = apply(tp)
    override fun updateMeasureState(tp: TextPaint) = apply(tp)
    private fun apply(paint: Paint) {
        paint.typeface = typeface
    }
}

class TapSpan(@ColorInt private val color: Int, private val onTap: () -> Unit) : ClickableSpan() {
    override fun onClick(widget: View) = onTap()
    override fun updateDrawState(ds: TextPaint) {
        ds.color = color
        ds.isUnderlineText = false
    }
}

fun SpannableStringBuilder.appendStyled(text: CharSequence, vararg spans: Any): SpannableStringBuilder {
    val start = length
    append(text)
    spans.forEach { setSpan(it, start, length, SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE) }
    return this
}

fun colorSpan(@ColorInt color: Int) = ForegroundColorSpan(color)
