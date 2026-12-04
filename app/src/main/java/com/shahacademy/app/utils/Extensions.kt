@file:Suppress("unused")

package com.shahacademy.app.ui.extensions

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.os.SystemClock
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.view.View
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.animation.doOnEnd
import androidx.core.graphics.ColorUtils
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.button.MaterialButton
import com.shahacademy.app.R
import com.shahacademy.app.databinding.ViewToastCardBinding
import com.shahacademy.app.ui.generalSheets.ProgressDialog
import com.google.android.material.progressindicator.CircularProgressIndicatorSpec
import com.google.android.material.progressindicator.IndeterminateDrawable
import com.google.android.material.snackbar.Snackbar

val EaseOut = PathInterpolator(0.05f, 0.7f, 0.1f, 1f)
val EaseInOut = PathInterpolator(0.2f, 0f, 0f, 1f)

val Number.dp: Float get() = this.toFloat() * android.content.res.Resources.getSystem().displayMetrics.density

fun View.show() { isVisible = true }
fun View.hide() { visibility = View.INVISIBLE }
fun View.gone() { isGone = true }
fun View.visibleOrGone(visible: Boolean) { isVisible = visible }

fun View.fadeIn(duration: Long = 220, end: (() -> Unit)? = null) {
    if (isVisible && alpha == 1f) { end?.invoke(); return }
    alpha = 0f
    isVisible = true
    animate().alpha(1f).setDuration(duration).setInterpolator(EaseOut).withEndAction { end?.invoke() }.start()
}

fun View.fadeOut(duration: Long = 180, end: (() -> Unit)? = null) {
    if (!isVisible) { end?.invoke(); return }
    animate().alpha(0f).setDuration(duration).withEndAction {
        isGone = true
        alpha = 1f
        end?.invoke()
    }.start()
}

fun View.enterUp(delay: Long = 0, duration: Long = 520, distanceDp: Float = 18f) {
    alpha = 0f
    translationY = distanceDp.dp
    animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(duration).setInterpolator(EaseOut).start()
}

fun View.popIn(delay: Long = 0, duration: Long = 480, from: Float = 0.7f, tension: Float = 1.6f) {
    alpha = 0f
    scaleX = from
    scaleY = from
    animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(delay).setDuration(duration)
        .setInterpolator(OvershootInterpolator(tension)).start()
}

fun View.bob(amplitudeDp: Float = 3f, duration: Long = 2200, delay: Long = 0): ValueAnimator =
    ObjectAnimator.ofFloat(this, View.TRANSLATION_Y, -amplitudeDp.dp, amplitudeDp.dp).apply {
        this.duration = duration
        startDelay = delay
        repeatMode = ValueAnimator.REVERSE
        repeatCount = ValueAnimator.INFINITE
        interpolator = EaseInOut
        start()
    }

fun View.setDebouncedClickListener(intervalMs: Long = 400, onClick: (View) -> Unit) {
    var last = 0L
    setOnClickListener {
        val now = SystemClock.elapsedRealtime()
        if (now - last >= intervalMs) {
            last = now
            onClick(it)
        }
    }
}

fun View.showKeyboard() {
    requestFocus()
    context.getSystemService(InputMethodManager::class.java)?.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
}

fun View.hideKeyboard() {
    context.getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(windowToken, 0)
}

fun EditText.afterTextChanged(block: (String) -> Unit) = addTextChangedListener { block(it?.toString().orEmpty()) }

fun ImageView.load(url: String?) =
    Glide.with(this).load(url).transition(DrawableTransitionOptions.withCrossFade(200)).into(this)

fun ImageView.load(@DrawableRes res: Int) = Glide.with(this).load(res).into(this)

fun View.snack(msg: String) = Snackbar.make(this, msg, Snackbar.LENGTH_SHORT).show()

@SuppressLint("DiscouragedApi")
fun Context.drawableByName(name: String?): Int =
    if (name.isNullOrBlank()) 0 else resources.getIdentifier(name, "drawable", packageName)

