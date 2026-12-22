package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExternalIntents
import com.example.ui.CustomerUiState
import com.example.ui.VwUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.VwOutlinedCard
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwErrorRed
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSurfaceOffWhite

@Composable
fun MoreScreen(
    uiState: VwUiState,
    customerState: CustomerUiState,
    onNavigateProfile: () -> Unit,
    onNavigateRoadside: () -> Unit,
    onNavigateSpotter: () -> Unit,
    onNavigateFinance: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateCareers: () -> Unit,
    onNavigateContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Customer Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = VwInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.groupSettings.groupName,
                style = MaterialTheme.typography.bodySmall,
                color = VwSlateMuted
            )
        }

        // Highlighted 24/7 VW Alert Roadside Banner
        item {
            Surface(
                onClick = onNavigateRoadside,
                shape = RoundedCornerShape(16.dp),
                color = VwNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("more_roadside_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(VwSkyAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sos,
                            contentDescription = null,
                            tint = VwCanvasWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "24/7 VW Alert Roadside",
                            style = MaterialTheme.typography.titleLarge,
                            color = VwCanvasWhite
                        )
                        Text(
                            text = "Toll-Free ${uiState.groupSettings.vwRoadsideTollFree} • Instant Dial",
                            style = TabularNumTextStyle.copy(fontSize = 12.sp),
                            color = VwSkyLight
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = VwCanvasWhite
                    )
                }
            }
        }

        item {
            val profileSubtitle = if (customerState.isSignedIn) {
                val p = customerState.profile
                val tierText = p?.let { "${it.tier.displayName} • ${it.tier.discountPercent}% discount" } ?: "Member signed in"
                val carCount = customerState.garage.size
                "$tierText • $carCount saved ${if (carCount == 1) "car" else "cars"}"
            } else {
                "Sign in to save cars, track plates & earn parts/service discounts"
            }
            MoreMenuItem(
                title = "My Profile & Garage (Loyalty)",
                subtitle = profileSubtitle,
                icon = Icons.Filled.Person,
                onClick = onNavigateProfile,
                testTag = "more_profile_item"
            )
        }

        item {
            MoreMenuItem(
                title = "Spotter Program (Refer & Earn)",
                subtitle = "Refer a buyer to any branch and earn commission",
                icon = Icons.Filled.Campaign,
                onClick = onNavigateSpotter,
                testTag = "more_spotter_item"
            )
        }

        item {
            MoreMenuItem(
                title = "Finance & Balloon Calculator",
                subtitle = "Estimate monthly repayments & apply for pre-approval",
                icon = Icons.Filled.Calculate,
                onClick = onNavigateFinance,
                testTag = "more_finance_item"
            )
        }

        item {
            MoreMenuItem(
                title = "News & Updates",
                subtitle = "${uiState.news.size} dealership stories & VW announcements",
                icon = Icons.Filled.Article,
                onClick = onNavigateNews,
                testTag = "more_news_item"
            )
        }

        item {
            MoreMenuItem(
                title = "Careers",
                subtitle = "${uiState.jobs.size} open roles across the Motor Group",
                icon = Icons.Filled.Work,
                onClick = onNavigateCareers,
                testTag = "more_careers_item"
            )
        }

        item {
            MoreMenuItem(
                title = "Contact, Branches & Legal",
                subtitle = "All dealership hours, maps, FSP & POPIA details",
                icon = Icons.Filled.LocationOn,
                onClick = onNavigateContact,
                testTag = "more_contact_item"
            )
        }

        if (uiState.groupSettings.fspNumber.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = VwSlateMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Authorised Financial Services Provider • FSP ${uiState.groupSettings.fspNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VwSlateMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(VwSkyLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = VwNavy,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = VwInk
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VwSlateMuted
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = VwSlateMuted
            )
        }
    }
}

