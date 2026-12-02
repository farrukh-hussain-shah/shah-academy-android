@file:Suppress("unused")

package com.shahacademy.app.ui.extensions

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.os.SystemClock
import android.view.View
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.button.MaterialButton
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
    isClickable = !loading
    if (loading) {
        val spec = CircularProgressIndicatorSpec(
            context, null, 0,
            com.google.android.material.R.style.Widget_Material3_CircularProgressIndicator_ExtraSmall
        )
        spec.indicatorColors = intArrayOf(currentTextColor)
        icon = IndeterminateDrawable.createCircularDrawable(context, spec)
        iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
        iconTint = null
    } else {
        icon = null
    }
}
