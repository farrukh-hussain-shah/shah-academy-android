package com.shahacademy.app

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.shahacademy.app.ui.SplashActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenFlowTest {

    @get:Rule
    val rule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun splashShowsBrandThenOpensOnboarding() {
        onView(withId(R.id.cardLogo)).check(matches(isDisplayed()))
        onView(withId(R.id.tvTitle)).check(matches(isDisplayed()))

        Thread.sleep(3200)
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        onView(withId(R.id.vpHero)).check(matches(isDisplayed()))
    }
}
