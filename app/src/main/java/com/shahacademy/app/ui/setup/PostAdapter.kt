package com.shahacademy.app.ui.setup

import androidx.core.content.res.ResourcesCompat
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapterWithDiffUtil
import com.shahacademy.app.data.model.response.onboarding.Post
import com.shahacademy.app.databinding.ItemPostBinding

class PostAdapter : BaseAdapterWithDiffUtil<Post, ItemPostBinding>(ItemPostBinding::inflate) {

    private var selectedId: Int? = null

    override fun areItemsSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id

    override fun bind(binding: ItemPostBinding, item: Post) {
        binding.tvTitle.text = item.title
        applySelection(binding, item, animate = false)
    }

    override fun bindPayload(binding: ItemPostBinding, item: Post, payloads: List<Any>) {
        applySelection(binding, item, animate = true)
    }

    private fun applySelection(binding: ItemPostBinding, item: Post, animate: Boolean) {
        val selected = item.id == selectedId
        val font = if (selected) R.font.font_semi_bold else R.font.font_regular
        binding.tvTitle.typeface = ResourcesCompat.getFont(binding.root.context, font)
        SelectionStyle.apply(binding.card, binding.ivRadioOn, selected, animate)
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
