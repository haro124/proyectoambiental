package com.orellana360.app

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.orellana360.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    /** Ítems del menú lateral que abren un cantón (el resto son destinos del nav_graph). */
    private val drawerCantons = mapOf(
        R.id.drawerCantonFranciscoOrellana to "francisco_orellana",
        R.id.drawerCantonAguarico to "aguarico",
        R.id.drawerCantonSacha to "sacha",
        R.id.drawerCantonLoreto to "loreto"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)
        setupDrawer()
    }

    /** Abre el menú lateral (lo usa el botón ☰ del menú principal). */
    fun openDrawer() {
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    private fun setupDrawer() {
        binding.navigationView.setNavigationItemSelectedListener { item ->
            val cantonId = drawerCantons[item.itemId]
            val handled = if (cantonId != null) {
                navController.navigate(
                    R.id.action_global_canton,
                    Bundle().apply { putString("cantonId", cantonId) }
                )
                true
            } else {
                NavigationUI.onNavDestinationSelected(item, navController)
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            handled
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.navigationView.menu.findItem(destination.id)?.isChecked = true
        }

        // "Atrás" cierra primero el menú lateral; si está cerrado, navega como siempre.
        val closeDrawerOnBack = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, closeDrawerOnBack)
        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                closeDrawerOnBack.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                closeDrawerOnBack.isEnabled = false
            }
        })
    }
}
