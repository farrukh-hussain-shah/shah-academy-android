package com.shahacademy.app.ui.profile

import android.app.Activity
import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.shahacademy.app.R
import com.shahacademy.app.base.BaseActivity
import com.shahacademy.app.data.model.request.UpdateProfileRequest
import com.shahacademy.app.data.model.response.onboarding.Commission
import com.shahacademy.app.data.model.response.profile.UserProfileResponse
import com.shahacademy.app.data.viewmodel.ProfileDraft
import com.shahacademy.app.data.viewmodel.ProfileViewModel
import com.shahacademy.app.databinding.ActivityEditProfileBinding
import com.shahacademy.app.databinding.ItemProfileSelectBinding
import com.shahacademy.app.ui.extensions.EaseOut
import com.shahacademy.app.ui.extensions.Haptic
import com.shahacademy.app.ui.extensions.haptic
import com.shahacademy.app.ui.extensions.hideKeyboard
import com.shahacademy.app.ui.extensions.setDebouncedClickListener
import com.shahacademy.app.ui.extensions.setLoading
import com.shahacademy.app.ui.generalSheets.BottomOptions
import com.shahacademy.app.utils.Resource
import com.shahacademy.app.utils.collectResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

class EditProfileActivity : BaseActivity<ActivityEditProfileBinding>(ActivityEditProfileBinding::inflate) {

    override val applyTopInset = false
    override val lightStatusBar = false

