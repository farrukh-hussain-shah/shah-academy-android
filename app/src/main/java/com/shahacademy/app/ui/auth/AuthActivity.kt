package com.shahacademy.app.ui.auth

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.lifecycleScope
import androidx.transition.ChangeBounds
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.google.android.material.button.MaterialButton
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.viewmodel.AuthViewModel
import com.shahacademy.app.databinding.ActivityAuthBinding
import com.shahacademy.app.databinding.ViewGoogleButtonBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.popIn
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.extensions.setLoading
import com.shahacademy.app.ui.home.MainActivity
import com.shahacademy.app.ui.setup.SetupActivity
import com.shahacademy.app.utils.FontSpan
import com.shahacademy.app.utils.PhoneUtils
import com.shahacademy.app.utils.TapSpan
import com.shahacademy.app.utils.appendStyled
import com.shahacademy.app.utils.colorSpan
import com.shahacademy.app.utils.collectResource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthActivity : BaseActivity<ActivityAuthBinding>(ActivityAuthBinding::inflate) {

    override val lightStatusBar = false
    override val applyBottomInset = false

    private enum class Section { SIGNUP, LOGIN, VERIFY_PHONE, VERIFY_OTP, LOGIN_OTP }

    private val viewModel: AuthViewModel by viewModels()
    private val history = ArrayDeque<Section>()
    private var current = Section.SIGNUP
    private var sheetPadding = 0
    private var timerJob: Job? = null
    private var keyboardVisible = false
    private var imeAnimating = false

    private lateinit var phoneVerify: PhoneInput
    private lateinit var phoneLogin: PhoneInput
    private lateinit var otpVerify: OtpInput
    private lateinit var otpLogin: OtpInput

    private val primary by lazy { ContextCompat.getColor(this, R.color.primary) }
    private val heading by lazy { ContextCompat.getColor(this, R.color.textHeading) }
    private val boldFont by lazy { ResourcesCompat.getFont(this, R.font.font_bold)!! }
    private val semiBoldFont by lazy { ResourcesCompat.getFont(this, R.font.font_semi_bold)!! }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sheetPadding = binding.sheet.paddingBottom
        ViewCompat.setWindowInsetsAnimationCallback(binding.root, object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
            override fun onPrepare(animation: WindowInsetsAnimationCompat) {
                if (animation.typeMask and WindowInsetsCompat.Type.ime() != 0) imeAnimating = true
            }

            override fun onProgress(insets: WindowInsetsCompat, running: MutableList<WindowInsetsAnimationCompat>): WindowInsetsCompat {
                val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
                binding.sheet.updatePadding(bottom = sheetPadding + maxOf(bars.bottom, ime.bottom))
                return insets
            }

            override fun onEnd(animation: WindowInsetsAnimationCompat) {
                if (animation.typeMask and WindowInsetsCompat.Type.ime() != 0) imeAnimating = false
                ViewCompat.getRootWindowInsets(binding.root)?.let { insets ->
                    val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
                    binding.sheet.updatePadding(bottom = sheetPadding + maxOf(bars.bottom, ime.bottom))
                }
            }
        })
        onBackPressedDispatcher.addCallback(this) {
            if (history.isNotEmpty()) show(history.removeLast(), push = false) else finish()
        }
        setupTexts()
        setupInputs()
        setupClicks()
        show(Section.SIGNUP, push = false, animate = false)
        playEntrance()
    }

    override fun onSystemInsets(bars: Insets, ime: Insets) {
        if (!imeAnimating) binding.sheet.updatePadding(bottom = sheetPadding + maxOf(bars.bottom, ime.bottom))
        val visible = ime.bottom > bars.bottom
        if (visible != keyboardVisible) {
            keyboardVisible = visible
            binding.brand.animate().alpha(if (visible) 0f else 1f)
                .scaleX(if (visible) 0.92f else 1f).scaleY(if (visible) 0.92f else 1f)
                .setDuration(220).start()
        }
    }

    private fun setupTexts() {
        binding.tvGoLogin.text = SpannableStringBuilder(getString(R.string.have_account)).append(" ")
            .appendStyled(getString(R.string.log_in), colorSpan(primary), FontSpan(boldFont))
        binding.tvGoSignup.text = SpannableStringBuilder(getString(R.string.no_account)).append(" ")
            .appendStyled(getString(R.string.sign_up), colorSpan(primary), FontSpan(boldFont))

        val terms = getString(R.string.terms)
        val privacy = getString(R.string.privacy)
        val line = getString(R.string.terms_line, terms, privacy)
        val builder = SpannableStringBuilder(line)
        listOf(terms, privacy).forEach { word ->
            val start = line.indexOf(word)
            if (start >= 0) {
                builder.setSpan(colorSpan(primary), start, start + word.length, 0)
                builder.setSpan(FontSpan(boldFont), start, start + word.length, 0)
            }
        }
        binding.tvTerms.text = builder
    }

    private fun setupInputs() {
        phoneVerify = PhoneInput(binding.phoneVerify) { binding.btnVerifySend.isEnabled = it }
        phoneLogin = PhoneInput(binding.phoneLogin) { binding.btnLoginSend.isEnabled = it }
        otpVerify = OtpInput(binding.otpVerify) { binding.btnVerify.isEnabled = it.length == 6 }
        otpLogin = OtpInput(binding.otpLogin) { binding.btnLogin.isEnabled = it.length == 6 }
    }

    private fun setupClicks() = with(binding) {
        btnGoogleSignup.root.setDebouncedClickListener { googleSignIn(btnGoogleSignup) }
        btnGoogleLogin.root.setDebouncedClickListener { googleSignIn(btnGoogleLogin) }
        tvGoLogin.setOnClickListener { show(Section.LOGIN) }
        tvGoSignup.setOnClickListener { show(Section.SIGNUP) }
        tvChange.setOnClickListener { goBackTo(Section.VERIFY_PHONE) }
        btnVerifySend.setDebouncedClickListener { sendCode(this@AuthActivity.phoneVerify, btnVerifySend, Section.VERIFY_OTP) }
        btnLoginSend.setDebouncedClickListener { sendCode(this@AuthActivity.phoneLogin, btnLoginSend, Section.LOGIN_OTP) }
        btnVerify.setDebouncedClickListener { verify(this@AuthActivity.otpVerify, btnVerify) }
        btnLogin.setDebouncedClickListener { verify(this@AuthActivity.otpLogin, btnLogin) }
    }

    private fun show(section: Section, push: Boolean = true, animate: Boolean = true) {
        if (animate && section == current) return
        if (push) history.addLast(current)
        binding.root.hideKeyboard()
        currentFocus?.clearFocus()
        if (animate) {
            TransitionManager.beginDelayedTransition(binding.root, TransitionSet().apply {
                ordering = TransitionSet.ORDERING_TOGETHER
                addTransition(Fade(Fade.OUT).setDuration(160))
                addTransition(ChangeBounds().setDuration(420))
                addTransition(Fade(Fade.IN).setStartDelay(140).setDuration(280))
                interpolator = FastOutSlowInInterpolator()
            })
        }
        binding.secSignup.isVisible = section == Section.SIGNUP
        binding.secLogin.isVisible = section == Section.LOGIN
        binding.secVerifyPhone.isVisible = section == Section.VERIFY_PHONE
        binding.secVerifyOtp.isVisible = section == Section.VERIFY_OTP
        binding.secLoginOtp.isVisible = section == Section.LOGIN_OTP
        current = section
    }

    private fun goBackTo(section: Section) {
        while (history.isNotEmpty() && history.last() != section) history.removeLast()
        if (history.isNotEmpty()) history.removeLast()
        show(section, push = false)
    }

    private fun googleSignIn(button: ViewGoogleButtonBinding) {
        viewModel.googleSignIn(FAKE_GOOGLE_ID_TOKEN).collectResource(
            lifecycleScope,
            onLoading = { setGoogleLoading(button, true) },
            onSuccess = { res ->
                setGoogleLoading(button, false)
                prefs.authToken = res.token
                res.name?.let { prefs.userName = it }
                res.email?.let { prefs.userEmail = it }
                show(Section.VERIFY_PHONE)
            },
            onError = { _, _ ->
                setGoogleLoading(button, false)
                toast(getString(R.string.something_wrong))
            }
        )
    }

    private fun setGoogleLoading(button: ViewGoogleButtonBinding, loading: Boolean) {
        button.root.isClickable = !loading
        val hide = if (loading) button.ivGoogle else button.progressGoogle
        val show = if (loading) button.progressGoogle else button.ivGoogle
        hide.animate().cancel()
        show.animate().cancel()
        hide.animate().alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(160).setInterpolator(EaseOut).start()
        show.isVisible = true
        if (show.alpha == 1f) {
            show.alpha = 0f
            show.scaleX = 0.6f
            show.scaleY = 0.6f
        }
        show.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(80).setDuration(220).setInterpolator(EaseOut).start()
    }

    private fun sendCode(input: PhoneInput, button: MaterialButton, next: Section) {
        if (!input.isValid) {
            input.shake()
            toast(getString(R.string.invalid_phone))
            return
        }
        viewModel.phone = PhoneUtils.e164(input.digits)
        viewModel.sendOtp(viewModel.phone).collectResource(
            lifecycleScope,
            onLoading = { button.setLoading(true) },
            onSuccess = { res ->
                button.setLoading(false)
                val display = PhoneUtils.display(input.digits)
                if (next == Section.VERIFY_OTP) {
                    binding.tvVerifiedPhone.text = display
                    otpVerify.clear()
                    startResendTimer(binding.tvResendVerify, res.resendAfterSeconds, input, button, next)
                } else {
                    bindSentTo(display)
                    otpLogin.clear()
                    startResendTimer(binding.tvResendLogin, res.resendAfterSeconds, input, button, next)
                }
                if (current != next) show(next)
                binding.root.postDelayed({
                    if (next == Section.VERIFY_OTP) otpVerify.focus() else otpLogin.focus()
                }, 480)
            },
            onError = { msg, _ ->
                button.setLoading(false)
                toast(msg)
            }
        )
    }

    private fun bindSentTo(display: String) {
        binding.tvSentTo.movementMethod = LinkMovementMethod.getInstance()
        binding.tvSentTo.highlightColor = 0
        binding.tvSentTo.text = SpannableStringBuilder(getString(R.string.code_sent_to)).append(" ")
            .appendStyled(display, colorSpan(heading), FontSpan(boldFont))
            .append(". ")
            .appendStyled(getString(R.string.edit), TapSpan(primary) { goBackTo(Section.LOGIN) }, FontSpan(semiBoldFont))
    }

    private fun startResendTimer(view: TextView, seconds: Int, input: PhoneInput, button: MaterialButton, next: Section) {
        timerJob?.cancel()
        view.movementMethod = LinkMovementMethod.getInstance()
        view.highlightColor = 0
        timerJob = lifecycleScope.launch {
            for (left in seconds downTo 1) {
                val time = "%d:%02d".format(left / 60, left % 60)
                view.text = SpannableStringBuilder(getString(R.string.no_code)).append(" ")
                    .appendStyled(getString(R.string.resend_in, time), colorSpan(heading), FontSpan(semiBoldFont))
                delay(1000)
            }
            view.text = SpannableStringBuilder(getString(R.string.no_code)).append(" ")
                .appendStyled(getString(R.string.resend_now), TapSpan(primary) { sendCode(input, button, next) }, FontSpan(semiBoldFont))
            view.alpha = 0f
            view.animate().alpha(1f).setDuration(240).start()
        }
    }

    private fun verify(otp: OtpInput, button: MaterialButton) {
        if (otp.code.length < 6) return
        viewModel.verifyOtp(otp.code).collectResource(
            lifecycleScope,
            onLoading = { button.setLoading(true) },
            onSuccess = { res ->
                button.setLoading(false)
                timerJob?.cancel()
                prefs.authToken = res.token
                prefs.phone = viewModel.phone
                prefs.isLoggedIn = true
                binding.root.hideKeyboard()
                if (prefs.isSetupCompleted) fadeTo<MainActivity>(clearTask = true) else fadeTo<SetupActivity>(clearTask = true)
            },
            onError = { _, _ ->
                button.setLoading(false)
                otp.shake()
                otp.clear()
                toast(getString(R.string.something_wrong))
            }
        )
    }

    private fun playEntrance() = with(binding) {
        tileLogo.popIn(duration = 620, from = 0.7f, tension = 1.4f)
        tvBrand.alpha = 0f
        tvBrand.animate().alpha(1f).setStartDelay(160).setDuration(420).start()
        tvTagline.alpha = 0f
        tvTagline.animate().alpha(1f).setStartDelay(260).setDuration(420).start()
        sheet.post {
            sheet.translationY = sheet.height.toFloat()
            sheet.animate().translationY(0f).setDuration(620).setInterpolator(EaseOut).start()
        }
    }

    override fun onDestroy() {
        timerJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val FAKE_GOOGLE_ID_TOKEN = "fake-google-id-token"
    }
}
