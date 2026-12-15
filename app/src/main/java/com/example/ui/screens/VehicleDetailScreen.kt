package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppConfig
import com.example.data.LeadTypes
import com.example.data.Vehicle
import com.example.ui.LeadDraft
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SpecBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.VwOutlinedCard
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwDeepBlue
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSurfaceOffWhite

@Composable
fun VehicleDetailScreen(
    vehicle: Vehicle?,
    homeBranchName: String,
    onBack: () -> Unit,
    onOpenLeadSheet: (LeadDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = vehicle?.title?.ifBlank { "${vehicle.year} ${vehicle.make} ${vehicle.model}" }
                ?: "Vehicle Details",
            subtitle = if (homeBranchName.isNotBlank()) "Home Branch: $homeBranchName" else null,
            onBack = onBack
        )

        if (vehicle == null) {
            EmptyStateView(
                icon = Icons.Filled.DirectionsCar,
                title = "Vehicle Unavailable",
                subtitle = "This vehicle may have been sold or removed from stock."
            )
            return@Column
        }

        var depositPct by remember(vehicle.id) { mutableFloatStateOf(10f) }
        var termMonths by remember(vehicle.id) { mutableIntStateOf(60) }
        var balloonPct by remember(vehicle.id) { mutableFloatStateOf(20f) }
        var interestRatePct by remember(vehicle.id) { mutableFloatStateOf(11.75f) }

        val estimate = remember(vehicle.price, depositPct, termMonths, balloonPct, interestRatePct) {
            AppConfig.calculateMonthlyInstalment(
                vehiclePrice = vehicle.price,
                depositPercent = depositPct,
                termMonths = termMonths,
                balloonPercent = balloonPct,
                annualInterestRatePercent = interestRatePct
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Swipeable Photo Gallery
            item {
                val gallery = vehicle.images
                if (gallery.isEmpty()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_showroom),
                        contentDescription = stringResource(R.string.cd_vehicle_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                    )
                } else {
                    val pagerState = rememberPagerState(pageCount = { gallery.size })
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .background(VwInk)
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            AsyncImage(
                                model = gallery[page],
                                contentDescription = stringResource(R.string.cd_vehicle_photo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VwInk.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1} / ${gallery.size}",
                                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                color = VwCanvasWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Title, Price & Home Branch
            item {
                VwOutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (vehicle.category.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = VwNavy
                                ) {
                                    Text(
                                        text = vehicle.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VwCanvasWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (homeBranchName.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = VwSkyLight
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = VwNavy,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Stocked at $homeBranchName",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = VwNavy
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = vehicle.title.ifBlank { "${vehicle.year} ${vehicle.make} ${vehicle.model}" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = VwInk
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = vehicle.displayPrice,
                                style = TabularNumTextStyle.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = VwNavy
                            )
                            if (vehicle.monthlyFrom.isNotBlank()) {
                                Text(
                                    text = "From ${vehicle.monthlyFrom}",
                                    style = TabularNumTextStyle.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = VwSkyAccent
                                )
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = VwHairlineBorder)

                        // Full Spec Grid
                        Text(
                            text = "Vehicle Specifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = VwInk
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBadge("Year", vehicle.year.toString(), Modifier.weight(1f))
                            SpecBadge("Mileage", AppConfig.formatMileage(vehicle.mileage), Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBadge("Transmission", vehicle.transmission, Modifier.weight(1f))
                            SpecBadge("Fuel Type", vehicle.fuelType, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpecBadge("Body Style", vehicle.bodyStyle, Modifier.weight(1f))
                            SpecBadge("Colour", vehicle.colour, Modifier.weight(1f))
                        }
                        if (vehicle.powerKw.isNotBlank() || vehicle.fuelEconomy.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SpecBadge(
                                    "Power",
                                    if (vehicle.powerKw.contains("kw", true)) vehicle.powerKw else "${vehicle.powerKw} kW",
                                    Modifier.weight(1f)
                                )
                                SpecBadge("Economy", vehicle.fuelEconomy, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Interactive Finance & Balloon Payment Calculator
            item {
                VwOutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(VwSkyLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Calculate,
                                    contentDescription = null,
                                    tint = VwNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Finance & Balloon Calculator",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VwInk
                                )
                                Text(
                                    text = "Adjust deposit, term, balloon & interest rate",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VwSlateMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VwNavy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "ESTIMATED MONTHLY INSTALMENT",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = VwCanvasWhite.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "${AppConfig.formatZar(estimate.monthlyInstalment)} / month",
                                    style = TabularNumTextStyle.copy(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = VwCanvasWhite
                                )
                                Text(
                                    text = "Deposit ${AppConfig.formatZar(estimate.depositAmount)} • Balloon ${AppConfig.formatZar(estimate.balloonAmount)} • $termMonths months",
                                    style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                    color = VwSkyLight
                                )
                            }
                        }

                        CalculatorSliderRow(
                            label = "Deposit",
                            valueDisplay = "${depositPct.toInt()}% (${AppConfig.formatZar(estimate.depositAmount)})",
                            value = depositPct,
                            onValueChange = { depositPct = it },
                            valueRange = 0f..40f,
                            steps = 7
                        )

                        Text(
                            text = "Repayment Term ($termMonths months)",
                            style = MaterialTheme.typography.labelLarge,
                            color = VwInk
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(24, 36, 48, 60, 72).forEach { months ->
                                val active = termMonths == months
                                Surface(
                                    onClick = { termMonths = months },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) VwNavy else VwSurfaceOffWhite,
                                    border = BorderStroke(1.dp, if (active) VwNavy else VwHairlineBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${months}m",
                                        style = TabularNumTextStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (active) VwCanvasWhite else VwInk,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        CalculatorSliderRow(
                            label = "Balloon / Residual",
                            valueDisplay = "${balloonPct.toInt()}% (${AppConfig.formatZar(estimate.balloonAmount)})",
                            value = balloonPct,
                            onValueChange = { balloonPct = it },
                            valueRange = 0f..40f,
                            steps = 7
                        )

                        CalculatorSliderRow(
                            label = "Interest Rate (p.a.)",
                            valueDisplay = String.format("%.2f%%", interestRatePct),
                            value = interestRatePct,
                            onValueChange = { interestRatePct = it },
                            valueRange = 7f..18f,
                            steps = 21
                        )

                        Text(
                            text = "Note: Indicative estimate excluding initiation and monthly service fees. Subject to bank approval.",
                            style = MaterialTheme.typography.labelSmall,
                            color = VwSlateMuted
                        )
                    }
                }
            }

            // Direct Action Buttons
            item {
                val vehicleTitle = vehicle.title.ifBlank { "${vehicle.year} ${vehicle.make} ${vehicle.model}" }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onOpenLeadSheet(
                                LeadDraft(
                                    leadType = LeadTypes.VEHICLE_INQUIRY,
                                    title = "Enquire About Vehicle",
                                    subtitle = "$vehicleTitle • ${vehicle.displayPrice}",
                                    defaultSubject = "Vehicle Enquiry: $vehicleTitle",
                                    defaultDetails = "Vehicle: $vehicleTitle (${vehicle.year})\nPrice: ${vehicle.displayPrice}\nHome Branch: $homeBranchName\n\nI would like more information about this vehicle.",
                                    homeDealershipId = vehicle.homeDealershipId.takeIf { it.isNotBlank() }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("vehicle_enquire_btn")
                    ) {
                        Text("Enquire About Vehicle", style = MaterialTheme.typography.labelLarge)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onOpenLeadSheet(
                                    LeadDraft(
                                        leadType = LeadTypes.TEST_DRIVE,
                                        title = "Book Test Drive",
                                        subtitle = vehicleTitle,
                                        defaultSubject = "Test Drive: $vehicleTitle",
                                        defaultDetails = "Vehicle: $vehicleTitle\nHome Branch: $homeBranchName\nPreferred Date & Time: ",
                                        homeDealershipId = vehicle.homeDealershipId.takeIf { it.isNotBlank() }
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, VwNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("vehicle_test_drive_btn")
                        ) {
                            Text("Book Test Drive", color = VwNavy)
                        }

                        Button(
                            onClick = {
                                onOpenLeadSheet(
                                    LeadDraft(
                                        leadType = LeadTypes.FINANCE,
                                        title = "Apply for Finance",
                                        subtitle = vehicleTitle,
                                        defaultSubject = "Finance Application: $vehicleTitle",
                                        defaultDetails = buildString {
                                            appendLine("Vehicle: $vehicleTitle")
                                            appendLine("Retail Price: ${vehicle.displayPrice}")
                                            appendLine("Deposit: ${depositPct.toInt()}% (${AppConfig.formatZar(estimate.depositAmount)})")
                                            appendLine("Term: $termMonths months")
                                            appendLine("Balloon: ${balloonPct.toInt()}% (${AppConfig.formatZar(estimate.balloonAmount)})")
                                            appendLine("Estimated Rate: ${String.format("%.2f%%", interestRatePct)}")
                                            appendLine("Estimated Monthly: ${AppConfig.formatZar(estimate.monthlyInstalment)}")
                                        },
                                        homeDealershipId = vehicle.homeDealershipId.takeIf { it.isNotBlank() }
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VwDeepBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("vehicle_apply_finance_btn")
                        ) {
                            Text("Apply Finance")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorSliderRow(
    label: String,
    valueDisplay: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = VwInk
            )
            Text(
                text = valueDisplay,
                style = TabularNumTextStyle.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = VwNavy
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = VwNavy,
                activeTrackColor = VwNavy,
                inactiveTrackColor = VwHairlineBorder
            )
        )
    }
}
