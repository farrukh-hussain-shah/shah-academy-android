package com.shahacademy.app

import com.google.gson.Gson
import com.shahacademy.app.data.model.response.home.HomeResponse
import com.shahacademy.app.data.model.response.onboarding.OnboardingDataResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FakeApiJsonTest {

    private val gson = Gson()

    private fun read(name: String) = File("src/main/assets/fake_api/$name").readText()

    @Test
    fun homeResponseParsesAndIsConsistent() {
        val home = gson.fromJson(read("home.json"), HomeResponse::class.java)

        val subjects = home.subjects.orEmpty()
        assertTrue(subjects.isNotEmpty())
        assertEquals(subjects.size, subjects.map { it.code }.toSet().size)
        assertEquals(subjects.size, subjects.map { it.position }.toSet().size)

        val prepare = home.prepare.orEmpty()
        assertEquals(prepare.size, prepare.map { it.type }.toSet().size)
        assertEquals(prepare.size, prepare.map { it.position }.toSet().size)

        val papers = prepare.first { it.type == "PAST_PAPERS" }.pastPapers!!
        val years = papers.years.orEmpty()
        assertEquals(years.sortedByDescending { it.year }, years.sortedBy { it.position })
        years.forEach { assertEquals(it.count, it.papers.orEmpty().size) }
        assertEquals(papers.total, years.sumOf { it.count })

        val mock = prepare.first { it.type == "MOCK_TESTS" }.mockTests!!
        assertEquals(mock.total, mock.attempted + mock.remaining)
        assertEquals(mock.attempted, mock.tests.orEmpty().count { it.attempted })
    }

    @Test
    fun onboardingResponseParses() {
        val data = gson.fromJson(read("onboarding.json"), OnboardingDataResponse::class.java)
        assertTrue(data.commissions.orEmpty().all { it.posts.orEmpty().isNotEmpty() })
        assertTrue(data.referralSources.orEmpty().isNotEmpty())
    }
}
