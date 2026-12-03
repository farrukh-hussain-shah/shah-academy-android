package com.shahacademy.app.ui.home.fragments.adapters

import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.home.Subject
import com.shahacademy.app.databinding.ItemSubjectBinding
import com.shahacademy.app.ui.extensions.drawableByName

class SubjectAdapter : BaseAdapter<Subject, ItemSubjectBinding>(ItemSubjectBinding::inflate) {

    override fun bind(binding: ItemSubjectBinding, item: Subject) {
        binding.tvName.text = item.name
        binding.ivIcon.setImageResource(binding.root.context.drawableByName(item.icon))
    }
}
