package com.shahacademy.app.ui.auth

import android.view.animation.AnimationUtils
import com.shahacademy.app.ui.extensions.EaseOut
import androidx.core.widget.doAfterTextChanged
import com.shahacademy.app.R
import com.shahacademy.app.databinding.ViewOtpBinding
import com.shahacademy.app.ui.extensions.showKeyboard

class OtpInput(
    private val binding: ViewOtpBinding,
    private val onChanged: (String) -> Unit
) {
    private val boxes = listOf(binding.d1, binding.d2, binding.d3, binding.d4, binding.d5, binding.d6)
    private var last = ""

    val code: String get() = binding.etCode.text?.toString().orEmpty()

    init {
        binding.boxes.setOnClickListener { focus() }
        boxes.forEach { it.setOnClickListener { focus() } }
        binding.etCode.setOnFocusChangeListener { _, _ -> render(code, false) }
        binding.etCode.doAfterTextChanged {
            render(code, true)
            onChanged(code)
        }
        render("", false)
    }

    fun focus() {
        binding.etCode.setSelection(code.length)
        binding.etCode.showKeyboard()
    }

    fun clear() {
        binding.etCode.setText("")
    }

    fun shake() {
        binding.boxes.startAnimation(AnimationUtils.loadAnimation(binding.root.context, R.anim.shake))
    }

    private fun render(value: String, animate: Boolean) {
        val focused = binding.etCode.hasFocus()
        boxes.forEachIndexed { i, box ->
            val ch = value.getOrNull(i)
            box.text = ch?.toString().orEmpty()
            box.isActivated = ch != null || (focused && i == value.length)
        }
        if (animate && value.length > last.length) {
            val box = boxes[value.length - 1]
            box.animate().cancel()
            box.scaleX = 0.96f
            box.scaleY = 0.96f
            box.animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(EaseOut).start()
        }
        last = value
    }
}
