package com.shahacademy.app.ui.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.IntentCompat
import com.canhub.cropper.CropImageView
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.databinding.ActivityCropPhotoBinding
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.extensions.setLoading
import java.io.File

class CropPhotoActivity : BaseActivity<ActivityCropPhotoBinding>(ActivityCropPhotoBinding::inflate) {

    private var cropping = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val source = IntentCompat.getParcelableExtra(intent, EXTRA_SOURCE, Uri::class.java)
        if (source == null) {
            finish()
            return
        }
        if (savedInstanceState == null) binding.cropView.setImageUriAsync(source)
        binding.btnBack.setDebouncedClickListener {
            it.haptic()
            finish()
        }
        binding.btnCancel.setDebouncedClickListener {
            it.haptic()
            finish()
        }
        binding.btnDone.setDebouncedClickListener { crop() }
        binding.cropView.setOnCropImageCompleteListener { _, result ->
            cropping = false
            binding.btnDone.setLoading(false)
            val uri = result.uriContent
            if (result.isSuccessful && uri != null) {
                setResult(Activity.RESULT_OK, Intent().setData(uri))
                finish()
            } else {
                toast(getString(R.string.something_wrong))
            }
        }
    }

    private fun crop() {
        if (cropping) return
        cropping = true
        binding.btnDone.haptic()
        binding.btnDone.setLoading(true)
        val output = Uri.fromFile(File(filesDir, "$AVATAR_PREFIX${System.currentTimeMillis()}.jpg"))
        binding.cropView.croppedImageAsync(
            Bitmap.CompressFormat.JPEG,
            QUALITY,
            SIZE,
            SIZE,
            CropImageView.RequestSizeOptions.RESIZE_INSIDE,
            output
        )
    }

    class Contract : ActivityResultContract<Uri, Uri?>() {
        override fun createIntent(context: Context, input: Uri): Intent =
            Intent(context, CropPhotoActivity::class.java).putExtra(EXTRA_SOURCE, input)

        override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
            if (resultCode == Activity.RESULT_OK) intent?.data else null
    }

    companion object {
        private const val EXTRA_SOURCE = "source"
        private const val AVATAR_PREFIX = "avatar_"
        private const val QUALITY = 95
        private const val SIZE = 720
    }
}
