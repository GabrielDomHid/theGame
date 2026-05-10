package com.cosmicdevour.thegame.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.cosmicdevour.thegame.R
import com.cosmicdevour.thegame.databinding.ActivityMainBinding

/**
 * Única Activity del juego (Single-Activity Architecture).
 * Aloja el NavHost y gestiona los fragmentos de juego, inventario y tienda.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragment_container, GameFragment())
            }
        }

        setupBottomNav()
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_game      -> GameFragment()
                R.id.nav_inventory -> InventoryFragment()
                R.id.nav_shop      -> ShopFragment()
                else               -> return@setOnItemSelectedListener false
            }
            supportFragmentManager.commit {
                replace(R.id.fragment_container, fragment)
            }
            true
        }
    }
}

