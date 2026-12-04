package com.shahacademy.app.ui.home.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.data.viewmodel.CoursesViewModel
import com.shahacademy.app.databinding.FragmentCoursesBinding
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.home.fragments.adapters.LectureAdapter
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class CoursesFragment : BaseFragment<FragmentCoursesBinding>(FragmentCoursesBinding::inflate) {

    private val viewModel: CoursesViewModel by viewModels()
    private val adapter = LectureAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val top = binding.content.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.content) { v, insets ->
            v.updatePadding(top = top + insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets
        }

        binding.rvLectures.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvLectures.adapter = adapter
        adapter.setOnItemClickListener { _, _ ->
            binding.root.haptic()
            Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.lectures.collect { res ->
                    when (res) {
                        is Resource.Success -> adapter.setItems(res.data.subjects.orEmpty().sortedBy { it.position })
                        is Resource.Error -> Toast.makeText(requireContext(), R.string.something_wrong, Toast.LENGTH_SHORT).show()
                        is Resource.Loading -> Unit
                    }
                }
            }
        }
    }
}
