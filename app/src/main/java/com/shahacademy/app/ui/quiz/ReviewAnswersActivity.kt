package com.shahacademy.app.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.response.quiz.McqQuestion
import com.shahacademy.app.databinding.ActivityReviewAnswersBinding
import com.shahacademy.app.databinding.ItemReviewBinding
import com.shahacademy.app.ui.extensions.Haptic
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener

class ReviewAnswersActivity : BaseActivity<ActivityReviewAnswersBinding>(ActivityReviewAnswersBinding::inflate) {

    private val adapter = ReviewAdapter { position ->
        openQuestion(position)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.btnBack.setDebouncedClickListener { it.haptic(); finish() }
        binding.rvReview.layoutManager = LinearLayoutManager(this)
        binding.rvReview.adapter = adapter

        val questions = QuizSession.questions
        val semiBold = ResourcesCompat.getFont(this, R.font.font_semi_bold)
        val medium = ResourcesCompat.getFont(this, R.font.font_medium)
        val filters = listOf(
            Triple(R.id.filter_all, getString(R.string.filter_all, questions.size)) { _: McqQuestion -> true },
            Triple(R.id.filter_incorrect, getString(R.string.filter_incorrect, QuizSession.incorrectCount)) { q: McqQuestion -> QuizSession.isIncorrect(q) },
            Triple(R.id.filter_skipped, getString(R.string.filter_skipped, QuizSession.skippedCount)) { q: McqQuestion -> QuizSession.isSkipped(q) },
            Triple(R.id.filter_flagged, getString(R.string.filter_flagged, QuizSession.flaggedCount)) { q: McqQuestion -> q.id in QuizSession.flagged }
        )
        val inflater = LayoutInflater.from(this)
        filters.forEachIndexed { i, (id, label, predicate) ->
            val chip = inflater.inflate(R.layout.view_filter_chip, binding.chips, false) as Chip
            chip.id = id
            chip.text = label
            chip.isChecked = i == 0
            chip.typeface = if (i == 0) semiBold else medium
            chip.setOnCheckedChangeListener { _, checked ->
                chip.typeface = if (checked) semiBold else medium
                if (checked) {
                    chip.haptic(Haptic.TICK)
                    adapter.submitList(questions.filter(predicate))
                }
            }
            binding.chips.addView(chip)
        }
        adapter.submitList(questions)
    }

    private fun openQuestion(position: Int) {
        val ids = adapter.currentList.map { it.id }
        startActivity(ReviewQuestionActivity.intent(this, ids, position))
        applyOpenTransition()
    }

    private class ReviewAdapter(private val onClick: (Int) -> Unit) : ListAdapter<McqQuestion, ReviewAdapter.Holder>(Diff) {

        class Holder(val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val holder = Holder(ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            holder.binding.card.setDebouncedClickListener {
                val position = holder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    it.haptic()
                    onClick(position)
                }
            }
            return holder
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val q = getItem(position)
            val b = holder.binding
            val ctx = b.root.context
            b.tvNumber.text = ctx.getString(R.string.question_n, q.position)
            b.ivFlag.isVisible = q.id in QuizSession.flagged
            b.tvQuestion.text = q.text

            val correct = q.option(q.correctKey)
            b.tvCorrect.text = "${q.correctKey}. ${correct?.text.orEmpty()}"

            val yourKey = QuizSession.answers[q.id]
            when {
                yourKey == null -> {
                    b.rowYour.setBackgroundResource(R.drawable.bg_answer_none)
                    b.ivYour.setImageResource(R.drawable.ic_minus_gray)
                    b.tvYourLabel.setTextColor(ContextCompat.getColor(ctx, R.color.textMuted))
                    b.tvYour.setTextColor(ContextCompat.getColor(ctx, R.color.textMuted))
                    b.tvYour.text = ctx.getString(R.string.not_attempted)
                }
                yourKey == q.correctKey -> {
                    b.rowYour.setBackgroundResource(R.drawable.bg_answer_right)
                    b.ivYour.setImageResource(R.drawable.ic_check_correct)
                    b.tvYourLabel.setTextColor(0xFF1E7A55.toInt())
                    b.tvYour.setTextColor(0xFF0F6B4F.toInt())
                    b.tvYour.text = "$yourKey. ${q.option(yourKey)?.text.orEmpty()}"
                }
                else -> {
                    b.rowYour.setBackgroundResource(R.drawable.bg_answer_wrong)
                    b.ivYour.setImageResource(R.drawable.ic_x_red)
                    b.tvYourLabel.setTextColor(0xFFB42318.toInt())
                    b.tvYour.setTextColor(0xFFB42318.toInt())
                    b.tvYour.text = "$yourKey. ${q.option(yourKey)?.text.orEmpty()}"
                }
            }
        }

        private object Diff : DiffUtil.ItemCallback<McqQuestion>() {
            override fun areItemsTheSame(oldItem: McqQuestion, newItem: McqQuestion) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: McqQuestion, newItem: McqQuestion) = oldItem == newItem
        }
    }
}
