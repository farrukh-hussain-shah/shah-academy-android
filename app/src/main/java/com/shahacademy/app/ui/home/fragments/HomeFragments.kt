package com.shahacademy.app.ui.home.fragments

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.databinding.FragmentPlaceholderBinding
import com.shahacademy.app.ui.extensions.enterUp

abstract class TabFragment(@StringRes private val title: Int) :
    BaseFragment<FragmentPlaceholderBinding>(FragmentPlaceholderBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.setText(title)
        bindContent()
        binding.tvTitle.enterUp()
        binding.tvBody.enterUp(delay = 80)
    }

    open fun bindContent() = Unit
}

class HomeFragment : TabFragment(R.string.home_greeting) {
    override fun bindContent() {
        if (prefs.commissionCode.isNotBlank()) {
            binding.tvBody.text = getString(R.string.home_body, prefs.commissionCode, prefs.postTitle)
        }
    }
}

class CoursesFragment : TabFragment(R.string.nav_courses)
class PracticeFragment : TabFragment(R.string.nav_practice)
class ProfileFragment : TabFragment(R.string.nav_profile)
