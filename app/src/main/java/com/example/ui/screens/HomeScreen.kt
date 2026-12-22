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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppConfig
import com.example.data.ExternalIntents
import com.example.data.LeadTypes
import com.example.data.Promotion
import com.example.data.Vehicle
import com.example.ui.CustomerUiState
import com.example.ui.LeadDraft
import com.example.ui.VwUiState
import com.example.ui.components.SectionHeader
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
fun HomeScreen(
    uiState: VwUiState,
    customerState: CustomerUiState,
    getBranchName: (String) -> String,
    onNavigateShowroom: () -> Unit,
    onNavigateSpecials: () -> Unit,
    onNavigateService: () -> Unit,
    onNavigateRoadside: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenVehicle: (String) -> Unit,
    onOpenLeadSheet: (LeadDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val branch = uiState.selectedBranch

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Architectural Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VwInk,
                border = BorderStroke(1.dp, VwHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_showroom),
                        contentDescription = "Newcastle Volkswagen showroom",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VwInk.copy(alpha = 0.25f),
                                        VwInk.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VwCanvasWhite.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = branch?.name?.ifBlank { branch.displayTitle }
                                    ?: uiState.groupSettings.groupName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = VwNavy,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "German Precision.\nLocal Commitment.",
                                style = MaterialTheme.typography.headlineLarge,
                                color = VwCanvasWhite
                            )
                            Text(
                                text = uiState.groupSettings.testDriveHoursSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = VwCanvasWhite.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onNavigateShowroom,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VwSkyAccent,
                                    contentColor = VwCanvasWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("hero_browse_stock_btn")
                            ) {
                                Text(
                                    text = "Browse Master Stock",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick Action Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VwInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Browse Stock",
                        subtitle = "${uiState.vehicles.size} vehicles",
                        icon = Icons.Filled.DirectionsCar,
                        accent = VwNavy,
                        onClick = onNavigateShowroom,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_browse_stock")
                    )
                    QuickActionTile(
                        title = "Book Test Drive",
                        subtitle = "Schedule a drive",
                        icon = Icons.Filled.Speed,
                        accent = VwDeepBlue,
                        onClick = {
                            onOpenLeadSheet(
                                LeadDraft(
                                    leadType = LeadTypes.TEST_DRIVE,
                                    title = "Book a Test Drive",
                                    subtitle = branch?.displayTitle ?: "Docrat Group VW",
                                    defaultSubject = "Test Drive Booking Request",
                                    defaultDetails = "Preferred model & date: ",
                                    homeDealershipId = branch?.id
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_book_test_drive")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Book Service",
                        subtitle = "Workshop & Parts",
                        icon = Icons.Filled.Build,
                        accent = VwNavy,
                        onClick = onNavigateService,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_book_service")
                    )
                    QuickActionTile(
                        title = "24/7 Roadside",
                        subtitle = "VW Alert Assist",
                        icon = Icons.Filled.Sos,
                        accent = VwSkyAccent,
                        onClick = onNavigateRoadside,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_roadside")
                    )
                }
            }
        }

        // 2b. My Garage & Loyalty Card (Guest vs Member)
        item {
            val profile = customerState.profile
            val primaryCar = customerState.primaryVehicle
            VwOutlinedCard(
                onClick = onOpenProfile,
                cornerRadius = 16.dp,
                backgroundColor = if (customerState.isSignedIn) VwNavy else VwCanvasWhite,
                borderColor = if (customerState.isSignedIn) VwNavy else VwSkyAccent.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_loyalty_garage_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (customerState.isSignedIn) VwSkyAccent else VwSkyLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (customerState.isSignedIn) Icons.Filled.CardGiftcard else Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = if (customerState.isSignedIn) VwCanvasWhite else VwNavy,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (customerState.isSignedIn && profile != null) {
                            Text(
                                text = "${profile.tier.displayName} Member • ${profile.tier.discountPercent}% Discount Tier",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = VwCanvasWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append("${profile.loyaltyPoints} pts • ${customerState.garage.size} saved ${if (customerState.garage.size == 1) "car" else "cars"}")
                                    if (primaryCar != null) {
                                        append(" • ${primaryCar.registrationNumber.ifBlank { primaryCar.displayTitle }}")
                                    }
                                },
                                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                color = VwSkyLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "My Garage & Loyalty Discounts",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = VwNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Sign in with Google or continue as guest. Save your VW & earn service and parts discounts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VwSlateMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (customerState.isSignedIn) VwCanvasWhite else VwNavy
                    )
                }
            }
        }

        // 3. Featured Master Group Stock
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Featured Master Stock",
                    actionText = "View All",
                    onActionClick = onNavigateShowroom
                )
                val featuredVehicles = uiState.vehicles.take(8)
                if (featuredVehicles.isEmpty()) {
                    VwOutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (uiState.isLoading) "Loading live Master Group Stock..." else "No featured vehicles available right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VwSlateMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredVehicles, key = { it.id }) { vehicle ->
                            FeaturedVehicleCard(
                                vehicle = vehicle,
                                branchName = getBranchName(vehicle.homeDealershipId),
                                onClick = { onOpenVehicle(vehicle.id) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Latest Specials
        if (uiState.scopedPromotions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Latest Specials & Events",
                        actionText = "See All",
                        onActionClick = onNavigateSpecials
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.scopedPromotions.take(6), key = { it.id }) { promo ->
                            FeaturedPromoCard(
                                promo = promo,
                                onClick = onNavigateSpecials
                            )
                        }
                    }
                }
            }
        }

        // 5. Active Branch Quick Contact Card
        if (branch != null) {
            item {
                VwOutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "YOUR ACTIVE DEALERSHIP",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = VwSkyAccent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = branch.name.ifBlank { branch.displayTitle },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = VwInk
                                )
                            }
                        }

                        if (branch.physicalAddress.isNotBlank()) {
                            Text(
                                text = branch.physicalAddress,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VwSlateMuted
                            )
                        }

                        if (branch.salesHours.isNotBlank() || branch.serviceHours.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = VwNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    if (branch.salesHours.isNotBlank()) {
                                        Text(
                                            text = "Sales: ${branch.salesHours}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VwInk
                                        )
                                    }
                                    if (branch.serviceHours.isNotBlank()) {
                                        Text(
                                            text = "Service: ${branch.serviceHours}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VwSlateMuted
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (branch.receptionNumber.isNotBlank()) {
                                Button(
                                    onClick = { ExternalIntents.dialPhone(context, branch.receptionNumber) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_call_branch_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call", maxLines = 1)
                                }
                            }
                            if (branch.whatsappNumber.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        ExternalIntents.openWhatsApp(
                                            context,
                                            branch.whatsappNumber,
                                            "Hi ${branch.displayTitle}, I have an enquiry."
                                        )
                                    },
                                    border = BorderStroke(1.dp, VwHairlineBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_whatsapp_branch_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = VwNavy,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp", color = VwNavy, maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    ExternalIntents.openMaps(
                                        context,
                                        branch.latitude,
                                        branch.longitude,
                                        branch.name.ifBlank { branch.displayTitle },
                                        branch.physicalAddress
                                    )
                                },
                                border = BorderStroke(1.dp, VwHairlineBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_directions_branch_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Directions,
                                    contentDescription = null,
                                    tint = VwNavy,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Maps", color = VwNavy, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = VwInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VwSlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeaturedVehicleCard(
    vehicle: Vehicle,
    branchName: String,
    onClick: () -> Unit
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = Modifier.width(268.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .background(VwSurfaceOffWhite)
        ) {
            if (vehicle.primaryImage.isNotBlank()) {
                AsyncImage(
                    model = vehicle.primaryImage,
                    contentDescription = stringResource(R.string.cd_vehicle_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_showroom),
                    contentDescription = stringResource(R.string.cd_vehicle_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (vehicle.category.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VwNavy.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = vehicle.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = VwCanvasWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = vehicle.title.ifBlank { "${vehicle.year} ${vehicle.make} ${vehicle.model}" },
                style = MaterialTheme.typography.titleMedium,
                color = VwInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${vehicle.year} • ${AppConfig.formatMileage(vehicle.mileage)} • ${vehicle.transmission}",
                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                color = VwSlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = vehicle.displayPrice,
                    style = TabularNumTextStyle.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VwNavy
                )
                if (branchName.isNotBlank()) {
                    Text(
                        text = branchName,
                        style = MaterialTheme.typography.labelSmall,
                        color = VwSkyAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedPromoCard(
    promo: Promotion,
    onClick: () -> Unit
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = Modifier.width(268.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .background(VwSkyLight)
        ) {
            if (promo.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = promo.imageUrl,
                    contentDescription = stringResource(R.string.cd_promotion_media),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = VwNavy,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = VwCanvasWhite.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = promo.type.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = VwNavy,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = promo.title,
                style = MaterialTheme.typography.titleMedium,
                color = VwInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (promo.offerPrice.isNotBlank() || promo.monthlyFrom.isNotBlank()) {
                Text(
                    text = listOf(promo.offerPrice, promo.monthlyFrom)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = TabularNumTextStyle.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = VwSkyAccent,
                    maxLines = 1
                )
            } else if (promo.validUntil.isNotBlank()) {
                Text(
                    text = "Valid until ${promo.validUntil}",
                    style = TabularNumTextStyle.copy(fontSize = 12.sp),
                    color = VwSlateMuted
                )
            }
        }
    }
}
