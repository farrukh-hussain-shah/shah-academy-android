package com.shahacademy.app.base

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.shahacademy.app.utils.AppPrefs

abstract class BaseAdapterWithDiffUtil<T : Any, VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup, Boolean) -> VB
) : RecyclerView.Adapter<BaseAdapterWithDiffUtil<T, VB>.BaseViewHolder>() {

    protected val prefs = AppPrefs
    protected val items = mutableListOf<T>()
    private var itemClickListener: ((T, Int) -> Unit)? = null

    fun setOnItemClickListener(listener: (T, Int) -> Unit) {
        itemClickListener = listener
    }

    inner class BaseViewHolder(val binding: VB) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(item: T) {
            bind(binding, item)
            binding.root.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    itemClickListener?.invoke(items[bindingAdapterPosition], bindingAdapterPosition)
                }
            }
        }
    }

    fun getItem(position: Int): T = items[position]

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder =
        BaseViewHolder(bindingInflater(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) = holder.bindItem(items[position])

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) onBindViewHolder(holder, position)
        else bindPayload(holder.binding, items[position], payloads)
    }

    open fun bindPayload(binding: VB, item: T, payloads: List<Any>) = bind(binding, item)

    override fun getItemCount() = items.size

    fun setItems(newItems: List<T>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(o: Int, n: Int) = areItemsSame(items[o], newItems[n])
            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(o: Int, n: Int) = items[o] == newItems[n]
        })
        items.clear()
        items.addAll(newItems)
        diff.dispatchUpdatesTo(this)
    }

    open fun areItemsSame(oldItem: T, newItem: T): Boolean = oldItem == newItem

    abstract fun bind(binding: VB, item: T)
}
