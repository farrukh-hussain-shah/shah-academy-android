package com.shahacademy.app.ui.setup

import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.onboarding.ReferralSource
import com.shahacademy.app.databinding.ItemSourceBinding
import com.shahacademy.app.ui.extensions.drawableByName

class SourceAdapter : BaseAdapter<ReferralSource, ItemSourceBinding>(ItemSourceBinding::inflate) {

    private var selectedId: String? = null

    override fun bind(binding: ItemSourceBinding, item: ReferralSource) {
        binding.ivIcon.setImageResource(binding.root.context.drawableByName(item.icon))
        binding.tvTitle.text = item.title
        binding.tvSubtitle.text = item.subtitle
        applySelection(binding, item, animate = false)
    }

    override fun bindPayload(binding: ItemSourceBinding, item: ReferralSource, payloads: List<Any>) {
        applySelection(binding, item, animate = true)
    }

    private fun applySelection(binding: ItemSourceBinding, item: ReferralSource, animate: Boolean) {
        val selected = item.id == selectedId
        binding.iconBox.setBackgroundResource(if (selected) R.drawable.bg_tile_white_sm else R.drawable.bg_icon_box)
        SelectionStyle.apply(binding.card, binding.ivRadioOn, selected, animate, idleStroke = R.color.border)
    }

    fun select(id: String?) {
        if (id == selectedId) return
        val old = items.indexOfFirst { it.id == selectedId }
        selectedId = id
        val new = items.indexOfFirst { it.id == id }
        if (old >= 0) notifyItemChanged(old, SelectionStyle.PAYLOAD)
        if (new >= 0) notifyItemChanged(new, SelectionStyle.PAYLOAD)
    }
}
