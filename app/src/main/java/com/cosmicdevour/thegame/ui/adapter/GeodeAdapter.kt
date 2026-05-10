package com.cosmicdevour.thegame.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cosmicdevour.thegame.core.model.ItemRarity
import com.cosmicdevour.thegame.databinding.ItemGeodeBinding
import com.cosmicdevour.thegame.ui.viewmodel.GeodeUiState

/**
 * RecyclerView Adapter para la lista de Geodas del inventario.
 */
class GeodeAdapter(
    private val onOpen: (geodeId: String) -> Unit,
    private val onSkip: (geodeId: String) -> Unit
) : ListAdapter<GeodeUiState, GeodeAdapter.GeodeViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GeodeViewHolder {
        val binding = ItemGeodeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GeodeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GeodeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GeodeViewHolder(private val b: ItemGeodeBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(state: GeodeUiState) {
            b.tvGeodeRarity.text      = state.rarity.name
            b.tvGeodeTimer.text       = state.remainingFormatted
            b.tvGeodeRarity.setTextColor(rarityColor(state.rarity))

            b.btnOpenGeode.isEnabled  = state.isReady && !state.isOpen
            b.btnOpenGeode.text       = if (state.isOpen) "Abierta ✓" else "Abrir"
            b.btnOpenGeode.setOnClickListener { onOpen(state.geodeId) }

            b.btnSkipTimer.isEnabled  = !state.isReady && !state.isOpen
            b.btnSkipTimer.setOnClickListener { onSkip(state.geodeId) }

            // Opacidad para geodas ya abiertas
            b.root.alpha = if (state.isOpen) 0.5f else 1.0f
        }

        private fun rarityColor(rarity: ItemRarity): Int = when (rarity) {
            ItemRarity.COMMON    -> Color.LTGRAY
            ItemRarity.UNCOMMON  -> Color.parseColor("#4CAF50")
            ItemRarity.RARE      -> Color.parseColor("#2196F3")
            ItemRarity.EPIC      -> Color.parseColor("#9C27B0")
            ItemRarity.LEGENDARY -> Color.parseColor("#FFD700")
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<GeodeUiState>() {
            override fun areItemsTheSame(a: GeodeUiState, b: GeodeUiState) =
                a.geodeId == b.geodeId
            override fun areContentsTheSame(a: GeodeUiState, b: GeodeUiState) = a == b
        }
    }
}

