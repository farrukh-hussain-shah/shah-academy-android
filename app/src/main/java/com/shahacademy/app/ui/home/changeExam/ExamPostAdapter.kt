package com.shahacademy.app.ui.home.changeExam

import android.view.animation.OvershootInterpolator
import androidx.core.content.res.ResourcesCompat
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapterWithDiffUtil
import com.shahacademy.app.data.model.response.onboarding.Post
import com.shahacademy.app.databinding.ItemExamPostBinding

class ExamPostAdapter : BaseAdapterWithDiffUtil<Post, ItemExamPostBinding>(ItemExamPostBinding::inflate) {

    var selectedId: Int? = null
        private set

    fun select(id: Int?) {
        val old = items.indexOfFirst { it.id == selectedId }
        selectedId = id
        val new = items.indexOfFirst { it.id == id }
        if (old >= 0) notifyItemChanged(old, PAYLOAD_SELECT)
        if (new >= 0) notifyItemChanged(new, PAYLOAD_SELECT)
    }

    override fun areItemsSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id

    override fun bind(binding: ItemExamPostBinding, item: Post) {
        binding.tvTitle.text = item.title
        applySelection(binding, item, animate = false)
    }

    override fun bindPayload(binding: ItemExamPostBinding, item: Post, payloads: List<Any>) {
        applySelection(binding, item, animate = true)
    }

    private fun applySelection(binding: ItemExamPostBinding, item: Post, animate: Boolean) {
        val selected = item.id == selectedId
        binding.tvTitle.typeface = ResourcesCompat.getFont(
            binding.root.context,
            if (selected) R.font.font_semi_bold else R.font.font_regular
        )
        val on = binding.ivRadioOn
        on.animate().cancel()
        if (!animate) {
            on.alpha = if (selected) 1f else 0f
            on.scaleX = 1f
            on.scaleY = 1f
            return
        }
        if (selected) {
            on.scaleX = 0.5f
            on.scaleY = 0.5f
            on.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(OvershootInterpolator(2.2f)).start()
        } else {
            on.animate().alpha(0f).scaleX(0.6f).scaleY(0.6f).setDuration(160).start()
        }
    }

    companion object {
        const val PAYLOAD_SELECT = "select"
    }
}
