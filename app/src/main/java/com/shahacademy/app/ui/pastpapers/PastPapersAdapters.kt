package com.shahacademy.app.ui.pastpapers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shahacademy.app.R
import com.shahacademy.app.data.model.response.home.PastPaper
import com.shahacademy.app.databinding.ItemPaperBinding
import com.shahacademy.app.databinding.ItemPastPapersHeaderBinding
import com.shahacademy.app.databinding.ItemYearHeaderBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed class PaperRow(val key: String) {
    data class Year(val year: Int, val count: Int) : PaperRow("y$year")
    data class Paper(val paper: PastPaper, val year: Int, val postTitle: String) : PaperRow("p${paper.id}")
}

class PastPapersHeaderAdapter(
    private val onBind: (ItemPastPapersHeaderBinding) -> Unit
) : RecyclerView.Adapter<PastPapersHeaderAdapter.Holder>() {

    class Holder(val binding: ItemPastPapersHeaderBinding) : RecyclerView.ViewHolder(binding.root)

    private var bound = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemPastPapersHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        if (!bound) {
            bound = true
            onBind(holder.binding)
        }
    }

    override fun getItemCount() = 1
}

class PaperRowsAdapter(
    private val onPaperClick: (PaperRow.Paper) -> Unit
) : ListAdapter<PaperRow, RecyclerView.ViewHolder>(Diff) {

    class YearHolder(val binding: ItemYearHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    class PaperHolder(val binding: ItemPaperBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int) = if (getItem(position) is PaperRow.Year) TYPE_YEAR else TYPE_PAPER

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_YEAR) YearHolder(ItemYearHeaderBinding.inflate(inflater, parent, false))
        else PaperHolder(ItemPaperBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val ctx = holder.itemView.context
        when (val row = getItem(position)) {
            is PaperRow.Year -> (holder as YearHolder).binding.apply {
                tvYear.text = row.year.toString()
                tvCount.text = ctx.getString(R.string.papers_count, row.count)
            }
            is PaperRow.Paper -> (holder as PaperHolder).binding.apply {
                tvTitle.text = ctx.getString(R.string.paper_title, row.paper.position)
                tvSubtitle.text = "${row.postTitle}  •  ${dateLabel(row.paper.examDate, row.year)}"
                card.setOnClickListener { onPaperClick(row) }
            }
        }
    }

    private fun dateLabel(date: String?, year: Int): String =
        runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)) }
            .getOrNull() ?: year.toString()

    private object Diff : DiffUtil.ItemCallback<PaperRow>() {
        override fun areItemsTheSame(oldItem: PaperRow, newItem: PaperRow) = oldItem.key == newItem.key
        override fun areContentsTheSame(oldItem: PaperRow, newItem: PaperRow) = oldItem == newItem
    }

    companion object {
        private const val TYPE_YEAR = 1
        private const val TYPE_PAPER = 2
    }
}
