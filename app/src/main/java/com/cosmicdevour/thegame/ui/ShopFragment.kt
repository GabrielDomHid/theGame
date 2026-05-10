package com.cosmicdevour.thegame.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.cosmicdevour.thegame.databinding.FragmentShopBinding
import com.cosmicdevour.thegame.monetization.AdsManager
import com.cosmicdevour.thegame.monetization.IAPManager
import com.cosmicdevour.thegame.ui.viewmodel.ShopEvent
import com.cosmicdevour.thegame.ui.viewmodel.ShopViewModel
import com.cosmicdevour.thegame.utils.Constants
import com.google.android.material.snackbar.Snackbar

/**
 * Pantalla de Tienda: paquetes de gemas y anuncio recompensado.
 * IAP verificado en servidor, gemas NUNCA suman en cliente.
 */
class ShopFragment : Fragment() {

    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ShopViewModel by viewModels()

    private lateinit var adsManager: AdsManager
    private lateinit var iapManager: IAPManager

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentShopBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adsManager = AdsManager(requireContext()).also {
            it.initialize()
            viewModel.initAds(it)
        }
        iapManager = IAPManager(requireActivity()).also {
            it.initialize()
            viewModel.initIap(it)
        }

        setupButtons()
        observeViewModel()
    }

    private fun setupButtons() {
        // Paquetes de gemas
        binding.btnBuyGemsSmall.setOnClickListener {
            viewModel.buyGems(Constants.SKU_GEMS_SMALL, requireActivity())
        }
        binding.btnBuyGemsMedium.setOnClickListener {
            viewModel.buyGems(Constants.SKU_GEMS_MEDIUM, requireActivity())
        }
        binding.btnBuyGemsLarge.setOnClickListener {
            viewModel.buyGems(Constants.SKU_GEMS_LARGE, requireActivity())
        }
        binding.btnNoAds.setOnClickListener {
            viewModel.buyGems(Constants.SKU_NO_ADS, requireActivity())
        }

        // Anuncio recompensado
        binding.btnWatchAdShop.setOnClickListener {
            if (!viewModel.watchRewardedAd(requireActivity())) {
                Snackbar.make(binding.root, "Anuncio no disponible, intenta más tarde.",
                    Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.progressLoading.visibility =
                if (state.isLoading) View.VISIBLE else View.GONE
        }
        viewModel.events.observe(viewLifecycleOwner) { event ->
            event ?: return@observe
            when (event) {
                is ShopEvent.AdRewardEarned ->
                    Snackbar.make(binding.root, "🎉 ¡x2 DPS activo durante 5 minutos!",
                        Snackbar.LENGTH_LONG).show()
                is ShopEvent.GemsGranted ->
                    Snackbar.make(binding.root, "💎 +${event.gems} Gemas añadidas",
                        Snackbar.LENGTH_LONG).show()
                is ShopEvent.PurchaseError ->
                    Snackbar.make(binding.root, "❌ ${event.message}",
                        Snackbar.LENGTH_SHORT).show()
            }
            viewModel.clearEvent()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.onDestroy()
        _binding = null
    }
}
