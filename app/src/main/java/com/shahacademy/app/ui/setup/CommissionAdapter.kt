package com.shahacademy.app.ui.setup

import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.databinding.ItemCommissionBinding
import com.shahacademy.app.ui.extensions.drawableByName

class CommissionAdapter : BaseAdapter<Commission, ItemCommissionBinding>(ItemCommissionBinding::inflate) {

    private var selectedId: Int? = null

    override fun bind(binding: ItemCommissionBinding, item: Commission) {
        val ctx = binding.root.context
        binding.ivLogo.setImageResource(ctx.drawableByName(item.logo))
        binding.tvCode.text = item.code
        binding.tvName.text = item.name
        SelectionStyle.apply(binding.card, binding.ivRadioOn, item.id == selectedId, animate = false)
    }

    override fun bindPayload(binding: ItemCommissionBinding, item: Commission, payloads: List<Any>) {
        SelectionStyle.apply(binding.card, binding.ivRadioOn, item.id == selectedId, animate = true)
    }

    fun select(id: Int?) {
        if (id == selectedId) return
        val old = items.indexOfFirst { it.id == selectedId }
        selectedId = id
        val new = items.indexOfFirst { it.id == id }
        if (old >= 0) notifyItemChanged(old, SelectionStyle.PAYLOAD)
        if (new >= 0) notifyItemChanged(new, SelectionStyle.PAYLOAD)
    }
}
