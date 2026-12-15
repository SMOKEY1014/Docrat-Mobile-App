package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

object AppConfig {
    const val BASE_WEB_URL = "https://vw-docrat.vercel.app"
    const val FIRESTORE_DATABASE_ID = "ai-studio-newcastlevolkswa-7e685877-dc66-4567-a29a-930dffb60f11"
    const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024 // 10 MB

    fun normalizeMediaUrl(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed
        return if (trimmed.startsWith("/")) {
            "$BASE_WEB_URL$trimmed"
        } else {
            "$BASE_WEB_URL/$trimmed"
        }
    }

    fun formatZar(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "ZA")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "R ${formatter.format(amount)}"
    }

    fun formatMileage(km: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "ZA")).apply {
            maximumFractionDigits = 0
        }
        return "${formatter.format(km)} km"
    }

    /**
     * Standard South African instalment & balloon payment calculator.
     * Calculates monthly payment using present-value amortization minus discounted balloon value.
     */
    fun calculateMonthlyInstalment(
        vehiclePrice: Double,
        depositPercent: Float,
        termMonths: Int,
        balloonPercent: Float,
        annualInterestRatePercent: Float
    ): FinanceEstimate {
        if (vehiclePrice <= 0.0 || termMonths <= 0) {
            return FinanceEstimate(0.0, 0.0, 0.0, 0.0, 0.0)
        }
        val depositAmount = vehiclePrice * (depositPercent / 100.0)
        val balloonAmount = vehiclePrice * (balloonPercent / 100.0)
        val principal = (vehiclePrice - depositAmount).coerceAtLeast(0.0)
        val monthlyRate = (annualInterestRatePercent / 100.0) / 12.0

        val monthlyPayment = if (monthlyRate <= 0.0) {
            ((principal - balloonAmount) / termMonths).coerceAtLeast(0.0)
        } else {
            val factor = (1.0 + monthlyRate).pow(termMonths)
            val discountedBalloon = balloonAmount / factor
            val amortizablePrincipal = (principal - discountedBalloon).coerceAtLeast(0.0)
            (amortizablePrincipal * monthlyRate * factor) / (factor - 1.0)
        }

        val totalRepayment = (monthlyPayment * termMonths) + balloonAmount + depositAmount
        val totalInterest = (totalRepayment - vehiclePrice).coerceAtLeast(0.0)

        return FinanceEstimate(
            monthlyInstalment = monthlyPayment,
            depositAmount = depositAmount,
            principalFinanced = principal,
            balloonAmount = balloonAmount,
            totalInterest = totalInterest
        )
    }

    fun generateId(prefix: String): String {
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        val rand = (1..6).map { chars.random() }.joinToString("")
        return "$prefix-${System.currentTimeMillis()}-$rand"
    }
}

data class FinanceEstimate(
    val monthlyInstalment: Double,
    val depositAmount: Double,
    val principalFinanced: Double,
    val balloonAmount: Double,
    val totalInterest: Double
)

object ExternalIntents {
    fun dialPhone(context: Context, phoneNumber: String) {
        val cleaned = phoneNumber.trim().replace(" ", "")
        if (cleaned.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsApp(context: Context, phoneNumber: String, prefilledMessage: String = "") {
        val digits = phoneNumber.filter { it.isDigit() }
        if (digits.isEmpty()) return
        val normalized = if (digits.startsWith("0") && digits.length == 10) {
            "27${digits.drop(1)}"
        } else {
            digits
        }
        val encodedText = Uri.encode(prefilledMessage)
        val url = if (encodedText.isNotEmpty()) {
            "https://wa.me/$normalized?text=$encodedText"
        } else {
            "https://wa.me/$normalized"
        }
        openUrl(context, url)
    }

    fun openMaps(
        context: Context,
        latitude: Double?,
        longitude: Double?,
        label: String,
        fallbackAddress: String
    ) {
        val uri = if (latitude != null && longitude != null && latitude != 0.0 && longitude != 0.0) {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode("$label $fallbackAddress")}")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri)
        runCatching { context.startActivity(intent) }
    }

    fun openUrl(context: Context, url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
        runCatching { context.startActivity(intent) }
    }
}