    private val viewModel: ProfileViewModel by viewModels()
    private var profile: UserProfileResponse? = null
    private val genderViews = mutableListOf<TextView>()
    private var saving = false

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cropPhoto.launch(CropImageContractOptions(uri, cropOptions()))
    }

    private val cropPhoto = registerForActivityResult(CropImageContract()) { result ->
        val uri = result.uriContent
        if (result.isSuccessful && uri != null) onPhotoPicked(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.btnBack.setDebouncedClickListener {
            it.haptic()
            finish()
        }
        binding.avatarBox.setDebouncedClickListener {
            it.haptic()
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.fieldDob.setDebouncedClickListener {
            it.haptic()
            pickDate()
        }
        binding.selectCity.root.setDebouncedClickListener { openCity() }
        binding.selectCommission.root.setDebouncedClickListener { openCommission() }
        binding.selectPost.root.setDebouncedClickListener { openPost() }
        binding.selectYear.root.setDebouncedClickListener { openYear() }
        binding.btnSave.setDebouncedClickListener { save() }
        binding.etName.doAfterTextChanged { text ->
            viewModel.draft?.name = text?.toString().orEmpty()
            renderHeader()
        }
        binding.etEmail.doAfterTextChanged { viewModel.draft?.email = it?.toString().orEmpty() }
        binding.etPhone.doAfterTextChanged { viewModel.draft?.phone = it?.toString().orEmpty() }

        listenOption(KEY_CITY) { index -> profile?.options?.cities?.getOrNull(index)?.let { viewModel.draft?.city = it } }
        listenOption(KEY_YEAR) { index -> profile?.options?.targetExamYears?.getOrNull(index)?.let { viewModel.draft?.targetExamYear = it } }
        listenOption(KEY_COMMISSION) { index ->
            val commission = viewModel.commissions.value.getOrNull(index) ?: return@listenOption
            val draft = viewModel.draft ?: return@listenOption
            if (draft.commissionId != commission.id) {
                draft.commissionId = commission.id
                draft.postId = commission.posts.orEmpty().firstOrNull()?.id ?: 0
            }
        }
        listenOption(KEY_POST) { index ->
            currentCommission()?.posts?.getOrNull(index)?.let { viewModel.draft?.postId = it.id }
        }

        if (viewModel.draft == null) viewModel.load(withCommissions = true)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.profile.collect { res ->
                        when (res) {
                            is Resource.Success -> bind(res.data)
                            is Resource.Error -> toast(getString(R.string.something_wrong))
                            is Resource.Loading -> Unit
                        }
                    }
                }
                launch { viewModel.commissions.collect { renderSelects() } }
            }
        }
    }

    override fun onSystemInsets(bars: Insets, ime: Insets) {
        binding.header.updatePadding(top = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._12sdp) + bars.top)
    }

    private fun bind(data: UserProfileResponse) {
        profile = data
        if (viewModel.draft == null) {
            viewModel.draft = ProfileDraft(
                name = data.name.orEmpty(),
                email = data.email.orEmpty(),
                phone = formatPhone(data.phone.orEmpty()),
                avatarUrl = data.avatarUrl,
                gender = data.gender ?: data.options?.genders?.firstOrNull().orEmpty(),
                dateOfBirth = data.dateOfBirth.orEmpty(),
                city = data.city.orEmpty(),
                commissionId = data.commissionId ?: 0,
                postId = data.postId ?: 0,
                targetExamYear = data.targetExamYear ?: 0
            )
        }
        val draft = viewModel.draft ?: return
        if (binding.etName.text.toString() != draft.name) binding.etName.setText(draft.name)
        if (binding.etEmail.text.toString() != draft.email) binding.etEmail.setText(draft.email)
        if (binding.etPhone.text.toString() != draft.phone) binding.etPhone.setText(draft.phone)
        buildGender(data.options?.genders ?: listOf("Male", "Female", "Other"))
        renderAvatar()
        renderHeader()
        renderSelects()
    }

    private fun renderHeader() {
        val draft = viewModel.draft ?: return
        binding.tvName.text = draft.name.ifBlank { getString(R.string.app_name) }
        binding.tvInitials.text = initialsOf(draft.name)
        val commission = currentCommission()
        val post = commission?.posts?.firstOrNull { it.id == draft.postId }
        val code = commission?.code ?: profile?.commissionCode
        val title = post?.title ?: profile?.postTitle
        binding.tvExam.isVisible = !code.isNullOrBlank() && !title.isNullOrBlank()
        binding.tvExam.text = getString(R.string.exam_pill, code.orEmpty(), title.orEmpty())
    }

    private fun renderAvatar() {
        val uri = viewModel.draft?.avatarUrl
        binding.ivAvatar.isVisible = !uri.isNullOrBlank()
        binding.tvInitials.isVisible = uri.isNullOrBlank()
        if (!uri.isNullOrBlank()) Glide.with(this).load(uri).circleCrop().into(binding.ivAvatar)
    }

    private fun renderSelects() {
        val draft = viewModel.draft ?: return
        binding.tvDob.text = formatDob(draft.dateOfBirth)
        binding.selectCity.setValue(draft.city, R.string.select_city)
        val commission = currentCommission()
        binding.selectCommission.setValue(commission?.code ?: profile?.commissionCode, R.string.select_commission)
        val post = commission?.posts?.firstOrNull { it.id == draft.postId }
        binding.selectPost.setValue(post?.title ?: profile?.postTitle?.takeIf { commission == null }, R.string.select_post_title)
        binding.selectYear.setValue(draft.targetExamYear.takeIf { it > 0 }?.toString(), R.string.select_year)
        renderHeader()
    }

    private fun ItemProfileSelectBinding.setValue(value: String?, hint: Int) {
        tvValue.text = value?.takeIf { it.isNotBlank() } ?: getString(hint)
        tvValue.setTextColor(ContextCompat.getColor(this@EditProfileActivity, if (value.isNullOrBlank()) R.color.textHint else R.color.textColor))
    }

    private fun currentCommission(): Commission? =
        viewModel.commissions.value.firstOrNull { it.id == viewModel.draft?.commissionId }

    private fun buildGender(options: List<String>) {
        if (genderViews.isNotEmpty()) {
            moveGender(animate = false)
            return
        }
        val semiBold = ResourcesCompat.getFont(this, R.font.font_semi_bold)
        options.forEach { option ->
            val view = TextView(this).apply {
                text = option
                gravity = Gravity.CENTER
                includeFontPadding = false
                textSize = resources.getDimension(com.intuit.ssp.R.dimen._12ssp) / resources.displayMetrics.scaledDensity
                typeface = semiBold
                setOnClickListener { selectGender(option) }
            }
            binding.genderOptions.addView(view, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
            genderViews += view
        }
        binding.genderTrack.post { moveGender(animate = false) }
    }

    private fun selectGender(option: String) {
        val draft = viewModel.draft ?: return
        if (draft.gender == option) return
        binding.root.haptic(Haptic.TICK)
        draft.gender = option
        moveGender(animate = true)
    }

    private fun moveGender(animate: Boolean) {
        val selected = viewModel.draft?.gender
        val index = genderViews.indexOfFirst { it.text == selected }.coerceAtLeast(0)
        val target = genderViews.getOrNull(index) ?: return
        val green = ContextCompat.getColor(this, R.color.primary)
        val gray = ContextCompat.getColor(this, R.color.textMuted)
        val regular = ResourcesCompat.getFont(this, R.font.font_regular)
        val semiBold = ResourcesCompat.getFont(this, R.font.font_semi_bold)
        genderViews.forEachIndexed { i, view ->
            view.setTextColor(if (i == index) green else gray)
            view.typeface = if (i == index) semiBold else regular
        }
        val indicator = binding.genderIndicator
        indicator.updateLayoutParams { width = target.width }
        if (animate) {
            indicator.animate().translationX(target.left.toFloat()).setDuration(260).setInterpolator(EaseOut).start()
        } else {
            indicator.translationX = target.left.toFloat()
        }
    }

    private fun pickDate() {
        val draft = viewModel.draft ?: return
        val parts = draft.dateOfBirth.split("-").mapNotNull { it.toIntOrNull() }
        val cal = Calendar.getInstance()
        val year = parts.getOrNull(0) ?: (cal.get(Calendar.YEAR) - 20)
        val month = (parts.getOrNull(1) ?: 1) - 1
        val day = parts.getOrNull(2) ?: 1
        DatePickerDialog(this, R.style.ShahDatePicker, { _, y, m, d ->
            draft.dateOfBirth = String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m + 1, d)
            renderSelects()
        }, year, month, day).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }

    private fun openCity() {
        val cities = profile?.options?.cities.orEmpty()
        showOptions(KEY_CITY, getString(R.string.city), cities, cities.indexOf(viewModel.draft?.city))
    }

    private fun openYear() {
        val years = profile?.options?.targetExamYears.orEmpty()
        showOptions(KEY_YEAR, getString(R.string.target_exam_year), years.map { it.toString() }, years.indexOf(viewModel.draft?.targetExamYear))
    }

    private fun openCommission() {
        val list = viewModel.commissions.value
        showOptions(KEY_COMMISSION, getString(R.string.commission), list.map { it.code }, list.indexOfFirst { it.id == viewModel.draft?.commissionId })
    }

    private fun openPost() {
        val posts = currentCommission()?.posts.orEmpty()
        showOptions(KEY_POST, getString(R.string.post), posts.map { it.title }, posts.indexOfFirst { it.id == viewModel.draft?.postId })
    }

    private fun showOptions(key: String, title: String, options: List<String>, selected: Int) {
        if (options.isEmpty() || supportFragmentManager.findFragmentByTag(BottomOptions.TAG) != null) return
        binding.root.haptic()
        val keyboardOpen = ViewCompat.getRootWindowInsets(binding.root)
            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        currentFocus?.clearFocus()
        binding.root.hideKeyboard()
        val sheet = BottomOptions.newInstance(key, title, options, selected)
        if (keyboardOpen) {
            binding.root.postDelayed({
                if (!isFinishing && supportFragmentManager.findFragmentByTag(BottomOptions.TAG) == null) sheet.show(supportFragmentManager, BottomOptions.TAG)
            }, 250)
        } else {
            sheet.show(supportFragmentManager, BottomOptions.TAG)
        }
    }

    private fun listenOption(key: String, onPick: (Int) -> Unit) {
        supportFragmentManager.setFragmentResultListener(key, this) { _, result ->
            onPick(result.getInt(BottomOptions.KEY_INDEX))
            renderSelects()
        }
    }

    private fun cropOptions() = CropImageOptions(
        imageSourceIncludeCamera = false,
        imageSourceIncludeGallery = true,
        cropShape = CropImageView.CropShape.OVAL,
        guidelines = CropImageView.Guidelines.ON_TOUCH,
        fixAspectRatio = true,
        aspectRatioX = 1,
        aspectRatioY = 1,
        outputCompressFormat = Bitmap.CompressFormat.JPEG,
        outputCompressQuality = 95,
        outputRequestWidth = AVATAR_SIZE,
        outputRequestHeight = AVATAR_SIZE,
        outputRequestSizeOptions = CropImageView.RequestSizeOptions.RESIZE_INSIDE,
        activityTitle = getString(R.string.change_photo),
        toolbarColor = ContextCompat.getColor(this, R.color.primary),
        toolbarTitleColor = Color.WHITE,
        toolbarBackButtonColor = Color.WHITE,
        activityMenuIconColor = Color.WHITE,
        activityMenuTextColor = Color.WHITE,
        cropMenuCropButtonTitle = getString(R.string.done),
        borderLineColor = Color.WHITE,
        borderCornerColor = Color.WHITE,
        backgroundColor = 0x99000000.toInt()
    )

    private fun onPhotoPicked(uri: Uri) {
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(filesDir, "avatar_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
                    filesDir.listFiles { f -> f.name.startsWith("avatar_") && f != file }?.forEach { it.delete() }
                    Uri.fromFile(file).toString()
                }.getOrNull()
            } ?: return@launch
            viewModel.draft?.avatarUrl = saved
            renderAvatar()
        }
    }

    private fun save() {
        if (saving) return
        val draft = viewModel.draft ?: return
        binding.root.hideKeyboard()
        when {
            draft.name.isBlank() -> {
                binding.etName.error = getString(R.string.enter_name)
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(draft.email.trim()).matches() -> {
                binding.etEmail.error = getString(R.string.enter_valid_email)
                return
            }
        }
        val body = UpdateProfileRequest(
            name = draft.name.trim(),
            email = draft.email.trim(),
            phone = draft.phone.filter { it.isDigit() || it == '+' },
            avatarUrl = draft.avatarUrl,
            gender = draft.gender,
            dateOfBirth = draft.dateOfBirth,
            city = draft.city,
            commissionId = draft.commissionId,
            postId = draft.postId,
            targetExamYear = draft.targetExamYear
        )
        viewModel.save(body).collectResource(
            lifecycleScope,
            onLoading = {
                saving = true
                binding.btnSave.setLoading(true)
            },
            onSuccess = {
                saving = false
                binding.btnSave.setLoading(false)
                binding.root.haptic(Haptic.SUCCESS)
                setResult(Activity.RESULT_OK)
                finish()
            },
            onError = { _, _ ->
                saving = false
                binding.btnSave.setLoading(false)
                toast(getString(R.string.something_wrong))
            }
        )
    }

    companion object {
        private const val KEY_CITY = "profile_city"
        private const val KEY_YEAR = "profile_year"
        private const val KEY_COMMISSION = "profile_commission"
        private const val KEY_POST = "profile_post"
        private const val AVATAR_SIZE = 720

        fun initialsOf(name: String?): String =
            name.orEmpty().trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

        fun formatPhone(phone: String): String {
            val digits = phone.filter { it.isDigit() }
            if (digits.startsWith("92") && digits.length == 12) {
                return "+92 ${digits.substring(2, 5)} ${digits.substring(5)}"
            }
            return phone
        }

        fun formatDob(value: String): String {
            val parts = value.split("-")
            if (parts.size != 3) return value
            return "${parts[2]} / ${parts[1]} / ${parts[0]}"
        }
    }
}
