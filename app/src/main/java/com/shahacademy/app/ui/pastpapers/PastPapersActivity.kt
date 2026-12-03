package com.shahacademy.app.ui.pastpapers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.response.pastpapers.PastPapersResponse
import com.shahacademy.app.data.viewmodel.PastPapersViewModel
import com.shahacademy.app.databinding.ActivityPastPapersBinding
import com.shahacademy.app.databinding.ItemPastPapersHeaderBinding
import com.shahacademy.app.ui.extensions.drawableByName
import com.shahacademy.app.ui.extensions.fadeOut
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.utils.Resource
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PastPapersActivity : BaseActivity<ActivityPastPapersBinding>(ActivityPastPapersBinding::inflate) {

    private val viewModel: PastPapersViewModel by viewModels()
    private var data: PastPapersResponse? = null
    private var header: ItemPastPapersHeaderBinding? = null
    private val rowsAdapter = PaperRowsAdapter { row ->
        start<PaperDetailActivity> { putExtra(PaperDetailActivity.EXTRA_PAPER_ID, row.paper.id) }
    }
    private val headerAdapter = PastPapersHeaderAdapter { bindHeader(it) }
    private var firstRender = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.btnBack.setDebouncedClickListener { finish() }
        binding.rvPapers.layoutManager = LinearLayoutManager(this)
        binding.rvPapers.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) recyclerView.hideKeyboard()
            }
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.papers.collect { res ->
                        when (res) {
                            is Resource.Success -> onLoaded(res.data)
                            is Resource.Error -> {
                                binding.loader.fadeOut()
                                toast(getString(R.string.something_wrong))
                            }
                            is Resource.Loading -> Unit
                        }
                    }
                }
                launch {
                    combine(viewModel.selectedYear, viewModel.query) { year, query -> year to query }
                        .collect { (year, query) -> render(year, query) }
                }
            }
        }
    }

    private fun onLoaded(response: PastPapersResponse) {
        if (data != null) return
        data = response
        binding.loader.fadeOut()
        binding.rvPapers.layoutAnimation = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_rise)
        binding.rvPapers.adapter = ConcatAdapter(headerAdapter, rowsAdapter)
        render(viewModel.selectedYear.value, viewModel.query.value)
    }

    private fun bindHeader(b: ItemPastPapersHeaderBinding) {
        val response = data ?: return
        header = b
        val years = response.years.orEmpty().sortedBy { it.position }
        val total = years.sumOf { it.papers.orEmpty().size }
        val solved = years.sumOf { y -> y.papers.orEmpty().count { it.solved } }
        b.ivLogo.setImageResource(drawableByName(response.logo))
        b.tvPost.text = response.postTitle
        b.tvStats.text = getString(
            R.string.past_papers_stats, total, years.size,
            if (solved == total) getString(R.string.all_solved) else getString(R.string.solved_of, solved, total)
        )

        val inflater = LayoutInflater.from(this)
        val semiBold = ResourcesCompat.getFont(this, R.font.font_semi_bold)
        val medium = ResourcesCompat.getFont(this, R.font.font_medium)
        val chips = listOf<Int?>(null) + years.map { it.year }
        chips.forEach { year ->
            val chip = inflater.inflate(R.layout.view_year_chip, b.chips, false) as Chip
            chip.id = year ?: R.id.chip_all
            chip.text = year?.toString() ?: getString(R.string.all)
            chip.isChecked = year == viewModel.selectedYear.value
            chip.typeface = if (chip.isChecked) semiBold else medium
            chip.setOnCheckedChangeListener { _, checked ->
                chip.typeface = if (checked) semiBold else medium
                if (checked) viewModel.selectedYear.value = year
            }
            b.chips.addView(chip)
        }
        b.etSearch.setText(viewModel.query.value)
        b.etSearch.doAfterTextChanged { viewModel.query.value = it?.toString().orEmpty() }
    }

    private fun render(year: Int?, query: String) {
        val response = data ?: return
        val q = query.trim().lowercase()
        val rows = mutableListOf<PaperRow>()
        response.years.orEmpty().sortedBy { it.position }
            .filter { year == null || it.year == year }
            .forEach { y ->
                val papers = y.papers.orEmpty().sortedBy { it.position }.filter { p ->
                    q.isEmpty() || y.year.toString().contains(q) ||
                        "exam ${p.position}".contains(q) || p.title.lowercase().contains(q) ||
                        (p.examDate ?: "").contains(q)
                }
                if (papers.isNotEmpty()) {
                    rows += PaperRow.Year(y.year, papers.size)
                    papers.forEach { rows += PaperRow.Paper(it, y.year, response.postTitle) }
                }
            }
        rowsAdapter.submitList(rows) {
            if (firstRender) {
                firstRender = false
                binding.rvPapers.scheduleLayoutAnimation()
            }
        }
    }
}
