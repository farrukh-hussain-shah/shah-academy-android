package com.shahacademy.app.base

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.shahacademy.app.R
import com.shahacademy.app.utils.AppPrefs

abstract class BaseFragment<VB : ViewBinding>(
    private val bindingInflater: (inflater: LayoutInflater, container: ViewGroup?, attachToParent: Boolean) -> VB
) : Fragment() {

    private var _binding: VB? = null
    protected val binding get() = _binding ?: throw IllegalStateException("Binding is null. Fragment might be destroyed.")
    protected val prefs = AppPrefs

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = bindingInflater(inflater, container, false)
        return binding.root
    }

    protected fun finish() {
        requireActivity().finish()
    }

    inline fun <reified T : Fragment> navigateTo() = navigateTo<T> { }

    inline fun <reified T : Fragment> navigateTo(block: Bundle.() -> Unit) {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left, R.anim.slide_in_left, R.anim.slide_out_right)
            .setReorderingAllowed(true)
            .replace(this.view?.id ?: android.R.id.content, T::class.java, Bundle().apply(block))
            .addToBackStack(null)
            .commit()
    }

    fun goBack() {
        val fm = parentFragmentManager
        if (fm.backStackEntryCount > 0) fm.popBackStack()
        else requireActivity().onBackPressedDispatcher.onBackPressed()
    }

    inline fun <reified T : Activity> start() = start<T> { }

    inline fun <reified T : Activity> start(block: Intent.() -> Unit) {
        val act = requireActivity()
        startActivity(Intent(act, T::class.java).apply(block))
        (act as? BaseActivity<*>)?.applyOpenTransition()
    }

    fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    fun toastCenter(msg: String, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(requireContext(), msg, duration).apply { setGravity(Gravity.CENTER, 0, 0) }.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
