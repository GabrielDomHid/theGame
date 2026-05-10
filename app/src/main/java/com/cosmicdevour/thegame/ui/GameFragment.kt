package com.cosmicdevour.thegame.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.cosmicdevour.thegame.databinding.FragmentGameBinding
import com.cosmicdevour.thegame.ui.viewmodel.GameEvent
import com.cosmicdevour.thegame.ui.viewmodel.GameViewModel
import com.cosmicdevour.thegame.utils.BigNumberFormatter

/**
 * Pantalla principal del juego.
 * Muestra: planeta, barra de vida, DPS del láser, monedas y botón de prestigio.
 * Toda la lógica de negocio vive en [GameViewModel].
 */
class GameFragment : Fragment() {

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GameViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModel()
        setupTouchListener()
        setupPrestigeButton()
    }

    override fun onResume()  { super.onResume();  viewModel.startEngine() }
    override fun onPause()   { super.onPause();   viewModel.pauseEngine(); viewModel.saveProgress() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    // ── Observadores ─────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.playerData.observe(viewLifecycleOwner) { data ->
            binding.tvCosmicCoins.text    = BigNumberFormatter.format(data.cosmicCoins)
            binding.tvPrestigeLevel.text  = "Prestigio: ${data.totalPrestigeCount}"
            binding.tvMultiplier.text     = "x${BigNumberFormatter.format(data.prestigeMultiplier)}"
        }
        viewModel.planet.observe(viewLifecycleOwner) { planet ->
            binding.progressPlanetHealth.progress = (planet.healthPercent() * 100).toInt()
            binding.tvPlanetLayer.text = planet.currentLayer.name
            binding.tvBiome.text       = planet.biome.name
            binding.btnPrestige.visibility =
                if (planet.isDestroyed) View.VISIBLE else View.GONE
        }
        viewModel.laser.observe(viewLifecycleOwner) { laser ->
            binding.tvLaserDps.text = "DPS: ${BigNumberFormatter.format(laser.effectiveDps())}"
        }
        viewModel.events.observe(viewLifecycleOwner) { event ->
            when (event) {
                is GameEvent.PlanetDestroyed   -> showPlanetDestroyedEffect()
                is GameEvent.LayerDestroyed    -> showLayerEffect(event.layerIndex)
                else                           -> Unit
            }
        }
    }

    // ── Interacción ──────────────────────────────────────────────────────────

    @Suppress("ClickableViewAccessibility")
    private fun setupTouchListener() {
        binding.planetTouchArea.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> viewModel.onTouchDown()
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> viewModel.onTouchUp()
            }
            true
        }
    }

    private fun setupPrestigeButton() {
        binding.btnPrestige.setOnClickListener {
            showPrestigeConfirmDialog()
        }
    }

    private fun showPrestigeConfirmDialog() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(com.cosmicdevour.thegame.R.string.label_prestige_confirm))
            .setMessage(getString(com.cosmicdevour.thegame.R.string.msg_prestige_warning))
            .setPositiveButton(getString(com.cosmicdevour.thegame.R.string.btn_confirm)) { _, _ ->
                viewModel.performPrestige()
            }
            .setNegativeButton(getString(com.cosmicdevour.thegame.R.string.btn_cancel), null)
            .show()
    }

    // ── Efectos visuales (placeholder) ───────────────────────────────────────

    private fun showPlanetDestroyedEffect() {
        binding.root.animate().alpha(0f).setDuration(200)
            .withEndAction { binding.root.animate().alpha(1f).setDuration(200).start() }
            .start()
    }

    private fun showLayerEffect(layerIndex: Int) {
        binding.tvPlanetLayer.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150)
            .withEndAction { binding.tvPlanetLayer.animate().scaleX(1f).scaleY(1f).start() }
            .start()
    }
}

