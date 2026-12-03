package com.shahacademy.app.ui.quiz

import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import com.shahacademy.app.R
import com.shahacademy.app.data.model.response.quiz.McqQuestion
import com.shahacademy.app.databinding.ItemOptionBinding

enum class OptionState { IDLE, SELECTED, WRONG, RIGHT }

fun ItemOptionBinding.applyState(state: OptionState, animate: Boolean = true) {
    val ctx = root.context
    val white = ContextCompat.getColor(ctx, R.color.white)
    when (state) {
        OptionState.IDLE, OptionState.SELECTED -> {
            val selected = state == OptionState.SELECTED
            root.setBackgroundResource(if (selected) R.drawable.bg_option_selected else R.drawable.bg_option_idle)
            tvLetter.setBackgroundResource(if (selected) R.drawable.bg_letter_selected else R.drawable.bg_letter_idle)
            tvLetter.setTextColor(if (selected) white else 0xFF4B5563.toInt())
            tvText.typeface = ResourcesCompat.getFont(ctx, R.font.font_regular)
        }
        OptionState.WRONG, OptionState.RIGHT -> {
            val right = state == OptionState.RIGHT
            root.setBackgroundResource(if (right) R.drawable.bg_option_right else R.drawable.bg_option_wrong)
            tvLetter.setBackgroundResource(if (right) R.drawable.bg_letter_right else R.drawable.bg_letter_wrong)
            tvLetter.setTextColor(white)
            ivStatus.setImageResource(if (right) R.drawable.ic_check_correct else R.drawable.ic_x_red)
            if (animate) {
                ivStatus.scaleX = 0.4f
                ivStatus.scaleY = 0.4f
                ivStatus.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(120).setDuration(320)
                    .setInterpolator(OvershootInterpolator(2.5f)).start()
            } else {
                ivStatus.alpha = 1f
                ivStatus.scaleX = 1f
                ivStatus.scaleY = 1f
            }
        }
    }
}

fun bindRepeated(card: View, title: TextView, chips: ViewGroup, q: McqQuestion) {
    val ctx = card.context
    val repeated = q.repeated.orEmpty()
    card.isVisible = repeated.isNotEmpty()
    val total = repeated.sumOf { it.count }
    title.text = ctx.resources.getQuantityString(R.plurals.repeated_times, total, total)
    chips.removeAllViews()
    val inflater = LayoutInflater.from(ctx)
    val green = ContextCompat.getColor(ctx, R.color.primary)
    repeated.forEach { r ->
        val chip = inflater.inflate(R.layout.item_repeated_chip, chips, false) as TextView
        val text = SpannableStringBuilder(r.code).append("  ")
        val start = text.length
        text.append("×${r.count}")
        text.setSpan(ForegroundColorSpan(green), start, text.length, 0)
        chip.text = text
        chips.addView(chip)
    }
}
