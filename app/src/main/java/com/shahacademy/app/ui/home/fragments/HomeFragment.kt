package com.shahacademy.app.ui.home.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseFragment
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.viewmodel.HomeViewModel
import com.shahacademy.app.databinding.FragmentHomeBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.extensions.showToastCard
import com.shahacademy.app.ui.home.changeExam.ChangeExamSheet
import com.shahacademy.app.ui.home.fragments.adapters.BannerAdapter
import com.shahacademy.app.ui.home.fragments.adapters.PrepareAdapter
import com.shahacademy.app.ui.home.fragments.adapters.SubjectAdapter
import com.shahacademy.app.ui.pastpapers.PastPapersActivity
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    private val viewModel: HomeViewModel by viewModels()
    private val bannerAdapter = BannerAdapter()
    private val subjectAdapter = SubjectAdapter()
    private val prepareAdapter = PrepareAdapter()
    private var autoScroll: Job? = null
    private var bound = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val headerTop = binding.header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.header) { v, insets ->
            v.updatePadding(top = headerTop + insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets
        }

        renderExam()
        binding.pillCommission.setDebouncedClickListener {
            it.haptic()
            if (childFragmentManager.findFragmentByTag(ChangeExamSheet.TAG) == null) {
                ChangeExamSheet().show(childFragmentManager, ChangeExamSheet.TAG)
            }
        }
        childFragmentManager.setFragmentResultListener(ChangeExamSheet.RESULT_KEY, viewLifecycleOwner) { _, result ->
            onExamChanged(result.getString(ChangeExamSheet.KEY_CODE).orEmpty(), result.getString(ChangeExamSheet.KEY_POST).orEmpty())
        }

        setupBanner()
        binding.rvSubjects.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvSubjects.adapter = subjectAdapter
        binding.rvPrepare.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvPrepare.adapter = prepareAdapter
        prepareAdapter.setOnItemClickListener { item, _ ->
            if (item.type == TYPE_PAST_PAPERS) start<PastPapersActivity>()
        }


        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.home.collect { res ->
                    when (res) {
                        is Resource.Success -> bind(res.data)
                        is Resource.Error -> toast(getString(R.string.something_wrong))
                        is Resource.Loading -> Unit
                    }
                }
            }
        }
    }

    private fun renderExam() {
        binding.tvCommission.text = if (prefs.commissionCode.isNotBlank()) {
            getString(R.string.commission_post, prefs.commissionCode, prefs.postTitle)
        } else {
            getString(R.string.app_name)
        }
    }

    private fun onExamChanged(code: String, post: String) {
        val pill = binding.pillCommission
        pill.animate().cancel()
        pill.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).setDuration(140).withEndAction {
            if (view == null) return@withEndAction
            renderExam()
            pill.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EaseOut).start()
        }.start()
        val nav = requireActivity().findViewById<View>(R.id.bottomNavigation)
        requireActivity().showToastCard(
            getString(R.string.exam_changed, code, post),
            getString(R.string.exam_changed_body),
            bottomOffset = nav?.height ?: 0
        )
    }

    private fun setupBanner() = with(binding.vpBanner) {
        adapter = bannerAdapter
        offscreenPageLimit = 1
        (getChildAt(0) as? androidx.recyclerview.widget.RecyclerView)?.overScrollMode = View.OVER_SCROLL_NEVER
        setPageTransformer { page, position ->
            val a = abs(position).coerceAtMost(1f)
            page.alpha = 1f - 0.5f * a
            page.scaleY = 1f - 0.06f * a
        }
        registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.dots.select(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                if (state == ViewPager2.SCROLL_STATE_DRAGGING) restartAutoScroll()
            }
        })
    }

    private fun bind(data: HomeResponse) {
        if (bound) return
        bound = true
        val banners = data.banners.orEmpty().sortedBy { it.position }
        bannerAdapter.setItems(banners)
        binding.dots.setCount(banners.size)
        binding.dots.select(binding.vpBanner.currentItem)
        subjectAdapter.setItems(data.subjects.orEmpty().sortedBy { it.position })
        prepareAdapter.setItems(data.prepare.orEmpty().sortedBy { it.position })
        restartAutoScroll()
    }

    private fun restartAutoScroll() {
        autoScroll?.cancel()
        autoScroll = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(AUTO_SCROLL_MS)
                val count = bannerAdapter.itemCount
                if (count > 1 && isViewResumed()) {
                    binding.vpBanner.setCurrentItem((binding.vpBanner.currentItem + 1) % count, true)
                }
            }
        }
    }

    private fun isViewResumed() = viewLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    override fun onCreateAnimation(transit: Int, enter: Boolean, nextAnim: Int): android.view.animation.Animation? =
        if (nextAnim == 0) null else com.shahacademy.app.ui.home.TabTransition.create(requireContext(), enter)

    override fun onDestroyView() {
        autoScroll?.cancel()
        bound = false
        super.onDestroyView()
    }

    companion object {
        private const val AUTO_SCROLL_MS = 4500L
        private const val TYPE_PAST_PAPERS = "PAST_PAPERS"
    }
}
