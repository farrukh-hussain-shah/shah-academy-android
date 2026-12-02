package com.shahacademy.app.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.AnimRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import com.shahacademy.app.R
import com.shahacademy.app.ui.generalSheets.BottomNoInternet
import com.shahacademy.app.utils.AppPrefs
import com.shahacademy.app.utils.LocaleUtils
import com.shahacademy.app.utils.NetworkUtils

abstract class BaseActivity<VB : ViewBinding>(
    private val bindingInflater: (layoutInflater: LayoutInflater) -> VB
) : AppCompatActivity() {

    private var _binding: VB? = null
    protected val binding get() = _binding!!
    val prefs = AppPrefs

    open val applyTopInset = true
    open val applyBottomInset = true
    open val watchNetwork = true
    open val lightStatusBar = true

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = Unit
    }

    var isBackPress: Boolean = true
        set(value) {
            field = value
            backCallback.isEnabled = !value
        }

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        _binding = bindingInflater.invoke(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, backCallback)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setStatusBarLight(lightStatusBar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(
                sys.left,
                if (applyTopInset) sys.top else 0,
                sys.right,
                if (applyBottomInset) maxOf(sys.bottom, ime.bottom) else 0
            )
            onSystemInsets(sys, ime)
            insets
        }

        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    protected open fun onSystemInsets(bars: Insets, ime: Insets) = Unit

    fun setStatusBarLight(light: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = true
        }
    }

    fun setSystemBarsLight(light: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleUtils.setLocale(newBase, AppPrefs.currentLanguageCode))
    }

    override fun onResume() {
        super.onResume()
        if (watchNetwork) {
            checkInternetConnection()
            registerNetworkCallback()
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterNetworkCallback()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    override fun finish() {
        super.finish()
        if (Build.VERSION.SDK_INT < 34) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    fun applyOpenTransition(@AnimRes enter: Int = R.anim.slide_in_right, @AnimRes exit: Int = R.anim.slide_out_left) {
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, enter, exit)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(enter, exit)
        }
    }

    inline fun <reified T : Activity> start() {
        startActivity(Intent(this, T::class.java))
        applyOpenTransition()
    }

    inline fun <reified T : Activity> start(block: Intent.() -> Unit) {
        startActivity(Intent(this, T::class.java).apply(block))
        applyOpenTransition()
    }

    inline fun <reified T : Activity> fadeTo(clearTask: Boolean = false) = fadeTo(T::class.java, clearTask)

    fun fadeTo(target: Class<out Activity>, clearTask: Boolean = false) {
        val intent = Intent(this, target)
        if (clearTask) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        applyOpenTransition(R.anim.fade_in, R.anim.fade_out)
        super.finish()
        if (Build.VERSION.SDK_INT < 34) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    private fun registerNetworkCallback() {
        try {
            connectivityManager = getSystemService(ConnectivityManager::class.java)
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onLost(network: Network) {
                    runOnUiThread { checkInternetConnection() }
                }

                override fun onAvailable(network: Network) {
                    runOnUiThread { hideNoInternetDialog() }
                }
            }
            connectivityManager?.registerNetworkCallback(NetworkRequest.Builder().build(), networkCallback!!)
        } catch (_: Exception) {
        }
    }

    private fun unregisterNetworkCallback() {
        try {
            networkCallback?.let { connectivityManager?.unregisterNetworkCallback(it) }
        } catch (_: Exception) {
        }
        networkCallback = null
    }

    private fun checkInternetConnection() {
        if (NetworkUtils.isNetworkAvailable(this)) hideNoInternetDialog() else showNoInternetDialog()
    }

    private fun showNoInternetDialog() {
        if (isFinishing || isDestroyed) return
        if (supportFragmentManager.findFragmentByTag(BottomNoInternet.TAG) == null) {
            supportFragmentManager.beginTransaction()
                .add(BottomNoInternet(), BottomNoInternet.TAG)
                .commitAllowingStateLoss()
        }
    }

    private fun hideNoInternetDialog() {
        if (isFinishing || isDestroyed) return
        (supportFragmentManager.findFragmentByTag(BottomNoInternet.TAG) as? BottomNoInternet)
            ?.dismissAllowingStateLoss()
    }

    fun toast(msg: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, msg, duration).show()
    }

    fun toastCenter(msg: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, msg, duration).apply { setGravity(Gravity.CENTER, 0, 0) }.show()
    }
}
