package com.example

import com.example.data.AppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun normalizeMediaUrl_handlesRelativeAndAbsolutePaths() {
        assertEquals(
            "https://vw-docrat.vercel.app/images/polo.jpg",
            AppConfig.normalizeMediaUrl("/images/polo.jpg")
        )
        assertEquals(
            "https://cdn.example.com/car.png",
            AppConfig.normalizeMediaUrl("https://cdn.example.com/car.png")
        )
        assertEquals("", AppConfig.normalizeMediaUrl(null))
    }

    @Test
    fun calculateMonthlyInstalment_returnsPositiveEstimate() {
        val result = AppConfig.calculateMonthlyInstalment(
            vehiclePrice = 400_000.0,
            depositPercent = 10f,
            termMonths = 60,
            balloonPercent = 20f,
            annualInterestRatePercent = 11.75f
        )
        assertEquals(40_000.0, result.depositAmount, 0.01)
        assertEquals(80_000.0, result.balloonAmount, 0.01)
        assertTrue(result.monthlyInstalment in 6000.0..8000.0)
    }

    @Test
    fun generateId_matchesFirestoreSecurityRulePattern() {
        val id = AppConfig.generateId("lead")
        assertTrue(id.matches(Regex("^[a-zA-Z0-9_-]{2,128}$")))
    }
}
