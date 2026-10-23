package com.orellana360.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.orellana360.app.databinding.ActivityMainBinding
import com.orellana360.app.util.OnboardingPrefs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // El tema de arranque solo se ve mientras la app abre; luego se usa el tema normal.
        setTheme(R.style.Theme_Orellana360)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        // El onboarding ocupa toda la pantalla: sin barra inferior.
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigation.visibility =
                if (destination.id == R.id.onboardingFragment) View.GONE else View.VISIBLE
        }

        if (savedInstanceState == null && !OnboardingPrefs.isDone(this)) {
            navController.navigate(R.id.onboardingFragment)
        }
    }
}
