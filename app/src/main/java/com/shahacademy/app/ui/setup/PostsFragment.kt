package com.shahacademy.app.ui.setup

import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.data.viewmodel.SetupViewModel
import com.shahacademy.app.databinding.FragmentPostsBinding
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.visibleOrGone
import kotlinx.coroutines.launch

class PostsFragment : BaseFragment<FragmentPostsBinding>(FragmentPostsBinding::inflate) {

    private val viewModel: SetupViewModel by activityViewModels()
    private val adapter = PostAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val commission = viewModel.commission.value
        val allPosts = commission?.posts.orEmpty()

        binding.tvStep.text = getString(R.string.step_of, 2, 3)
        binding.tvBody.text = getString(R.string.posts_body, commission?.code.orEmpty())
        binding.rvPosts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPosts.adapter = adapter
        (binding.rvPosts.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
        adapter.select(viewModel.post.value?.id)
        adapter.setItems(allPosts)
        adapter.setOnItemClickListener { item, _ ->
            binding.etSearch.hideKeyboard()
            viewModel.post.value = item
        }

        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString()?.trim().orEmpty()
            val filtered = if (query.isEmpty()) allPosts else allPosts.filter { it.title.contains(query, ignoreCase = true) }
            adapter.setItems(filtered)
            binding.tvEmpty.visibleOrGone(filtered.isEmpty())
        }
        binding.rvPosts.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) binding.etSearch.hideKeyboard()
            }
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.post.collect { adapter.select(it?.id) }
            }
        }
    }
}
