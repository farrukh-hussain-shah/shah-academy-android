package com.shahacademy.app.ui.home.changeExam

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseBottomSheetDialogFragment
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.data.model.response.onboarding.Post
import com.shahacademy.app.data.viewmodel.ChangeExamViewModel
import com.shahacademy.app.databinding.BottomChangeExamBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.Haptic
import com.shahacademy.app.ui.extensions.dp
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.launch

class ChangeExamSheet : BaseBottomSheetDialogFragment<BottomChangeExamBinding>(
    BottomChangeExamBinding::inflate,
    isBorderless = true
) {
    private val viewModel: ChangeExamViewModel by viewModels()
    private val commissionAdapter = ExamCommissionAdapter()
    private val postAdapter = ExamPostAdapter()
    private var commissions: List<Commission> = emptyList()
    private var heightAnimator: ValueAnimator? = null

    private val commission: Commission? get() = commissions.firstOrNull { it.id == viewModel.commissionId }
    private val post: Post? get() = commission?.posts?.firstOrNull { it.id == viewModel.postId }
    private val pendingPost: Post? get() = commission?.posts?.firstOrNull { it.id == viewModel.pendingPostId }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.commissionId == null) {
            viewModel.commissionId = prefs.commissionId
            viewModel.postId = prefs.postId
        }

        binding.rvCommissions.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.rvCommissions.itemAnimator = null
        binding.rvCommissions.adapter = commissionAdapter
        commissionAdapter.setOnItemClickListener { item, _ -> selectCommission(item) }

        binding.rvPosts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPosts.itemAnimator = null
        binding.rvPosts.adapter = postAdapter
        postAdapter.setOnItemClickListener { item, _ -> pickPost(item) }

        binding.btnClose.setDebouncedClickListener { it.haptic(); dismiss() }
        binding.btnClosePosts.setDebouncedClickListener { it.haptic(); dismiss() }
        binding.fieldPost.setDebouncedClickListener {
            it.haptic()
            showPosts(true)
        }
        binding.btnBack.setDebouncedClickListener {
            it.haptic()
            viewModel.pendingPostId?.let { id -> viewModel.postId = id }
            showPosts(false)
        }
        binding.btnSave.setDebouncedClickListener { save() }
        binding.btnSavePost.setDebouncedClickListener {
            viewModel.postId = viewModel.pendingPostId
            save()
        }
        binding.etSearch.doAfterTextChanged { filterPosts() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { res ->
                    if (res is Resource.Success && commissions.isEmpty()) bind(res.data.commissions.orEmpty())
                }
            }
        }
    }

    private fun bind(list: List<Commission>) {
        commissions = list
        if (commission == null) {
            viewModel.commissionId = list.firstOrNull()?.id
            viewModel.postId = null
        }
        commissionAdapter.setItems(list)
        commissionAdapter.select(viewModel.commissionId)
        binding.rvCommissions.post { moveIndicator(animate = false) }
        renderExamPage()
        if (viewModel.showingPosts) {
            renderPostsPage()
            binding.pageExam.isVisible = false
            binding.pagePosts.isVisible = true
            binding.pagePosts.updateLayoutParams { height = postsPageHeight() }
        }
    }

    private fun selectCommission(item: Commission) {
        if (item.id == viewModel.commissionId) return
        binding.root.haptic(Haptic.TICK)
        viewModel.commissionId = item.id
        viewModel.postId = if (item.id == prefs.commissionId) prefs.postId else null
        commissionAdapter.select(item.id)
        moveIndicator(animate = true)
        renderExamPage()
    }

    private fun moveIndicator(animate: Boolean) {
        val position = commissionAdapter.positionOf(viewModel.commissionId)
        val cell = binding.rvCommissions.layoutManager?.findViewByPosition(position) ?: return
        val inset = 1.5f.dp
        val indicator = binding.indicator
        val width = (cell.width - inset * 2).toInt()
        val x = cell.left + inset
        val y = cell.top + (cell.height - indicator.height) / 2f
        if (!animate || indicator.alpha == 0f) {
            indicator.updateLayoutParams { this.width = width }
            indicator.translationX = x
            indicator.translationY = y
            indicator.animate().alpha(1f).setDuration(if (animate) 180 else 0).start()
            return
        }
        indicator.animate().translationX(x).translationY(y).setDuration(300).setInterpolator(EaseOut).start()
    }

    private fun renderExamPage() {
        val c = commission ?: return
        val p = post
        binding.tvCommissionName.text = c.name
        if (p != null) {
            binding.tvPost.text = p.title
            binding.tvPost.setTextColor(ContextCompat.getColor(requireContext(), R.color.textColor))
        } else {
            binding.tvPost.text = getString(R.string.select_post, c.code)
            binding.tvPost.setTextColor(ContextCompat.getColor(requireContext(), R.color.textHint))
        }
        binding.btnSave.isEnabled = p != null && (c.id != prefs.commissionId || p.id != prefs.postId)
    }

    private fun renderPostsPage() {
        val c = commission ?: return
        binding.tvPostsTitle.text = getString(R.string.commission_posts, c.code)
        postAdapter.select(viewModel.pendingPostId)
        filterPosts()
        renderSavePost()
    }

    private fun filterPosts() {
        val query = binding.etSearch.text?.toString().orEmpty().trim()
        val list = commission?.posts.orEmpty().filter { query.isEmpty() || it.title.contains(query, ignoreCase = true) }
        postAdapter.setItems(list)
        binding.tvNoPosts.isVisible = list.isEmpty()
    }

    private fun pickPost(item: Post) {
        if (item.id == viewModel.pendingPostId) return
        binding.root.haptic(Haptic.TICK)
        viewModel.pendingPostId = item.id
        postAdapter.select(item.id)
        renderSavePost()
    }

    private fun renderSavePost() {
        val c = commission ?: return
        val p = pendingPost
        binding.btnSavePost.text = if (p != null) getString(R.string.save_exam, c.code, p.title) else getString(R.string.save)
        binding.btnSavePost.isEnabled = p != null && (c.id != prefs.commissionId || p.id != prefs.postId)
    }

    private fun showPosts(show: Boolean) {
        if (viewModel.showingPosts == show) return
        viewModel.showingPosts = show
        if (show) {
            viewModel.pendingPostId = viewModel.postId
            binding.etSearch.setText("")
            renderPostsPage()
            binding.rvPosts.scrollToPosition(0)
        } else {
            binding.etSearch.hideKeyboard()
            renderExamPage()
        }

        val outgoing = if (show) binding.pageExam else binding.pagePosts
        val incoming = if (show) binding.pagePosts else binding.pageExam
        val pages = binding.pages
        val from = pages.height
        val shift = pages.width * 0.18f * if (show) 1 else -1

        if (show) {
            incoming.updateLayoutParams { height = postsPageHeight() }
        } else {
            incoming.updateLayoutParams { height = ViewGroup.LayoutParams.WRAP_CONTENT }
        }
        incoming.measure(
            View.MeasureSpec.makeMeasureSpec(pages.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val to = if (show) postsPageHeight() else incoming.measuredHeight

        outgoing.animate().cancel()
        incoming.animate().cancel()
        outgoing.animate().alpha(0f).translationX(-shift).setDuration(160).withEndAction {
            outgoing.isVisible = false
            outgoing.alpha = 1f
            outgoing.translationX = 0f
        }.start()
        incoming.alpha = 0f
        incoming.translationX = shift
        incoming.isVisible = true
        incoming.animate().alpha(1f).translationX(0f).setStartDelay(90).setDuration(300).setInterpolator(EaseOut).start()

        heightAnimator?.cancel()
        pages.updateLayoutParams { height = from }
        heightAnimator = ValueAnimator.ofInt(from, to).apply {
            duration = 340
            interpolator = EaseOut
            addUpdateListener { pages.updateLayoutParams { height = it.animatedValue as Int } }
            doOnEndCompat { pages.updateLayoutParams { height = ViewGroup.LayoutParams.WRAP_CONTENT } }
            start()
        }
    }

    private fun postsPageHeight(): Int {
        val design = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._498sdp)
        val screen = (resources.displayMetrics.heightPixels * 0.82f).toInt()
        return minOf(design, screen)
    }

    private fun save() {
        val c = commission ?: return
        val p = post ?: return
        binding.root.haptic(Haptic.SUCCESS)
        binding.etSearch.hideKeyboard()
        prefs.commissionId = c.id
        prefs.commissionCode = c.code
        prefs.postId = p.id
        prefs.postTitle = p.title
        setFragmentResult(RESULT_KEY, bundleOf(KEY_CODE to c.code, KEY_POST to p.title))
        dismiss()
    }

    override fun onDestroyView() {
        heightAnimator?.cancel()
        super.onDestroyView()
    }

    private fun ValueAnimator.doOnEndCompat(block: () -> Unit) {
        addListener(object : android.animation.AnimatorListenerAdapter() {
            private var cancelled = false
            override fun onAnimationCancel(animation: android.animation.Animator) {
                cancelled = true
            }

            override fun onAnimationEnd(animation: android.animation.Animator) {
                if (!cancelled) block()
            }
        })
    }

    companion object {
        const val TAG = "ChangeExamSheet"
        const val RESULT_KEY = "change_exam"
        const val KEY_CODE = "code"
        const val KEY_POST = "post"
    }
}
