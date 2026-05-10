package com.cosmicdevour.thegame.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.cosmicdevour.thegame.R
import com.cosmicdevour.thegame.databinding.FragmentGameBinding
import com.cosmicdevour.thegame.ui.viewmodel.GameEvent
import com.cosmicdevour.thegame.ui.viewmodel.GameViewModel
import com.cosmicdevour.thegame.utils.BigNumberFormatter
import com.google.android.material.snackbar.Snackbar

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
        binding.btnPrestige.setOnClickListener { showPrestigeDialog() }
        binding.btnUpgradeLaser.setOnClickListener { viewModel.upgradeLaser() }
        binding.btnWatchAd.setOnClickListener { viewModel.applyAdBoost() }
    }

    override fun onResume()  { super.onResume();  viewModel.startEngine() }
    override fun onPause()   { super.onPause();   viewModel.pauseEngine(); viewModel.saveProgress() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    // ── Observadores ─────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.playerData.observe(viewLifecycleOwner) { data ->
            binding.tvCosmicCoins.text   = "💰 ${BigNumberFormatter.format(data.cosmicCoins)}"
            binding.tvPrestigeLevel.text = "Prestigio: ${data.totalPrestigeCount}"
            binding.tvMultiplier.text    = "x${BigNumberFormatter.format(data.prestigeMultiplier)}"
        }
        viewModel.planet.observe(viewLifecycleOwner) { planet ->
            binding.progressLayerHealth.progress = (planet.layerHealthPercent() * 1000).toInt()
            binding.tvPlanetLayer.text  = planet.currentLayer.displayName.uppercase()
            binding.tvBiome.text        = "${planet.biome.displayName} · Nv.${planet.prestigeLevel}"
            binding.btnPrestige.visibility = if (planet.isDestroyed) View.VISIBLE else View.GONE
            // Colorear la barra según la capa actual
            val layerColor = android.graphics.Color.parseColor(planet.currentLayer.colorHex)
            binding.progressLayerHealth.progressTintList =
                android.content.res.ColorStateList.valueOf(layerColor)
        }
        viewModel.laser.observe(viewLifecycleOwner) { laser ->
            binding.tvLaserDps.text = "DPS: ${BigNumberFormatter.format(laser.effectiveDps())}" +
                    if (laser.adBoostMultiplier > 1f) " 📺" else ""
            binding.tvOvercharge.visibility = if (laser.isOvercharging) View.VISIBLE else View.GONE
        }
        viewModel.upgradeCost.observe(viewLifecycleOwner) { cost ->
            binding.btnUpgradeLaser.text =
                "⬆ Mejorar Láser\nCoste: ${BigNumberFormatter.format(cost)}"
        }
        viewModel.events.observe(viewLifecycleOwner) { event ->
            when (event) {
                is GameEvent.PlanetDestroyed  -> pulseEffect()
                is GameEvent.LayerDestroyed   -> layerEffect(event.layer.displayName)
                is GameEvent.NotEnoughCoins   ->
                    Snackbar.make(binding.root, "💰 Monedas insuficientes", Snackbar.LENGTH_SHORT).show()
                is GameEvent.OfflineProgress  ->
                    Snackbar.make(
                        binding.root,
                        "⏰ +${BigNumberFormatter.format(event.coinsEarned)} offline (${event.seconds / 60} min)",
                        Snackbar.LENGTH_LONG
                    ).show()
                else -> Unit
            }
        }
    }

    // ── Interacción ──────────────────────────────────────────────────────────

    @Suppress("ClickableViewAccessibility")
    private fun setupTouchListener() {
        binding.planetTouchArea.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN                      -> viewModel.onTouchDown()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> viewModel.onTouchUp()
            }
            true
        }
    }

    private fun showPrestigeDialog() {
        com.cosmicdevour.thegame.ui.dialog.PrestigeDialogFragment.newInstance()
            .show(childFragmentManager, com.cosmicdevour.thegame.ui.dialog.PrestigeDialogFragment.TAG)
    }

    // ── Efectos visuales ─────────────────────────────────────────────────────

    private fun pulseEffect() {
        binding.root.animate().alpha(0f).setDuration(150)
            .withEndAction { binding.root.animate().alpha(1f).setDuration(150).start() }.start()
    }

    private fun layerEffect(layerName: String) {
        binding.tvPlanetLayer.animate().scaleX(1.4f).scaleY(1.4f).setDuration(120)
            .withEndAction { binding.tvPlanetLayer.animate().scaleX(1f).scaleY(1f).start() }.start()
        Snackbar.make(binding.root, "💥 $layerName destruida", Snackbar.LENGTH_SHORT).show()
    }
}

