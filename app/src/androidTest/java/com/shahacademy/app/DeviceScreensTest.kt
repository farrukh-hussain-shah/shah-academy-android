package com.shahacademy.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.shahacademy.app.ui.SplashActivity
import com.shahacademy.app.ui.auth.AuthActivity
import com.shahacademy.app.ui.home.MainActivity
import com.shahacademy.app.ui.home.changeExam.ChangeExamSheet
import com.shahacademy.app.utils.AppPrefs
import androidx.fragment.app.FragmentActivity
import com.shahacademy.app.ui.quiz.QuizActivity
import com.shahacademy.app.ui.quiz.QuizResultActivity
import com.shahacademy.app.ui.quiz.QuizSession
import com.shahacademy.app.ui.quiz.ReviewAnswersActivity
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import com.google.gson.Gson
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class DeviceScreensTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val outDir by lazy { File(context.getExternalFilesDir(null), "screens").apply { mkdirs() } }

    @Before
    fun clearState() {
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun fullSignupFlow() {
        launch(SplashActivity::class.java)
        waitUntil(5000) { it.findViewById<View>(R.id.cardLogo)?.alpha == 1f && it.findViewById<View>(R.id.tvTitle)?.alpha == 1f }
        shot("01_splash_white")
        waitUntil(5000) { it.findViewById<android.widget.TextView>(R.id.tvTitle)?.currentTextColor == android.graphics.Color.WHITE }
        Thread.sleep(250)
        shot("02_splash_green")

        waitFor(R.id.vpHero)
        Thread.sleep(2200)
        shot("03_onboarding_1")
        click(R.id.btnNext)
        Thread.sleep(1500)
        shot("04_onboarding_2")
        click(R.id.btnNext)
        Thread.sleep(1500)
        shot("05_onboarding_3")
        click(R.id.btnNext)

        waitFor(R.id.secSignup)
        Thread.sleep(1500)
        shot("06_auth_create_account")
        click(R.id.btnGoogleSignup)

        waitFor(R.id.secVerifyPhone)
        type(R.id.phoneVerify, R.id.etPhone, "3001234567")
        settleKeyboard()
        shot("07_auth_verify_phone")
        click(R.id.btnVerifySend)

        waitFor(R.id.secVerifyOtp)
        type(R.id.otpVerify, R.id.etCode, "482")
        settleKeyboard()
        shot("08_auth_verify_code")
        type(R.id.otpVerify, R.id.etCode, "482163")
        click(R.id.btnVerify)

        waitUntil { (it.findViewById<RecyclerView>(R.id.rvCommissions)?.childCount ?: 0) > 0 }
        Thread.sleep(1500)
        clickItem(R.id.rvCommissions, 0)
        Thread.sleep(800)
        shot("11_setup_commission")
        click(R.id.btnContinue)

        waitUntil { (it.findViewById<RecyclerView>(R.id.rvPosts)?.childCount ?: 0) > 1 }
        Thread.sleep(1200)
        clickItem(R.id.rvPosts, 1)
        Thread.sleep(800)
        shot("12_setup_posts")
        click(R.id.btnContinue)

        waitUntil { (it.findViewById<RecyclerView>(R.id.rvSources)?.childCount ?: 0) > 0 }
        Thread.sleep(1200)
        clickItem(R.id.rvSources, 0)
        Thread.sleep(800)
        shot("13_setup_hear_about")
        click(R.id.btnContinue)

        waitFor(R.id.bottomNavigation)
        Thread.sleep(3800)
        shot("14_home")

        clickItem(R.id.rvPrepare, 0)
        waitUntil { (it.findViewById<RecyclerView>(R.id.rvPapers)?.childCount ?: 0) > 3 }
        Thread.sleep(1500)
        shot("16_past_papers")

        clickItem(R.id.rvPapers, 2)
        waitUntil { (it.findViewById<android.view.ViewGroup>(R.id.subjects)?.childCount ?: 0) > 0 }
        Thread.sleep(1500)
        shot("17_paper_detail")
    }

    @Test
    fun loginFlow() {
        launch(AuthActivity::class.java)
        waitFor(R.id.secSignup)
        Thread.sleep(1200)
        click(R.id.tvGoLogin)
        waitFor(R.id.secLogin)
        type(R.id.phoneLogin, R.id.etPhone, "3001234567")
        settleKeyboard()
        shot("09_auth_login")
        click(R.id.btnLoginSend)
        waitFor(R.id.secLoginOtp)
        type(R.id.otpLogin, R.id.etCode, "482163")
        settleKeyboard()
        shot("10_auth_welcome_back")
    }

    @Test
    fun quizFlow() {
        launch(QuizActivity::class.java) {
            it.putExtra(QuizActivity.EXTRA_TEST_ID, 9001).putExtra(QuizActivity.EXTRA_START_INDEX, 6)
        }
        waitUntil { (it.findViewById<ViewGroup>(R.id.options)?.childCount ?: 0) == 4 }
        Thread.sleep(1500)
        shot("18_quiz_question")
        onMain { it.findViewById<ViewGroup>(R.id.options).getChildAt(1).performClick() }
        Thread.sleep(900)
        shot("19_quiz_selected")
        click(R.id.btnPrimary)
        Thread.sleep(1500)
        shot("20_quiz_checked")

        seedSession()
        launch(QuizResultActivity::class.java)
        Thread.sleep(2200)
        shot("21_quiz_result")

        click(R.id.btnReview)
        waitUntil { it is ReviewAnswersActivity && (it.findViewById<RecyclerView>(R.id.rvReview)?.childCount ?: 0) > 2 }
        Thread.sleep(1500)
        shot("22_review_answers")
    }

    private fun seedSession() {
        val json = context.assets.open("fake_api/mcq_test.json").bufferedReader().use { it.readText() }
        val test = Gson().fromJson(json, McqTestResponse::class.java)
        QuizSession.start(test)
        val wrong = setOf(2, 7, 13)
        test.questions.orEmpty().forEach { q ->
            when {
                q.id == 3 -> Unit
                q.id in wrong -> QuizSession.answers[q.id] = q.options.orEmpty().first { it.key != q.correctKey }.key
                else -> QuizSession.answers[q.id] = q.correctKey
            }
        }
        QuizSession.flagged += setOf(1, 9)
        QuizSession.elapsedMs = 872_000L
    }

    @Test
    fun changeExamFlow() {
        AppPrefs.isOnboardingCompleted = true
        AppPrefs.isLoggedIn = true
        AppPrefs.isSetupCompleted = true
        AppPrefs.commissionId = 1
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postId = 102
        AppPrefs.postTitle = "Sub Inspector"
        launch(MainActivity::class.java)
        waitUntil { (it.findViewById<RecyclerView>(R.id.rvPrepare)?.childCount ?: 0) > 0 }
        Thread.sleep(1500)
        click(R.id.pillCommission)
        waitUntil { (sheetView(it)?.findViewById<RecyclerView>(R.id.rvCommissions)?.childCount ?: 0) == 6 }
        Thread.sleep(900)
        onMain { sheetView(it)!!.findViewById<RecyclerView>(R.id.rvCommissions).findViewHolderForAdapterPosition(1)!!.itemView.performClick() }
        Thread.sleep(900)
        shot("25_change_exam")
        onMain { sheetView(it)!!.findViewById<View>(R.id.fieldPost).performClick() }
        Thread.sleep(1200)
        onMain { sheetView(it)!!.findViewById<RecyclerView>(R.id.rvPosts).findViewHolderForAdapterPosition(0)!!.itemView.performClick() }
        Thread.sleep(900)
        shot("26_change_exam_posts")
        onMain { sheetView(it)!!.findViewById<View>(R.id.btnSavePost).performClick() }
        Thread.sleep(1200)
        shot("27_exam_changed")
        assertTrue(AppPrefs.commissionCode == "KPPSC" && AppPrefs.postTitle == "Assistant")
        onMain { it.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.practiceFragment }
        waitUntil { it.findViewById<View>(R.id.toolMock)?.isShown == true }
        Thread.sleep(1500)
        shot("28_practice")
        onMain { it.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.coursesFragment }
        waitUntil { (it.findViewById<RecyclerView>(R.id.rvLectures)?.childCount ?: 0) > 1 }
        Thread.sleep(1200)
        shot("29_courses")
        onMain { it.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.profileFragment }
        waitUntil { it.findViewById<View>(R.id.menuLogout)?.isShown == true }
        Thread.sleep(1200)
        shot("30_profile")
        onMain { it.findViewById<View>(R.id.menuView).performClick() }
        waitUntil { it is com.shahacademy.app.ui.profile.EditProfileActivity && it.findViewById<android.widget.TextView>(R.id.etName)?.text?.isNotEmpty() == true }
        Thread.sleep(1500)
        shot("31_edit_profile")
    }

    private fun sheetView(activity: Activity): View? =
        (activity as? FragmentActivity)?.supportFragmentManager?.fragments.orEmpty()
            .flatMap { it.childFragmentManager.fragments + it }
            .flatMap { it.childFragmentManager.fragments + it }
            .filterIsInstance<ChangeExamSheet>().firstOrNull()?.view


    private fun launch(target: Class<out Activity>, extras: (Intent) -> Intent = { it }) {
        context.startActivity(extras(Intent(context, target)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        waitUntil { target.isInstance(it) }
    }

    private fun resumed(): Activity? =
        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).firstOrNull()

    private fun current(): Activity? {
        var activity: Activity? = null
        instrumentation.runOnMainSync { activity = resumed() }
        return activity
    }

    private fun waitUntil(timeoutMs: Long = 20000, check: (Activity) -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            var ok = false
            instrumentation.runOnMainSync { resumed()?.let { ok = runCatching { check(it) }.getOrDefault(false) } }
            if (ok) return
            Thread.sleep(25)
        }
        throw AssertionError("Timed out waiting on ${current()?.javaClass?.simpleName}")
    }

    private fun waitFor(id: Int) {
        waitUntil { it.findViewById<View>(id)?.let { v -> v.isShown && v.alpha > 0.99f } == true }
        Thread.sleep(700)
    }

    private fun onMain(block: (Activity) -> Unit) {
        val activity = current() ?: throw AssertionError("No resumed activity")
        instrumentation.runOnMainSync { block(activity) }
        instrumentation.waitForIdleSync()
    }

    private fun click(id: Int) {
        onMain { assertTrue(it.findViewById<View>(id).performClick()) }
    }

    private fun clickItem(listId: Int, position: Int) {
        onMain { it.findViewById<RecyclerView>(listId).findViewHolderForAdapterPosition(position)!!.itemView.performClick() }
    }

    private fun type(containerId: Int, fieldId: Int, text: String) {
        onMain { it.findViewById<View>(containerId).findViewById<EditText>(fieldId).setText(text) }
        Thread.sleep(400)
    }

    private fun settleKeyboard() {
        onMain {
            val view = it.currentFocus ?: it.window.decorView
            it.getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(view.windowToken, 0)
            view.clearFocus()
        }
        Thread.sleep(900)
    }

    private fun shot(name: String) {
        instrumentation.waitForIdleSync()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: throw AssertionError("Screenshot failed: $name")
        FileOutputStream(File(outDir, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
