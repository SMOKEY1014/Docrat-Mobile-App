package com.example

import com.example.data.AppConfig
import com.example.data.CachedCustomerProfile
import com.example.data.CustomerProfile
import com.example.data.LoyaltyTier
import com.example.data.SavedVehicle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun loyaltyTier_resolvesFromPointsAndProgression() {
        assertEquals(LoyaltyTier.MEMBER, LoyaltyTier.fromPoints(0))
        assertEquals(LoyaltyTier.MEMBER, LoyaltyTier.fromPoints(49))
        assertEquals(LoyaltyTier.SILVER, LoyaltyTier.fromPoints(50))
        assertEquals(LoyaltyTier.GOLD, LoyaltyTier.fromPoints(150))
        assertEquals(LoyaltyTier.PLATINUM, LoyaltyTier.fromPoints(300))
        assertEquals(15, LoyaltyTier.PLATINUM.discountPercent)
        assertNull(LoyaltyTier.PLATINUM.nextTier())
        assertEquals(LoyaltyTier.GOLD, LoyaltyTier.SILVER.nextTier())
    }

    @Test
    fun customerProfile_memberCodeAndRecoveryPhoneRoundTrip() {
        val profile = CustomerProfile(uid = "abcdef123456", phone = "0821234567", recoveryPhone = "0839876543")
        assertEquals("DG-ABCDEF", profile.memberCode)
        assertEquals("DG-GUEST", CustomerProfile(uid = "").memberCode)
        val restored = CachedCustomerProfile.fromModel(profile).toModel()
        assertEquals("0839876543", restored.recoveryPhone)
        assertEquals("0821234567", restored.phone)
    }

    @Test
    fun savedVehicle_formatsDisplayTitleAndSubtitle() {
        val nicknamed = SavedVehicle(
            nickname = "Daily Polo",
            make = "Volkswagen",
            model = "Polo GTI",
            year = 2023,
            colour = "Pure White",
            registrationNumber = "NN 12345"
        )
        assertEquals("Daily Polo", nicknamed.displayTitle)
        assertEquals("Volkswagen Polo GTI • 2023 • Pure White", nicknamed.subtitleLine)

        val unnamed = SavedVehicle(make = "Volkswagen", model = "Tiguan", year = 2024)
        assertEquals("2024 Volkswagen Tiguan", unnamed.displayTitle)
    }
}
