package com.shahacademy.app.ui.setup

import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.ChangeBounds
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.viewmodel.SetupViewModel
import com.shahacademy.app.databinding.ActivitySetupBinding
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.home.MainActivity
import kotlinx.coroutines.launch

class SetupActivity : BaseActivity<ActivitySetupBinding>(ActivitySetupBinding::inflate) {

    private val viewModel: SetupViewModel by viewModels()
    private var step = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            if (step > 1) goTo(step - 1) else finish()
        }
        binding.btnBack.setDebouncedClickListener { goTo(step - 1) }
        binding.pill.setDebouncedClickListener { goTo(1) }
        binding.btnContinue.setDebouncedClickListener {
            if (step < STEPS) goTo(step + 1) else complete()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.canContinue.collect { binding.btnContinue.isEnabled = it } }
                launch {
                    viewModel.commission.collect {
                        binding.tvPill.text = getString(R.string.preparation_pill, it?.code.orEmpty())
                    }
                }
            }
        }

        if (savedInstanceState == null) {
            goTo(1, animate = false)
        } else {
            step = viewModel.step.value
            updateHeader(animate = false)
        }
    }

    private fun goTo(target: Int, animate: Boolean = true) {
        if (target < 1 || target > STEPS || target == step) return
        binding.root.hideKeyboard()
        val forward = target > step
        val fragment: Fragment = when (target) {
            1 -> CommissionFragment()
            2 -> PostsFragment()
            else -> HearAboutFragment()
        }
        supportFragmentManager.beginTransaction().apply {
            if (animate) {
                if (forward) setCustomAnimations(R.anim.step_in_right, R.anim.step_out_left)
                else setCustomAnimations(R.anim.step_in_left, R.anim.step_out_right)
            }
            setReorderingAllowed(true)
            replace(R.id.stepContainer, fragment)
        }.commit()
        step = target
        viewModel.step.value = target
        updateHeader(animate)
    }

    private fun updateHeader(animate: Boolean) {
        if (animate) {
            TransitionManager.beginDelayedTransition(binding.root, TransitionSet().apply {
                ordering = TransitionSet.ORDERING_TOGETHER
                addTransition(ChangeBounds())
                addTransition(Fade())
                excludeChildren(R.id.stepContainer, true)
                excludeTarget(R.id.stepContainer, true)
                duration = 340
                interpolator = FastOutSlowInInterpolator()
            })
        }
        binding.btnBack.isVisible = step > 1
        binding.pill.isVisible = step == 2
        binding.progress.setStep(step, animate)
    }

    private fun complete() {
        val commission = viewModel.commission.value ?: return
        val post = viewModel.post.value ?: return
        val source = viewModel.source.value ?: return
        prefs.commissionId = commission.id
        prefs.commissionCode = commission.code
        prefs.postId = post.id
        prefs.postTitle = post.title
        prefs.referralSource = source.id
        prefs.isSetupCompleted = true
        fadeTo<MainActivity>(clearTask = true)
    }

    companion object {
        private const val STEPS = 3
    }
}
