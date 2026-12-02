package com.shahacademy.app.ui.setup

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.data.viewmodel.SetupViewModel
import com.shahacademy.app.databinding.FragmentCommissionBinding
import com.shahacademy.app.ui.extensions.fadeIn
import com.shahacademy.app.ui.extensions.fadeOut
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class CommissionFragment : BaseFragment<FragmentCommissionBinding>(FragmentCommissionBinding::inflate) {

    private val viewModel: SetupViewModel by activityViewModels()
    private val adapter = CommissionAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvStep.text = getString(R.string.step_of, 1, 3)
        binding.rvCommissions.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvCommissions.adapter = adapter
        (binding.rvCommissions.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        adapter.setOnItemClickListener { item, _ -> viewModel.selectCommission(item) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.data.collect { res ->
                        when (res) {
                            is Resource.Loading -> binding.loader.fadeIn()
                            is Resource.Success -> {
                                binding.loader.fadeOut()
                                if (adapter.itemCount == 0) {
                                    adapter.select(viewModel.commission.value?.id)
                                    adapter.setItems(res.data.commissions.orEmpty())
                                    binding.rvCommissions.scheduleLayoutAnimation()
                                }
                            }
                            is Resource.Error -> {
                                binding.loader.fadeOut()
                                toast(getString(R.string.something_wrong))
                            }
                        }
                    }
                }
                launch { viewModel.commission.collect { adapter.select(it?.id) } }
            }
        }
    }
}
