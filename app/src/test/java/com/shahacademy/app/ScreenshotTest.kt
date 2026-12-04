package com.shahacademy.app

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.viewpager2.widget.ViewPager2
import com.github.takahirom.roborazzi.captureRoboImage
import com.shahacademy.app.ui.SplashActivity
import com.shahacademy.app.ui.auth.AuthActivity
import com.shahacademy.app.ui.home.MainActivity
import com.shahacademy.app.ui.onboarding.OnboardingActivity
import com.shahacademy.app.ui.setup.SetupActivity
import com.shahacademy.app.ui.pastpapers.PastPapersActivity
import com.shahacademy.app.ui.pastpapers.PaperDetailActivity
import com.shahacademy.app.ui.home.changeExam.ChangeExamSheet
import com.shahacademy.app.ui.quiz.QuizActivity
import com.shahacademy.app.ui.quiz.QuizResultActivity
import com.shahacademy.app.ui.quiz.QuizSession
import com.shahacademy.app.ui.quiz.ReviewAnswersActivity
import com.shahacademy.app.ui.quiz.ReviewQuestionActivity
import com.shahacademy.app.data.model.response.quiz.McqTestResponse
import com.shahacademy.app.utils.AppPrefs
import com.shahacademy.app.ui.extensions.hideProgress
import com.shahacademy.app.ui.extensions.showProgress
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w375dp-h812dp-port-xxhdpi")
class ScreenshotTest {

    @org.junit.Before
    fun onlineNetwork() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val cm = context.getSystemService(android.net.ConnectivityManager::class.java)
        val caps = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
        org.robolectric.Shadows.shadowOf(caps).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        org.robolectric.Shadows.shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    private fun settle(view: android.view.View) {
        view.clearAnimation()
        if (view is android.view.ViewGroup) {
            androidx.transition.TransitionManager.endTransitions(view)
            view.layoutAnimation = null
            for (i in 0 until view.childCount) settle(view.getChildAt(i))
        }
    }

