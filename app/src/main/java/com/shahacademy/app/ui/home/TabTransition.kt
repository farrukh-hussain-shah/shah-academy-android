package com.shahacademy.app.ui.home

import android.content.Context
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.shahacademy.app.R

object TabTransition {
    var forward = true

    fun create(context: Context, enter: Boolean): Animation = AnimationUtils.loadAnimation(
        context,
        when {
            enter && forward -> R.anim.tab_in_right
            enter -> R.anim.tab_in_left
            forward -> R.anim.tab_out_left
            else -> R.anim.tab_out_right
        }
    )
}
