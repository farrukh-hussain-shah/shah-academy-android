package com.shahacademy.app.ui.home.fragments

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.databinding.FragmentPlaceholderBinding

abstract class TabFragment(@StringRes private val title: Int) :
    BaseFragment<FragmentPlaceholderBinding>(FragmentPlaceholderBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.setText(title)
    }
}

class ProfileFragment : TabFragment(R.string.nav_profile)
