package com.shahacademy.app.ui.onboarding

import android.animation.Animator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.shahacademy.app.databinding.HeroEducatorBinding
import com.shahacademy.app.databinding.HeroFeaturesBinding
import com.shahacademy.app.databinding.HeroMcqBinding
import com.shahacademy.app.ui.extensions.bob
import com.shahacademy.app.ui.extensions.enterUp
import com.shahacademy.app.ui.extensions.popIn

class HeroAdapter : RecyclerView.Adapter<HeroAdapter.HeroHolder>() {

    class HeroHolder(val binding: ViewBinding) : RecyclerView.ViewHolder(binding.root)

    private val holders = mutableMapOf<Int, HeroHolder>()
    private val loops = mutableListOf<Animator>()
    private val played = mutableSetOf<Int>()
    private var pendingPlay: Int? = null

    override fun getItemCount() = 3

    override fun getItemViewType(position: Int) = position

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeroHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = when (viewType) {
            0 -> HeroEducatorBinding.inflate(inflater, parent, false)
            1 -> HeroMcqBinding.inflate(inflater, parent, false)
            else -> HeroFeaturesBinding.inflate(inflater, parent, false)
        }
        return HeroHolder(binding)
    }

    override fun onBindViewHolder(holder: HeroHolder, position: Int) {
        holders[position] = holder
        when (val b = holder.binding) {
            is HeroEducatorBinding -> fit(holder.itemView, b.group, pivotBottom = true)
            is HeroMcqBinding -> fit(holder.itemView, b.card, pivotBottom = false)
            is HeroFeaturesBinding -> fit(holder.itemView, b.grid, pivotBottom = false)
        }
        (holder.binding as? HeroMcqBinding)?.let { if (1 !in played) it.ivCorrect.alpha = 0f }
        if (pendingPlay == position) {
            pendingPlay = null
            holder.itemView.post { play(position) }
        }
    }

    private fun fit(container: View, content: View, pivotBottom: Boolean) {
        container.doOnLayout {
            val needed = content.height * if (pivotBottom) 1f else 1.08f
            val scale = if (needed > container.height && needed > 0f) container.height / needed else 1f
            content.pivotX = content.width / 2f
            content.pivotY = if (pivotBottom) content.height.toFloat() else content.height / 2f
            content.scaleX = scale
            content.scaleY = scale
        }
    }

    fun play(position: Int) {
        val holder = holders[position]
        if (holder == null) {
            pendingPlay = position
            return
        }
        if (!played.add(position)) return
        when (val b = holder.binding) {
            is HeroEducatorBinding -> playEducator(b)
            is HeroMcqBinding -> playMcq(b)
            is HeroFeaturesBinding -> playFeatures(b)
        }
    }

    private fun playEducator(b: HeroEducatorBinding) {
        b.circle.popIn(duration = 700, from = 0.6f, tension = 1.1f)
        b.ivEducator.enterUp(delay = 80, duration = 700, distanceDp = 40f)
        listOf<View>(b.chipTop, b.cardName, b.chipVideo).forEachIndexed { i, v ->
            v.popIn(delay = 360L + i * 140L, duration = 520, from = 0.6f)
            loops += v.bob(amplitudeDp = 3f + i, duration = 2000L + i * 350L, delay = 900L + i * 140L)
        }
    }

    private fun playMcq(b: HeroMcqBinding) {
        b.ivCorrect.popIn(delay = 180, duration = 520, from = 0.2f, tension = 3f)
        loops += b.card.bob(amplitudeDp = 3f, duration = 2600, delay = 600)
    }

    private fun playFeatures(b: HeroFeaturesBinding) {
        listOf<View>(b.tile1, b.tile2, b.tile3, b.tile4).forEachIndexed { i, v ->
            loops += v.bob(amplitudeDp = 2f, duration = 2400L + i * 260L, delay = i * 120L)
        }
    }

    fun release() {
        loops.forEach { it.cancel() }
        loops.clear()
        holders.clear()
    }
}
