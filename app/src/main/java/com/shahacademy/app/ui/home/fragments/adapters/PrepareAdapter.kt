package com.shahacademy.app.ui.home.fragments.adapters

import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.home.PrepareItem
import com.shahacademy.app.databinding.ItemPrepareBinding
import com.shahacademy.app.ui.extensions.drawableByName

class PrepareAdapter : BaseAdapter<PrepareItem, ItemPrepareBinding>(ItemPrepareBinding::inflate) {

    override fun bind(binding: ItemPrepareBinding, item: PrepareItem) {
        val danger = item.style == STYLE_DANGER
        binding.tvTitle.text = item.title
        binding.tvSubtitle.text = item.subtitle
        binding.ivIcon.setImageResource(binding.root.context.drawableByName(item.icon))
        binding.card.setBackgroundResource(if (danger) R.drawable.bg_card_danger else R.drawable.bg_card_outline)
        binding.iconBox.setBackgroundResource(if (danger) R.drawable.bg_icon_box_danger else R.drawable.bg_icon_box_lg)
    }

    companion object {
        private const val STYLE_DANGER = "danger"
    }
}