fun MaterialButton.setLoading(loading: Boolean) {
    val savedText = getTag(R.id.tag_button_text) as? CharSequence
    if (loading == (savedText != null)) return
    if (loading) {
        val colors = textColors
        setTag(R.id.tag_button_text, text)
        setTag(R.id.tag_button_colors, colors)
        isClickable = false
        val base = currentTextColor
        val spec = CircularProgressIndicatorSpec(
            context, null, 0,
            com.google.android.material.R.style.Widget_Material3_CircularProgressIndicator_ExtraSmall
        )
        spec.indicatorColors = intArrayOf(base)
        val spinner = IndeterminateDrawable.createCircularDrawable(context, spec)
        fadeTextColor(base, 255, 0) {
            text = ""
            iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            iconPadding = 0
            iconTint = null
            spinner.alpha = 0
            icon = spinner
            ValueAnimator.ofInt(0, 255).apply {
                duration = 200
                interpolator = EaseOut
                addUpdateListener { spinner.alpha = it.animatedValue as Int }
                start()
            }
        }
    } else {
        val colors = getTag(R.id.tag_button_colors) as? ColorStateList
        setTag(R.id.tag_button_text, null)
        setTag(R.id.tag_button_colors, null)
        val spinner = icon
        ValueAnimator.ofInt(spinner?.alpha ?: 255, 0).apply {
            duration = 140
            addUpdateListener { spinner?.alpha = it.animatedValue as Int }
            doOnEnd {
                icon = null
                text = savedText
                if (colors != null) setTextColor(colors)
                val base = currentTextColor
                fadeTextColor(base, 0, 255) {
                    if (colors != null) setTextColor(colors)
                    isClickable = true
                }
            }
            start()
        }
    }
}

private fun MaterialButton.fadeTextColor(base: Int, from: Int, to: Int, end: () -> Unit) {
    ValueAnimator.ofInt(from, to).apply {
        duration = 140
        interpolator = EaseOut
        addUpdateListener { setTextColor(ColorUtils.setAlphaComponent(base, it.animatedValue as Int)) }
        doOnEnd { end() }
        start()
    }
}

fun Activity.showProgress() = ProgressDialog.show(this)

fun Activity.hideProgress() = ProgressDialog.hide(this)

fun Fragment.showProgress() {
    activity?.showProgress()
}

fun Fragment.hideProgress() {
    activity?.hideProgress()
}

enum class Haptic { TICK, CLICK, SUCCESS, ERROR }

fun View.haptic(type: Haptic = Haptic.CLICK) {
    val constant = when (type) {
        Haptic.TICK -> HapticFeedbackConstants.KEYBOARD_TAP
        Haptic.CLICK -> HapticFeedbackConstants.VIRTUAL_KEY
        Haptic.SUCCESS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY
        Haptic.ERROR -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
    }
    performHapticFeedback(constant)
}

fun Activity.showToastCard(title: String, body: String, bottomOffset: Int = 0, durationMs: Long = 3200) {
    val content = findViewById<FrameLayout>(android.R.id.content) ?: return
    content.findViewWithTag<View>(R.id.tag_toast_card)?.let { old ->
        old.animate().cancel()
        content.removeView(old)
    }
    val card = ViewToastCardBinding.inflate(LayoutInflater.from(this), content, false)
    card.tvTitle.text = title
    card.tvBody.text = body
    val side = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._13sdp)
    card.root.tag = R.id.tag_toast_card
    content.addView(card.root, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
        gravity = Gravity.BOTTOM
        marginStart = side
        marginEnd = side
        bottomMargin = bottomOffset + resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._10sdp)
    })
    card.root.alpha = 0f
    card.root.translationY = 24.dp
    card.root.animate().alpha(1f).translationY(0f).setDuration(320).setInterpolator(EaseOut).start()
    card.ivCheck.scaleX = 0.3f
    card.ivCheck.scaleY = 0.3f
    card.ivCheck.animate().scaleX(1f).scaleY(1f).setStartDelay(160).setDuration(320).setInterpolator(OvershootInterpolator(2.4f)).start()
    card.root.postDelayed({
        card.root.animate().alpha(0f).translationY(16.dp).setDuration(220).withEndAction {
            content.removeView(card.root)
        }.start()
    }, durationMs)
}
