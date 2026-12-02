package com.shahacademy.app.base

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding

abstract class BaseAdapter<T, VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup, Boolean) -> VB
) : RecyclerView.Adapter<BaseAdapter<T, VB>.BaseViewHolder>() {

    protected val items = mutableListOf<T>()
    private var itemClickListener: ((T, Int) -> Unit)? = null
    private var currentBindingPosition: Int = RecyclerView.NO_POSITION

    protected fun getBindingPosition(): Int = currentBindingPosition

    fun setOnItemClickListener(listener: (T, Int) -> Unit) {
        itemClickListener = listener
    }

    inner class BaseViewHolder(val binding: VB) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(item: T) {
            currentBindingPosition = bindingAdapterPosition
            bind(binding, item)
            binding.root.setOnClickListener {
                if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                    itemClickListener?.invoke(items[bindingAdapterPosition], bindingAdapterPosition)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder =
        BaseViewHolder(bindingInflater(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) = holder.bindItem(items[position])

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) onBindViewHolder(holder, position)
        else bindPayload(holder.binding, items[position], payloads)
    }

    open fun bindPayload(binding: VB, item: T, payloads: List<Any>) = bind(binding, item)

    override fun getItemCount() = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun setItems(newItems: List<T>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    abstract fun bind(binding: VB, item: T)
}
