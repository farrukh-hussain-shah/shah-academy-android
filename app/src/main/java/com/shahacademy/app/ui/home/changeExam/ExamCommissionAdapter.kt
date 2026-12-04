package com.shahacademy.app.ui.home.changeExam

import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.databinding.ItemExamCommissionBinding

class ExamCommissionAdapter : BaseAdapter<Commission, ItemExamCommissionBinding>(ItemExamCommissionBinding::inflate) {

    var selectedId: Int? = null
        private set

    fun select(id: Int?) {
        val old = items.indexOfFirst { it.id == selectedId }
        selectedId = id
        val new = items.indexOfFirst { it.id == id }
        if (old >= 0) notifyItemChanged(old, PAYLOAD_SELECT)
        if (new >= 0) notifyItemChanged(new, PAYLOAD_SELECT)
    }

    fun positionOf(id: Int?) = items.indexOfFirst { it.id == id }

    override fun bind(binding: ItemExamCommissionBinding, item: Commission) {
        val ctx = binding.root.context
        val selected = item.id == selectedId
        binding.tvCode.text = item.code
        binding.tvCode.typeface = ResourcesCompat.getFont(ctx, if (selected) R.font.font_semi_bold else R.font.font_medium)
        binding.tvCode.setTextColor(if (selected) ContextCompat.getColor(ctx, R.color.primary) else 0xFF374151.toInt())
    }

    companion object {
        const val PAYLOAD_SELECT = "select"
    }
}
