package com.shahacademy.app.ui.auth

import androidx.core.widget.doAfterTextChanged
import com.shahacademy.app.databinding.ViewPhoneFieldBinding
import com.shahacademy.app.utils.PhoneUtils

class PhoneInput(
    private val binding: ViewPhoneFieldBinding,
    private val onValidChanged: (Boolean) -> Unit
) {
    private var formatting = false

    val digits: String get() = PhoneUtils.digits(binding.etPhone.text)
    val isValid: Boolean get() = PhoneUtils.isValid(digits)

    init {
        binding.etPhone.setOnFocusChangeListener { _, hasFocus -> binding.root.isActivated = hasFocus }
        binding.root.setOnClickListener { binding.etPhone.requestFocus() }
        binding.etPhone.doAfterTextChanged { editable ->
            if (formatting) return@doAfterTextChanged
            val formatted = PhoneUtils.format(PhoneUtils.digits(editable))
            if (formatted != editable?.toString()) {
                formatting = true
                binding.etPhone.setText(formatted)
                binding.etPhone.setSelection(formatted.length)
                formatting = false
            }
            onValidChanged(isValid)
        }
    }

    fun setDigits(value: String) {
        binding.etPhone.setText(value)
    }

    fun shake() {
        binding.root.animate().cancel()
        binding.root.startAnimation(android.view.animation.AnimationUtils.loadAnimation(binding.root.context, com.shahacademy.app.R.anim.shake))
    }
}
