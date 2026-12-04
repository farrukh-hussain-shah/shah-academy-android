package com.shahacademy.app.ui.generalSheets

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.bundleOf
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.setFragmentResult
import androidx.recyclerview.widget.LinearLayoutManager
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseAdapter
import com.shahacademy.app.base.BaseBottomSheetDialogFragment
import com.shahacademy.app.databinding.BottomOptionsBinding
import com.shahacademy.app.databinding.ItemExamPostBinding
import com.shahacademy.app.ui.extensions.Haptic
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener

class BottomOptions : BaseBottomSheetDialogFragment<BottomOptionsBinding>(
    BottomOptionsBinding::inflate,
    isBorderless = true
) {
    private val adapter = OptionAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        val options = args.getStringArrayList(ARG_OPTIONS).orEmpty()
        binding.tvTitle.text = args.getString(ARG_TITLE)
        binding.btnClose.setDebouncedClickListener {
            it.haptic()
            dismiss()
        }
        binding.rvOptions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOptions.itemAnimator = null
        binding.rvOptions.adapter = adapter
        adapter.selected = args.getInt(ARG_SELECTED, -1)
        adapter.setItems(options)
        val maxHeight = (resources.displayMetrics.heightPixels * 0.6f).toInt()
        val rowHeight = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._44sdp) + resources.displayMetrics.density.toInt().coerceAtLeast(1)
        if (options.size * rowHeight > maxHeight) {
            binding.rvOptions.updateLayoutParams<ViewGroup.LayoutParams> { height = maxHeight }
            binding.rvOptions.scrollToPosition(adapter.selected.coerceAtLeast(0))
        }
        adapter.setOnItemClickListener { _, position ->
            binding.root.haptic(Haptic.TICK)
            adapter.select(position)
            setFragmentResult(args.getString(ARG_KEY).orEmpty(), bundleOf(KEY_INDEX to position))
            binding.root.postDelayed({ if (isViewAlive()) dismiss() }, 160)
        }
    }

    private fun isViewAlive() = isAdded && view != null

    private class OptionAdapter : BaseAdapter<String, ItemExamPostBinding>(ItemExamPostBinding::inflate) {
        var selected = -1

        fun select(position: Int) {
            val old = selected
            selected = position
            if (old >= 0) notifyItemChanged(old)
            notifyItemChanged(position)
        }

        override fun bind(binding: ItemExamPostBinding, item: String) {
            val isSelected = getBindingPosition() == selected
            binding.tvTitle.text = item
            binding.tvTitle.typeface = ResourcesCompat.getFont(
                binding.root.context,
                if (isSelected) R.font.font_semi_bold else R.font.font_regular
            )
            binding.ivRadioOn.alpha = if (isSelected) 1f else 0f
        }
    }

    companion object {
        const val TAG = "BottomOptions"
        const val KEY_INDEX = "index"
        private const val ARG_KEY = "key"
        private const val ARG_TITLE = "title"
        private const val ARG_OPTIONS = "options"
        private const val ARG_SELECTED = "selected"

        fun newInstance(requestKey: String, title: String, options: List<String>, selected: Int) = BottomOptions().apply {
            arguments = bundleOf(
                ARG_KEY to requestKey,
                ARG_TITLE to title,
                ARG_OPTIONS to ArrayList(options),
                ARG_SELECTED to selected
            )
        }
    }
}
