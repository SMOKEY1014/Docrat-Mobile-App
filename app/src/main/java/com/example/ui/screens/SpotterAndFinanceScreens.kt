package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConfig
import com.example.data.LeadTypes
import com.example.ui.LeadDraft
import com.example.ui.LeadSubmissionState
import com.example.ui.VwUiState
import com.example.ui.components.PopiaConsentRow
import com.example.ui.components.PopiaPrivacyDialog
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.VwOutlinedCard
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwErrorLight
import com.example.ui.theme.VwErrorRed
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSuccessGreen
import com.example.ui.theme.VwSuccessLight
import com.example.ui.theme.VwSurfaceOffWhite

@Composable
fun SpotterScreen(
    uiState: VwUiState,
    leadState: LeadSubmissionState,
    onSubmitSpotterLead: (
        fullName: String,
        phone: String,
        email: String,
        subject: String,
        details: String,
        branchId: String
    ) -> Unit,
    onResetLead: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var referrerName by remember { mutableStateOf("") }
    var referrerPhone by remember { mutableStateOf("") }
    var referrerEmail by remember { mutableStateOf("") }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var vehicleInterest by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var branchId by remember(uiState.selectedBranch, uiState.dealerships) {
        mutableStateOf(uiState.selectedBranch?.id ?: uiState.dealerships.firstOrNull()?.id.orEmpty())
    }
    var popiaAccepted by remember { mutableStateOf(false) }
    var showPopia by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    if (showPopia) {
        PopiaPrivacyDialog(onDismiss = { showPopia = false })
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VwNavy,
        unfocusedBorderColor = VwHairlineBorder,
        focusedLabelColor = VwNavy
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "Spotter Program",
            subtitle = "Refer a buyer & earn commission",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VwNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Campaign, null, tint = VwSkyAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Refer a Friend. Earn Commission.",
                                style = MaterialTheme.typography.titleLarge,
                                color = VwCanvasWhite
                            )
                        }
                        Text(
                            text = "Know someone looking for a new or pre-owned Volkswagen? Submit their referral before they visit a showroom. Once their purchase is delivered, our dealership team pays out your spotter commission.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VwCanvasWhite.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                VwOutlinedCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (leadState is LeadSubmissionState.Success) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VwSuccessLight)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = VwSuccessGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Spotter Referral Registered",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = VwSuccessGreen
                                    )
                                }
                                Text(leadState.message, style = MaterialTheme.typography.bodyMedium, color = VwInk)
                                Text(
                                    text = "Reference: ${leadState.leadId}",
                                    style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                    color = VwSlateMuted
                                )
                                Button(
                                    onClick = onResetLead,
                                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy)
                                ) {
                                    Text("Register Another Referral")
                                }
                            }
                        } else {
                            Text("Your Details (Spotter)", style = MaterialTheme.typography.titleMedium, color = VwNavy)
                            OutlinedTextField(
                                value = referrerName,
                                onValueChange = { referrerName = it },
                                label = { Text("Your Full Name *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = referrerPhone,
                                onValueChange = { referrerPhone = it },
                                label = { Text("Your Phone Number *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = referrerEmail,
                                onValueChange = { referrerEmail = it },
                                label = { Text("Your Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("Prospective Buyer Details", style = MaterialTheme.typography.titleMedium, color = VwNavy)
                            OutlinedTextField(
                                value = buyerName,
                                onValueChange = { buyerName = it },
                                label = { Text("Buyer Full Name *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = buyerPhone,
                                onValueChange = { buyerPhone = it },
                                label = { Text("Buyer Phone Number *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = vehicleInterest,
                                onValueChange = { vehicleInterest = it },
                                label = { Text("Vehicle / Budget of Interest") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Additional Notes") },
                                minLines = 2,
                                maxLines = 4,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (uiState.dealerships.isNotEmpty()) {
                                Text("Preferred Dealership Branch", style = MaterialTheme.typography.labelLarge, color = VwInk)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.dealerships.take(3).forEach { b ->
                                        val selected = b.id == branchId
                                        Surface(
                                            onClick = { branchId = b.id },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) VwNavy else VwSurfaceOffWhite,
                                            border = BorderStroke(1.dp, if (selected) VwNavy else VwHairlineBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = b.displayTitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) VwCanvasWhite else VwInk,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            PopiaConsentRow(
                                checked = popiaAccepted,
                                onCheckedChange = { popiaAccepted = it },
                                onViewPolicy = { showPopia = true }
                            )

                            val displayError = validationError ?: (leadState as? LeadSubmissionState.Error)?.message
                            if (!displayError.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(VwErrorLight)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Info, null, tint = VwErrorRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(displayError, style = MaterialTheme.typography.bodySmall, color = VwErrorRed)
                                }
                            }

                            Button(
                                onClick = {
                                    validationError = when {
                                        referrerName.trim().length < 2 -> "Enter your full name."
                                        referrerPhone.trim().length < 7 -> "Enter your valid phone number."
                                        !referrerEmail.trim().contains("@") -> "Enter your valid email."
                                        buyerName.trim().length < 2 -> "Enter the prospective buyer's name."
                                        buyerPhone.trim().length < 7 -> "Enter the buyer's phone number."
                                        branchId.isBlank() -> "Select a dealership branch."
                                        !popiaAccepted -> "Accept the POPIA privacy consent."
                                        else -> null
                                    }
                                    if (validationError == null) {
                                        val details = buildString {
                                            appendLine("Spotter Referrer: $referrerName ($referrerPhone)")
                                            appendLine("Prospective Buyer: ${buyerName.trim()}")
                                            appendLine("Buyer Phone: ${buyerPhone.trim()}")
                                            if (vehicleInterest.isNotBlank()) appendLine("Vehicle Interest: ${vehicleInterest.trim()}")
                                            if (notes.isNotBlank()) appendLine("Notes: ${notes.trim()}")
                                        }
                                        onSubmitSpotterLead(
                                            referrerName,
                                            referrerPhone,
                                            referrerEmail,
                                            "Spotter Referral: ${buyerName.trim()}",
                                            details,
                                            branchId
                                        )
                                    }
                                },
                                enabled = leadState !is LeadSubmissionState.Submitting,
                                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("spotter_submit_btn")
                            ) {
                                if (leadState is LeadSubmissionState.Submitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = VwCanvasWhite,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Submit Referral")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FinanceScreen(
    uiState: VwUiState,
    onOpenLeadSheet: (LeadDraft) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var vehiclePrice by remember { mutableFloatStateOf(420_000f) }
    var depositPct by remember { mutableFloatStateOf(10f) }
    var termMonths by remember { mutableIntStateOf(60) }
    var balloonPct by remember { mutableFloatStateOf(25f) }
    var interestRatePct by remember { mutableFloatStateOf(11.75f) }

    val estimate = remember(vehiclePrice, depositPct, termMonths, balloonPct, interestRatePct) {
        AppConfig.calculateMonthlyInstalment(
            vehiclePrice = vehiclePrice.toDouble(),
            depositPercent = depositPct,
            termMonths = termMonths,
            balloonPercent = balloonPct,
            annualInterestRatePercent = interestRatePct
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "Finance Calculator",
            subtitle = if (uiState.groupSettings.fspNumber.isNotBlank()) {
                "FSP ${uiState.groupSettings.fspNumber}"
            } else {
                "Monthly Instalment & Balloon Estimator"
            },
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VwNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ESTIMATED MONTHLY REPAYMENT",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = VwCanvasWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${AppConfig.formatZar(estimate.monthlyInstalment)} / pm",
                            style = TabularNumTextStyle.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = VwCanvasWhite
                        )
                        Text(
                            text = "Vehicle Price ${AppConfig.formatZar(vehiclePrice.toDouble())} • Principal ${AppConfig.formatZar(estimate.principalFinanced)}",
                            style = TabularNumTextStyle.copy(fontSize = 12.sp),
                            color = VwSkyLight
                        )
                    }
                }
            }

            item {
                VwOutlinedCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FinanceSlider("Vehicle Price", AppConfig.formatZar(vehiclePrice.toDouble()), vehiclePrice, { vehiclePrice = it }, 100_000f..1_500_000f, 27)
                        FinanceSlider("Deposit (${depositPct.toInt()}%)", AppConfig.formatZar(estimate.depositAmount), depositPct, { depositPct = it }, 0f..40f, 7)

                        Text("Repayment Term ($termMonths months)", style = MaterialTheme.typography.labelLarge, color = VwInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(12, 24, 36, 48, 60, 72).forEach { m ->
                                val active = termMonths == m
                                Surface(
                                    onClick = { termMonths = m },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) VwNavy else VwSurfaceOffWhite,
                                    border = BorderStroke(1.dp, if (active) VwNavy else VwHairlineBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${m}m",
                                        style = TabularNumTextStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                        color = if (active) VwCanvasWhite else VwInk,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        FinanceSlider("Balloon Payment (${balloonPct.toInt()}%)", AppConfig.formatZar(estimate.balloonAmount), balloonPct, { balloonPct = it }, 0f..40f, 7)
                        FinanceSlider("Interest Rate (p.a.)", String.format("%.2f%%", interestRatePct), interestRatePct, { interestRatePct = it }, 7f..18f, 21)

                        Button(
                            onClick = {
                                onOpenLeadSheet(
                                    LeadDraft(
                                        leadType = LeadTypes.FINANCE,
                                        title = "Apply for Finance Pre-Approval",
                                        subtitle = "Est. ${AppConfig.formatZar(estimate.monthlyInstalment)}/pm over $termMonths months",
                                        defaultSubject = "Finance Pre-Approval Request (${AppConfig.formatZar(vehiclePrice.toDouble())})",
                                        defaultDetails = buildString {
                                            appendLine("Target Vehicle Price: ${AppConfig.formatZar(vehiclePrice.toDouble())}")
                                            appendLine("Deposit: ${depositPct.toInt()}% (${AppConfig.formatZar(estimate.depositAmount)})")
                                            appendLine("Term: $termMonths months")
                                            appendLine("Balloon: ${balloonPct.toInt()}% (${AppConfig.formatZar(estimate.balloonAmount)})")
                                            appendLine("Interest Rate: ${String.format("%.2f%%", interestRatePct)}")
                                            appendLine("Estimated Instalment: ${AppConfig.formatZar(estimate.monthlyInstalment)} / pm")
                                        },
                                        homeDealershipId = uiState.selectedBranch?.id
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("finance_apply_preapproval_btn")
                        ) {
                            Text("Apply for Finance Pre-Approval")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceSlider(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    steps: Int
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = VwInk)
            Text(
                text = valueText,
                style = TabularNumTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = VwNavy
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = VwNavy,
                activeTrackColor = VwNavy,
                inactiveTrackColor = VwHairlineBorder
            )
        )
    }
}
