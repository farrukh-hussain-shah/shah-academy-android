package com.shahacademy.app.ui.home

import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.databinding.ActivityMainBinding

class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    override val applyBottomInset = false
    override val applyTopInset = false
    override val lightStatusBar = false

    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val host = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = host.navController

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (navController.currentDestination?.id == item.itemId) return@setOnItemSelectedListener true
            val options = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(navController.graph.startDestinationId, inclusive = false, saveState = true)
                .setEnterAnim(R.anim.fragment_enter)
                .setExitAnim(R.anim.fragment_exit)
                .setPopEnterAnim(R.anim.fragment_enter)
                .setPopExitAnim(R.anim.fragment_exit)
                .build()
            navController.navigate(item.itemId, null, options)
            true
        }
        navController.addOnDestinationChangedListener { _, dest, _ ->
            binding.bottomNavigation.menu.findItem(dest.id)?.isChecked = true
            setStatusBarLight(dest.id != R.id.homeFragment)
        }
    }
}
