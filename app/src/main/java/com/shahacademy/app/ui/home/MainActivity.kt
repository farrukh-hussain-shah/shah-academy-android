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
            val currentId = navController.currentDestination?.id
            if (currentId == item.itemId) return@setOnItemSelectedListener true
            val forward = tabIndex(item.itemId) > tabIndex(currentId)
            TabTransition.forward = forward
            val options = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(navController.graph.startDestinationId, inclusive = false, saveState = true)
                .setEnterAnim(if (forward) R.anim.tab_in_right else R.anim.tab_in_left)
                .setExitAnim(if (forward) R.anim.tab_out_left else R.anim.tab_out_right)
                .setPopEnterAnim(if (forward) R.anim.tab_in_right else R.anim.tab_in_left)
                .setPopExitAnim(if (forward) R.anim.tab_out_left else R.anim.tab_out_right)
                .build()
            navController.navigate(item.itemId, null, options)
            true
        }
        navController.addOnDestinationChangedListener { _, dest, _ ->
            binding.bottomNavigation.menu.findItem(dest.id)?.isChecked = true
            setStatusBarLight(dest.id != R.id.homeFragment)
        }
    }

    private fun tabIndex(id: Int?): Int {
        val menu = binding.bottomNavigation.menu
        for (i in 0 until menu.size()) if (menu.getItem(i).itemId == id) return i
        return -1
    }
}
