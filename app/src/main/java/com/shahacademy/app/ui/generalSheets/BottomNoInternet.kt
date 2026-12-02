package com.shahacademy.app.ui.generalSheets

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseBottomSheetDialogFragment
import com.shahacademy.app.databinding.BottomNoInternetBinding
import com.shahacademy.app.ui.extensions.setLoading
import com.shahacademy.app.utils.NetworkUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BottomNoInternet : BaseBottomSheetDialogFragment<BottomNoInternetBinding>(
    BottomNoInternetBinding::inflate,
    isBorderless = true,
    isNonDismissible = true
) {
    private var isChecking = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnTryAgain.setOnClickListener { if (!isChecking) performCheck() }
    }

    private fun performCheck() {
        isChecking = true
        binding.btnTryAgain.setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            var connected = false
            for (attempt in 1..10) {
                if (NetworkUtils.isNetworkAvailable(requireContext())) {
                    connected = true
                    break
                }
                delay(500)
            }
            isChecking = false
            binding.btnTryAgain.setLoading(false)
            if (connected) dismiss()
            else Toast.makeText(requireContext(), R.string.still_no_internet_connection, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val TAG = "BottomNoInternet"
    }
}