    private fun deviceInsets(activity: Activity) {
        val root = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val density = activity.resources.displayMetrics.density
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, (STATUS_BAR_DP * density).toInt(), 0, (NAV_BAR_DP * density).toInt()))
            .build()
        ViewCompat.dispatchApplyWindowInsets(root, insets)
        root.measure(
            View.MeasureSpec.makeMeasureSpec(root.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(root.height, View.MeasureSpec.EXACTLY)
        )
        root.layout(root.left, root.top, root.right, root.bottom)
    }

    private fun shot(activity: Activity, name: String) {
        deviceInsets(activity)
        settle(activity.window.decorView)
        val file = File("build/outputs/roborazzi/$name.png")
        activity.window.decorView.captureRoboImage(file.path)
    }

    private fun idle(ms: Long) = ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS)

    private fun <A : Activity> ActivityScenario<A>.waitFor(id: Int) {
        val end = System.currentTimeMillis() + 15000
        var visible = false
        while (!visible && System.currentTimeMillis() < end) {
            Thread.sleep(40)
            idle(40)
            onActivity { visible = it.findViewById<View>(id)?.let { v -> v.isShown && v.alpha > 0.99f } == true }
        }
        idle(1000)
    }

    private fun <A : Activity> ActivityScenario<A>.act(block: (A) -> Unit) = onActivity { block(it) }

    companion object {
        private const val STATUS_BAR_DP = 44
        private const val NAV_BAR_DP = 8
    }

    private fun <T : android.view.View> Activity.view(id: Int): T = findViewById(id)

    private fun RecyclerView.clickAt(position: Int) {
        findViewHolderForAdapterPosition(position)!!.itemView.performClick()
    }

    @Test
    fun splash() {
        ActivityScenario.launch(SplashActivity::class.java).use { s ->
            s.act { shot(it, "01_splash_white") }
            idle(1100)
            s.act { shot(it, "02_splash_green") }
        }
    }

    @Test
    fun onboarding() {
        ActivityScenario.launch(OnboardingActivity::class.java).use { s ->
            idle(2500)
            s.act { shot(it, "03_onboarding_1") }
            for (page in 1..2) {
                s.act { it.view<ViewPager2>(R.id.vpHero).setCurrentItem(page, true) }
                idle(2500)
                s.act { shot(it, "0${3 + page}_onboarding_${page + 1}") }
            }
        }
    }

    @Test
    fun authSignupFlow() {
        ActivityScenario.launch(AuthActivity::class.java).use { s ->
            idle(1500)
            s.act { shot(it, "06_auth_create_account") }
            s.act { it.view<android.view.View>(R.id.btnGoogleSignup).performClick() }
            s.waitFor(R.id.secVerifyPhone)
            s.act { it.findViewById<android.view.View>(R.id.phoneVerify).findViewById<EditText>(R.id.etPhone).setText("3001234567") }
            idle(800)
            s.act { shot(it, "07_auth_verify_phone") }
            s.act { it.view<android.view.View>(R.id.btnVerifySend).performClick() }
            s.waitFor(R.id.secVerifyOtp)
            s.act { it.findViewById<android.view.View>(R.id.otpVerify).findViewById<EditText>(R.id.etCode).setText("482") }
            idle(800)
            s.act { shot(it, "08_auth_verify_code") }
        }
    }

    @Test
    fun authLoginFlow() {
        ActivityScenario.launch(AuthActivity::class.java).use { s ->
            idle(1500)
            s.act { it.view<android.view.View>(R.id.tvGoLogin).performClick() }
            idle(800)
            s.act { it.findViewById<android.view.View>(R.id.phoneLogin).findViewById<EditText>(R.id.etPhone).setText("3001234567") }
            idle(500)
            s.act { shot(it, "09_auth_login") }
            s.act { it.view<android.view.View>(R.id.btnLoginSend).performClick() }
            s.waitFor(R.id.secLoginOtp)
            s.act { it.findViewById<android.view.View>(R.id.otpLogin).findViewById<EditText>(R.id.etCode).setText("482163") }
            idle(800)
            s.act { shot(it, "10_auth_welcome_back") }
        }
    }

    @Test
    fun setupFlow() {
        ActivityScenario.launch(SetupActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<RecyclerView>(R.id.rvCommissions).childCount > 0 }
            }
            idle(1500)
            s.act { it.view<RecyclerView>(R.id.rvCommissions).clickAt(0) }
            idle(800)
            s.act { shot(it, "11_setup_commission") }
            s.act { it.view<android.view.View>(R.id.btnContinue).performClick() }
            idle(1500)
            s.act { it.view<RecyclerView>(R.id.rvPosts).clickAt(1) }
            idle(800)
            s.act { shot(it, "12_setup_posts") }
            s.act { it.view<android.view.View>(R.id.btnContinue).performClick() }
            idle(1500)
            s.act { it.view<RecyclerView>(R.id.rvSources).clickAt(0) }
            idle(800)
            s.act { shot(it, "13_setup_hear_about") }
            s.act { it.view<android.view.View>(R.id.btnContinue).performClick() }
            idle(500)
            assertTrue(AppPrefs.isSetupCompleted)
            assertTrue(AppPrefs.postTitle == "Sub Inspector")
        }
    }

    @Test
    fun homeLoader() {
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            idle(1000)
            assertTrue(org.robolectric.shadows.ShadowDialog.getShownDialogs().none { it is com.shahacademy.app.ui.generalSheets.ProgressDialog })

            s.act { it.showProgress() }
            idle(400)
            val demo = org.robolectric.shadows.ShadowDialog.getShownDialogs()
                .first { it is com.shahacademy.app.ui.generalSheets.ProgressDialog }
            assertTrue(demo.isShowing)
            com.github.takahirom.roborazzi.captureScreenRoboImage("build/outputs/roborazzi/15_home_loader.png")
            s.act { it.hideProgress() }
            idle(400)
            assertTrue(!demo.isShowing)
        }
    }

    @Test
    @Config(qualifiers = "w375dp-h1025dp-port-xxhdpi")
    fun home() {
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postTitle = "Sub Inspector"
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<RecyclerView>(R.id.rvPrepare).childCount > 0 }
            }
            idle(1500)
            s.act { shot(it, "14_home") }
        }
    }

    @Test
    fun pastPapers() {
        ActivityScenario.launch(PastPapersActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<RecyclerView>(R.id.rvPapers).childCount > 3 }
            }
            idle(1500)
            s.act { shot(it, "16_past_papers") }
            s.act { (it.findViewById<android.view.View>(2023) as android.widget.Checkable).isChecked = true }
            var filtered = false
            val until = System.currentTimeMillis() + 5000
            while (!filtered && System.currentTimeMillis() < until) {
                Thread.sleep(40)
                idle(40)
                s.act { filtered = it.view<RecyclerView>(R.id.rvPapers).adapter!!.itemCount == 1 + 1 + 4 }
            }
            assertTrue(filtered)
        }
    }

    @Test
    fun paperDetail() {
        val intent = android.content.Intent(androidx.test.core.app.ApplicationProvider.getApplicationContext(), PaperDetailActivity::class.java)
            .putExtra(PaperDetailActivity.EXTRA_PAPER_ID, 2401)
        ActivityScenario.launch<PaperDetailActivity>(intent).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<android.view.ViewGroup>(R.id.subjects).childCount > 0 }
            }
            idle(1200)
            s.act { shot(it, "17_paper_detail") }
            s.act { it.view<android.view.View>(R.id.tabEvening).performClick() }
            idle(800)
            s.act { assertTrue(it.view<android.widget.TextView>(R.id.tvAbout).text.contains("Evening")) }
        }
    }

    @Test
    fun quizFlow() {
        val intent = android.content.Intent(androidx.test.core.app.ApplicationProvider.getApplicationContext(), QuizActivity::class.java)
            .putExtra(QuizActivity.EXTRA_TEST_ID, 9001)
            .putExtra(QuizActivity.EXTRA_START_INDEX, 6)
        ActivityScenario.launch<QuizActivity>(intent).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<android.view.ViewGroup>(R.id.options).childCount == 4 }
            }
            idle(1200)
            s.act { shot(it, "18_quiz_question") }
            s.act { it.view<android.view.ViewGroup>(R.id.options).getChildAt(1).performClick() }
            idle(800)
            s.act { shot(it, "19_quiz_selected") }
            s.act { it.view<android.view.View>(R.id.btnPrimary).performClick() }
            idle(1500)
            s.act { shot(it, "20_quiz_checked") }
            s.act { assertTrue(QuizSession.answers.values.contains("B") && QuizSession.incorrectCount == 1) }
        }
    }

    private fun seedSession() {
        val json = File("src/main/assets/fake_api/mcq_test.json").readText()
        val test = com.google.gson.Gson().fromJson(json, McqTestResponse::class.java)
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
    fun quizResult() {
        seedSession()
        ActivityScenario.launch(QuizResultActivity::class.java).use { s ->
            idle(1800)
            s.act { shot(it, "21_quiz_result") }
        }
    }

    @Test
    @Config(qualifiers = "w375dp-h923dp-port-xxhdpi")
    fun reviewAnswers() {
        seedSession()
        ActivityScenario.launch(ReviewAnswersActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 10000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<RecyclerView>(R.id.rvReview).childCount > 1 }
            }
            idle(1200)
            s.act { shot(it, "22_review_answers") }
            s.act {
                val card = it.view<RecyclerView>(R.id.rvReview).findViewHolderForAdapterPosition(1)!!.itemView.findViewById<android.view.View>(R.id.card)
                assertTrue(card.performClick())
                val next = org.robolectric.Shadows.shadowOf(it).nextStartedActivity
                assertTrue(next.component?.className == ReviewQuestionActivity::class.java.name)
            }
        }
    }

    @Test
    fun reviewQuestion() {
        seedSession()
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = ReviewQuestionActivity.intent(ctx, QuizSession.questions.map { it.id }, 1)
        ActivityScenario.launch<ReviewQuestionActivity>(intent).use { s ->
            idle(1200)
            s.act {
                assertTrue(it.view<android.view.ViewGroup>(R.id.options).childCount == 4)
                assertTrue(!it.view<android.view.View>(R.id.tvStatus).isShown)
                shot(it, "23_review_question")
            }
            s.act { it.view<android.view.View>(R.id.btnNext).performClick() }
            idle(1200)
            s.act {
                assertTrue(it.view<android.widget.TextView>(R.id.tvCounter).text.toString() == "Question 3 of 20")
                assertTrue(it.view<android.view.View>(R.id.tvStatus).isShown)
                shot(it, "24_review_skipped")
            }
        }
    }

    @Test
    @Config(qualifiers = "w375dp-h811dp-port-xxhdpi")
    fun changeExam() {
        AppPrefs.commissionId = 1
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postId = 102
        AppPrefs.postTitle = "Sub Inspector"
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 15000
            var loaded = false
            while (!loaded && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { loaded = it.view<RecyclerView>(R.id.rvPrepare).childCount > 0 }
            }
            idle(1500)
            s.act { deviceInsets(it) }
            s.act { it.view<android.view.View>(R.id.pillCommission).performClick() }
            var sheet: ChangeExamSheet? = null
            val until = System.currentTimeMillis() + 10000
            while (System.currentTimeMillis() < until) {
                Thread.sleep(40)
                idle(40)
                s.act { a ->
                    sheet = a.supportFragmentManager.fragments.flatMap { it.childFragmentManager.fragments + it }
                        .flatMap { it.childFragmentManager.fragments + it }
                        .filterIsInstance<ChangeExamSheet>().firstOrNull()
                }
                val ready = sheet?.view?.findViewById<RecyclerView>(R.id.rvCommissions)?.childCount ?: 0
                if (ready == 6) break
            }
            idle(800)
            s.act { sheet!!.requireView().findViewById<RecyclerView>(R.id.rvCommissions).findViewHolderForAdapterPosition(1)!!.itemView.performClick() }
            idle(900)
            com.github.takahirom.roborazzi.captureScreenRoboImage("build/outputs/roborazzi/25_change_exam.png")
            s.act {
                val v = sheet!!.requireView()
                assertTrue(v.findViewById<android.widget.TextView>(R.id.tvPost).text.toString() == "Select a KPPSC post")
                assertTrue(!v.findViewById<android.view.View>(R.id.btnSave).isEnabled)
                v.findViewById<android.view.View>(R.id.fieldPost).performClick()
            }
            idle(1200)
            s.act { sheet!!.requireView().findViewById<RecyclerView>(R.id.rvPosts).findViewHolderForAdapterPosition(0)!!.itemView.performClick() }
            idle(900)
            com.github.takahirom.roborazzi.captureScreenRoboImage("build/outputs/roborazzi/26_change_exam_posts.png")
            s.act {
                val save = sheet!!.requireView().findViewById<android.widget.TextView>(R.id.btnSavePost)
                assertTrue(save.text.toString() == "Save · KPPSC Assistant")
                save.performClick()
            }
            idle(1200)
            assertTrue(AppPrefs.commissionCode == "KPPSC" && AppPrefs.postTitle == "Assistant" && AppPrefs.postId == 201)
            s.act {
                assertTrue(it.view<android.widget.TextView>(R.id.tvCommission).text.toString().contains("KPPSC"))
                shot(it, "27_exam_changed")
            }
        }
    }

    @Test
    fun practice() {
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postTitle = "Sub Inspector"
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            idle(1000)
            s.act { it.view<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.practiceFragment }
            val end = System.currentTimeMillis() + 10000
            var shown = false
            while (!shown && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { shown = it.findViewById<android.view.View>(R.id.toolMock)?.isShown == true }
            }
            idle(1200)
            s.act { shot(it, "28_practice") }
            s.act { it.view<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.homeFragment }
            var dots = 0
            val back = System.currentTimeMillis() + 10000
            while (dots == 0 && System.currentTimeMillis() < back) {
                Thread.sleep(40)
                idle(40)
                s.act { dots = it.findViewById<android.view.ViewGroup>(R.id.dots)?.takeIf { v -> v.isShown }?.childCount ?: 0 }
            }
            assertTrue(dots == 4)
        }
    }

    @Test
    @Config(qualifiers = "w375dp-h1210dp-port-xxhdpi")
    fun courses() {
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            idle(1000)
            s.act { it.view<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.coursesFragment }
            val end = System.currentTimeMillis() + 10000
            var count = 0
            while (count < 7 && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { count = it.findViewById<RecyclerView>(R.id.rvLectures)?.childCount ?: 0 }
            }
            assertTrue(count == 7)
            idle(800)
            s.act { shot(it, "29_courses") }
        }
    }

    @Test
    fun profile() {
        AppPrefs.commissionId = 1
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postId = 102
        AppPrefs.postTitle = "Sub Inspector"
        ActivityScenario.launch(MainActivity::class.java).use { s ->
            idle(1000)
            s.act { it.view<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.profileFragment }
            val end = System.currentTimeMillis() + 10000
            var ready = false
            while (!ready && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { ready = it.findViewById<android.widget.TextView>(R.id.tvName)?.text?.toString() == "Ali Khan" }
            }
            assertTrue(ready)
            idle(800)
            s.act {
                assertTrue(it.findViewById<android.widget.TextView>(R.id.tvInitials).text.toString() == "AK")
                shot(it, "30_profile")
            }
        }
    }

    @Test
    @Config(qualifiers = "w375dp-h1288dp-port-xxhdpi")
    fun editProfile() {
        AppPrefs.commissionId = 1
        AppPrefs.commissionCode = "PPSC"
        AppPrefs.postId = 102
        AppPrefs.postTitle = "Sub Inspector"
        ActivityScenario.launch(com.shahacademy.app.ui.profile.EditProfileActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 10000
            var ready = false
            while (!ready && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act {
                    ready = it.findViewById<android.widget.TextView>(R.id.etName)?.text?.toString() == "Ali Khan" &&
                        it.findViewById<android.view.View>(R.id.selectPost)?.findViewById<android.widget.TextView>(R.id.tvValue)?.text?.toString() == "Sub Inspector"
                }
            }
            assertTrue(ready)
            idle(800)
            s.act { shot(it, "31_edit_profile") }
            s.act {
                it.findViewById<android.widget.EditText>(R.id.etName).setText("Sara Ahmed")
                it.findViewById<android.view.View>(R.id.btnSave).performClick()
            }
            val until = System.currentTimeMillis() + 5000
            var finished = false
            while (!finished && System.currentTimeMillis() < until) {
                Thread.sleep(40)
                idle(40)
                s.act { finished = it.isFinishing }
            }
            assertTrue(finished && AppPrefs.userName == "Sara Ahmed")
            assertTrue(AppPrefs.city == "Lahore" && AppPrefs.targetExamYear == 2027)
        }
    }

    @Test
    fun cropPhoto() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val source = android.net.Uri.parse("android.resource://${ctx.packageName}/${R.drawable.img_teacher_saad}")
        val intent = com.shahacademy.app.ui.profile.CropPhotoActivity.Contract().createIntent(ctx, source)
        ActivityScenario.launch<com.shahacademy.app.ui.profile.CropPhotoActivity>(intent).use { s ->
            idle(1500)
            s.act {
                assertTrue(it.findViewById<android.view.View>(R.id.btnDone).isShown)
                shot(it, "32_crop_photo")
            }
        }
    }

    @Test
    fun dobPicker() {
        ActivityScenario.launch(com.shahacademy.app.ui.profile.EditProfileActivity::class.java).use { s ->
            val end = System.currentTimeMillis() + 10000
            var ready = false
            while (!ready && System.currentTimeMillis() < end) {
                Thread.sleep(40)
                idle(40)
                s.act { ready = it.findViewById<android.widget.TextView>(R.id.tvDob)?.text?.toString() == "14 / 03 / 2001" }
            }
            assertTrue(ready)
            idle(800)
            s.act { it.findViewById<android.view.View>(R.id.fieldDob).performClick() }
            idle(1200)
            s.act {
                val picker = (it as androidx.fragment.app.FragmentActivity).supportFragmentManager.findFragmentByTag("dob_picker")
                assertTrue(picker is com.google.android.material.datepicker.MaterialDatePicker<*>)
            }
            com.github.takahirom.roborazzi.captureScreenRoboImage("build/outputs/roborazzi/33_dob_picker.png")
        }
    }
}