@Composable
fun RoadsideScreen(
    uiState: VwUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = uiState.groupSettings
    val activeBranch = uiState.selectedBranch

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "24/7 VW Alert Roadside",
            subtitle = "Emergency breakdown & towing assistance",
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
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PhoneInTalk,
                                contentDescription = null,
                                tint = VwSkyAccent,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "National VW Alert 24/7",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VwCanvasWhite
                            )
                        }
                        Text(
                            text = "Immediate roadside emergency dispatch anywhere in South Africa and neighbouring cross-border regions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VwCanvasWhite.copy(alpha = 0.85f)
                        )

                        Button(
                            onClick = { ExternalIntents.dialPhone(context, settings.vwRoadsideTollFree) },
                            colors = ButtonDefaults.buttonColors(containerColor = VwErrorRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("roadside_tollfree_btn")
                        ) {
                            Icon(Icons.Filled.Call, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Call SA Toll-Free: ${settings.vwRoadsideTollFree}",
                                style = TabularNumTextStyle.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        if (settings.vwRoadsideCrossBorder.isNotBlank()) {
                            OutlinedButton(
                                onClick = { ExternalIntents.dialPhone(context, settings.vwRoadsideCrossBorder) },
                                border = BorderStroke(1.dp, VwCanvasWhite.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("roadside_crossborder_btn")
                            ) {
                                Icon(Icons.Filled.Call, null, tint = VwCanvasWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cross-Border: ${settings.vwRoadsideCrossBorder}",
                                    style = TabularNumTextStyle.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = VwCanvasWhite
                                )
                            }
                        }
                    }
                }
            }

            if (activeBranch != null) {
                item {
                    Text(
                        text = "Selected Branch Direct Support",
                        style = MaterialTheme.typography.titleLarge,
                        color = VwInk
                    )
                }
                item {
                    BranchRoadsideCard(
                        branchName = activeBranch.name.ifBlank { activeBranch.displayTitle },
                        address = activeBranch.physicalAddress,
                        roadsideNumber = activeBranch.roadsideAssist,
                        receptionNumber = activeBranch.receptionNumber,
                        whatsappNumber = activeBranch.whatsappNumber,
                        onCallRoadside = { ExternalIntents.dialPhone(context, activeBranch.roadsideAssist) },
                        onCallReception = { ExternalIntents.dialPhone(context, activeBranch.receptionNumber) },
                        onWhatsApp = {
                            ExternalIntents.openWhatsApp(
                                context,
                                activeBranch.whatsappNumber,
                                "Hi ${activeBranch.displayTitle}, I need roadside assistance."
                            )
                        },
                        onMaps = {
                            ExternalIntents.openMaps(
                                context,
                                activeBranch.latitude,
                                activeBranch.longitude,
                                activeBranch.name,
                                activeBranch.physicalAddress
                            )
                        },
                        highlighted = true
                    )
                }
            }

            val otherBranches = uiState.dealerships.filter { it.id != activeBranch?.id }
            if (otherBranches.isNotEmpty()) {
                item {
                    Text(
                        text = "Other Group Branches",
                        style = MaterialTheme.typography.titleLarge,
                        color = VwInk
                    )
                }
                items(otherBranches, key = { it.id }) { branch ->
                    BranchRoadsideCard(
                        branchName = branch.name.ifBlank { branch.displayTitle },
                        address = branch.physicalAddress,
                        roadsideNumber = branch.roadsideAssist,
                        receptionNumber = branch.receptionNumber,
                        whatsappNumber = branch.whatsappNumber,
                        onCallRoadside = { ExternalIntents.dialPhone(context, branch.roadsideAssist) },
                        onCallReception = { ExternalIntents.dialPhone(context, branch.receptionNumber) },
                        onWhatsApp = {
                            ExternalIntents.openWhatsApp(
                                context,
                                branch.whatsappNumber,
                                "Hi ${branch.displayTitle}, I need assistance."
                            )
                        },
                        onMaps = {
                            ExternalIntents.openMaps(
                                context,
                                branch.latitude,
                                branch.longitude,
                                branch.name,
                                branch.physicalAddress
                            )
                        },
                        highlighted = false
                    )
                }
            }
        }
    }
}

@Composable
private fun BranchRoadsideCard(
    branchName: String,
    address: String,
    roadsideNumber: String,
    receptionNumber: String,
    whatsappNumber: String,
    onCallRoadside: () -> Unit,
    onCallReception: () -> Unit,
    onWhatsApp: () -> Unit,
    onMaps: () -> Unit,
    highlighted: Boolean
) {
    VwOutlinedCard(
        cornerRadius = 14.dp,
        borderColor = if (highlighted) VwSkyAccent else VwHairlineBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = branchName,
                style = MaterialTheme.typography.titleLarge,
                color = VwNavy
            )
            if (address.isNotBlank()) {
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodySmall,
                    color = VwSlateMuted
                )
            }
            if (roadsideNumber.isNotBlank()) {
                Button(
                    onClick = onCallRoadside,
                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Sos, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Branch Roadside: $roadsideNumber",
                        style = TabularNumTextStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (receptionNumber.isNotBlank()) {
                    OutlinedButton(
                        onClick = onCallReception,
                        border = BorderStroke(1.dp, VwHairlineBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Call, null, tint = VwNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reception", color = VwNavy, maxLines = 1)
                    }
                }
                if (whatsappNumber.isNotBlank()) {
                    OutlinedButton(
                        onClick = onWhatsApp,
                        border = BorderStroke(1.dp, VwHairlineBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, null, tint = VwNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", color = VwNavy, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onMaps,
                    border = BorderStroke(1.dp, VwHairlineBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Directions, null, tint = VwNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Maps", color = VwNavy, maxLines = 1)
                }
            }
        }
    }
}
