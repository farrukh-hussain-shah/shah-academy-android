package com.shahacademy.app.ui.home.fragments

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.data.model.response.profile.UserProfileResponse
import com.shahacademy.app.data.viewmodel.ProfileViewModel
import com.shahacademy.app.databinding.FragmentProfileBinding
import com.shahacademy.app.databinding.ItemProfileMenuBinding
import com.shahacademy.app.ui.auth.AuthActivity
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.extensions.showToastCard
import com.shahacademy.app.ui.profile.EditProfileActivity
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class ProfileFragment : BaseFragment<FragmentProfileBinding>(FragmentProfileBinding::inflate) {

    private val viewModel: ProfileViewModel by viewModels()

    private val editProfile = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.load()
        if (result.resultCode == Activity.RESULT_OK) {
            val nav = requireActivity().findViewById<View>(R.id.bottomNavigation)
            requireActivity().showToastCard(
                getString(R.string.profile_updated),
                getString(R.string.profile_updated_body),
                bottomOffset = nav?.height ?: 0
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val top = binding.header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.header) { v, insets ->
            v.updatePadding(top = top + insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets
        }

        binding.btnUpgrade.setDebouncedClickListener {
            it.haptic()
            comingSoon()
        }
        binding.menuView.setup(R.drawable.ic_pf_user, R.string.view_profile) {
            editProfile.launch(Intent(requireContext(), EditProfileActivity::class.java))
        }
        binding.menuShare.setup(R.drawable.ic_pf_share, R.string.share_app) { shareApp() }
        binding.menuRate.setup(R.drawable.ic_pf_star, R.string.rate_us) { rateApp() }
        binding.menuReport.setup(R.drawable.ic_pf_alert, R.string.report_problem) { comingSoon() }
        binding.menuLogout.setup(R.drawable.ic_pf_logout, R.string.log_out) { confirmLogout() }
        binding.menuLogout.tile.setBackgroundResource(R.drawable.bg_pf_tile_red)
        binding.menuLogout.tvLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.logout))
        binding.menuLogout.ivChevron.isVisible = false

        viewModel.load()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collect { res ->
                    if (res is Resource.Success) bind(res.data)
                }
            }
        }
    }

    private fun bind(profile: UserProfileResponse) {
        binding.tvName.text = profile.name.orEmpty().ifBlank { getString(R.string.app_name) }
        binding.tvInitials.text = profile.initials
        val code = profile.commissionCode
        val post = profile.postTitle
        binding.tvExam.isVisible = !code.isNullOrBlank() && !post.isNullOrBlank()
        binding.tvExam.text = getString(R.string.exam_pill, code.orEmpty(), post.orEmpty())
        val avatar = profile.avatarUrl
        binding.ivAvatar.isVisible = !avatar.isNullOrBlank()
        binding.tvInitials.isVisible = avatar.isNullOrBlank()
        if (!avatar.isNullOrBlank()) Glide.with(this).load(avatar).circleCrop().into(binding.ivAvatar)
    }

    private fun ItemProfileMenuBinding.setup(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit) {
        ivIcon.setImageResource(icon)
        tvLabel.setText(label)
        root.setDebouncedClickListener {
            it.haptic()
            onClick()
        }
    }

    private fun storeUrl() = "https://play.google.com/store/apps/details?id=${requireContext().packageName}"

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_app_text, storeUrl()))
        startActivity(Intent.createChooser(intent, getString(R.string.share_app)))
    }

    private fun rateApp() {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${requireContext().packageName}"))
        try {
            startActivity(market)
        } catch (e: ActivityNotFoundException) {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(storeUrl()))) }
        }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.log_out_title)
            .setMessage(R.string.log_out_body)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.log_out) { _, _ -> logout() }
            .show()
    }

    private fun logout() {
        prefs.isLoggedIn = false
        prefs.authToken = ""
        val intent = Intent(requireContext(), AuthActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
    }

    private fun comingSoon() = Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
}
