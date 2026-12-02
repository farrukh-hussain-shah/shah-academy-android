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
import com.shahacademy.app.databinding.FragmentHearAboutBinding
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class HearAboutFragment : BaseFragment<FragmentHearAboutBinding>(FragmentHearAboutBinding::inflate) {

    private val viewModel: SetupViewModel by activityViewModels()
    private val adapter = SourceAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvStep.text = getString(R.string.step_of, 3, 3)
        val sources = (viewModel.data.value as? Resource.Success)?.data?.referralSources.orEmpty()

        binding.rvSources.layoutManager = GridLayoutManager(requireContext(), 2).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int) =
                    if (sources.size % 2 == 1 && position == sources.lastIndex) 2 else 1
            }
        }
        binding.rvSources.adapter = adapter
        (binding.rvSources.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        adapter.select(viewModel.source.value?.id)
        adapter.setItems(sources)
        adapter.setOnItemClickListener { item, _ -> viewModel.source.value = item }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.source.collect { adapter.select(it?.id) }
            }
        }
    }
}
