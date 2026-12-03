package com.shahacademy.app.ui.generalSheets

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.shahacademy.app.R
import com.shahacademy.app.databinding.DialogProgressBinding
import java.util.WeakHashMap

class ProgressDialog(activity: Activity) : Dialog(activity, R.style.Theme_ShahAcademy_ProgressDialog) {

    private val binding = DialogProgressBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setCancelable(false)
        setCanceledOnTouchOutside(false)
        window?.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onStart() {
        super.onStart()
        binding.lottie.playAnimation()
    }

    override fun onStop() {
        binding.lottie.cancelAnimation()
        super.onStop()
    }

    companion object {
        private val dialogs = WeakHashMap<Activity, ProgressDialog>()

        fun show(activity: Activity) {
            if (activity.isFinishing || activity.isDestroyed) return
            val dialog = dialogs.getOrPut(activity) {
                ProgressDialog(activity).also { created ->
                    (activity as? LifecycleOwner)?.lifecycle?.addObserver(object : DefaultLifecycleObserver {
                        override fun onDestroy(owner: LifecycleOwner) {
                            dialogs.remove(activity)?.let { if (it.isShowing) it.dismiss() }
                        }
                    })
                }
            }
            if (!dialog.isShowing) dialog.show()
        }

        fun hide(activity: Activity) {
            dialogs[activity]?.let { if (it.isShowing && !activity.isDestroyed) it.dismiss() }
        }
    }
}
