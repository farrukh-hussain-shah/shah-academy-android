package com.shahacademy.app.ui.home.fragments.adapters

import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.home.HomeBanner
import com.shahacademy.app.databinding.ItemBannerBinding
import com.shahacademy.app.ui.extensions.drawableByName

class BannerAdapter : BaseAdapter<HomeBanner, ItemBannerBinding>(ItemBannerBinding::inflate) {

    var onCtaClick: ((HomeBanner) -> Unit)? = null

    override fun bind(binding: ItemBannerBinding, item: HomeBanner) {
        binding.tvTitle.text = item.title
        binding.tvBody.text = item.body
        binding.btnCta.text = item.cta
        binding.ivIcon.setImageResource(binding.root.context.drawableByName(item.icon))
        binding.btnCta.setOnClickListener { onCtaClick?.invoke(item) }
    }
}
