package com.cosmicdevour.thegame.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.cosmicdevour.thegame.databinding.FragmentInventoryBinding
import com.cosmicdevour.thegame.ui.adapter.GeodeAdapter
import com.cosmicdevour.thegame.ui.viewmodel.InventoryViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * Pantalla de Inventario: lista de Geodas con timers en tiempo real.
 * Conectada a [InventoryViewModel] que usa [GachaManager] + [ServerTimeManager].
 */
class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InventoryViewModel by viewModels()

    private val adapter = GeodeAdapter(
        onOpen = { viewModel.openGeode(it) },
        onSkip = { viewModel.skipGeodeTimer(it) }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvGeodes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGeodes.adapter = adapter

        viewModel.geodes.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvEmptyGeodes.visibility =
                if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.openedItem.observe(viewLifecycleOwner) { item ->
            item ?: return@observe
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("🎉 ¡Geoda abierta!")
                .setMessage(
                    "Obtuviste:\n\n" +
                    "✨ ${item.displayName}\n" +
                    "Rareza: ${item.rarity.name}\n" +
                    "Valor: ×${item.value}"
                )
                .setPositiveButton("¡Genial!") { _, _ -> viewModel.clearOpenedItem() }
                .show()
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg ?: return@observe
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
