package com.shahacademy.app.ui.home.fragments.adapters

import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.data.model.response.home.Subject
import com.shahacademy.app.databinding.ItemLectureBinding
import com.shahacademy.app.ui.extensions.drawableByName

class LectureAdapter : BaseAdapter<Subject, ItemLectureBinding>(ItemLectureBinding::inflate) {

    override fun bind(binding: ItemLectureBinding, item: Subject) {
        binding.tvName.text = item.name
        binding.tvTeacher.text = item.teacher
        binding.tvCode.text = item.badge
        binding.ivTeacher.setImageResource(binding.root.context.drawableByName(item.image))
    }
}
