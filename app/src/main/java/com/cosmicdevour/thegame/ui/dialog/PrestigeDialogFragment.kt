package com.cosmicdevour.thegame.ui.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.cosmicdevour.thegame.core.PrestigeSystem
import com.cosmicdevour.thegame.ui.viewmodel.GameViewModel
import com.cosmicdevour.thegame.utils.BigNumberFormatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Diálogo de confirmación de Prestigio.
 * Muestra al jugador:
 *  - Multiplicador actual → nuevo multiplicador (×100)
 *  - Vida del próximo planeta
 *  - Advertencia de reset de monedas
 */
class PrestigeDialogFragment : DialogFragment() {

    private val viewModel: GameViewModel by activityViewModels()
    private val prestigeSystem = PrestigeSystem()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val data = viewModel.playerData.value
        val planet = viewModel.planet.value

        val currentMult   = data?.prestigeMultiplier
        val nextMult      = data?.let { prestigeSystem.projectedCoinMultiplier(it) }
        val nextHealth    = data?.let { prestigeSystem.nextPlanetHealth(it) }
        val presCount     = data?.totalPrestigeCount ?: 0

        val msg = buildString {
            appendLine("🌟 Semilla Estelar #${presCount + 1}")
            appendLine()
            appendLine("Multiplicador actual: ×${currentMult?.let { BigNumberFormatter.format(it) } ?: "1"}")
            appendLine("Nuevo multiplicador:  ×${nextMult?.let { BigNumberFormatter.format(it) } ?: "100"}")
            appendLine()
            appendLine("Vida del próximo planeta:")
            appendLine("  ${nextHealth?.let { BigNumberFormatter.format(it) } ?: "?"}")
            appendLine()
            appendLine("⚠️ Las Monedas Cósmicas se resetearán a 0.")
            appendLine("✅ Las mejoras del Láser se conservan.")
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle("¿Realizar Prestigio?")
            .setMessage(msg)
            .setPositiveButton("⭐ Confirmar") { _, _ ->
                viewModel.performPrestige()
            }
            .setNegativeButton("Cancelar", null)
            .create()
    }

    companion object {
        const val TAG = "PrestigeDialog"
        fun newInstance() = PrestigeDialogFragment()
    }
}

