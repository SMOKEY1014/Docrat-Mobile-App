package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LeadTypes
import com.example.data.Promotion
import com.example.ui.LeadDraft
import com.example.ui.VwUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.VwOutlinedCard
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSkyLight
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSurfaceOffWhite

@Composable
fun SpecialsScreen(
    uiState: VwUiState,
    getBranchName: (String) -> String,
    onOpenLeadSheet: (LeadDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("All", "Specials", "Events", "Competitions")
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredPromos = remember(uiState.scopedPromotions, selectedFilter) {
        when (selectedFilter) {
            "Specials" -> uiState.scopedPromotions.filter { it.type.equals("special", ignoreCase = true) }
            "Events" -> uiState.scopedPromotions.filter { it.type.equals("event", ignoreCase = true) }
            "Competitions" -> uiState.scopedPromotions.filter { it.type.equals("competition", ignoreCase = true) }
            else -> uiState.scopedPromotions
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        Surface(color = VwCanvasWhite) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Specials, Events & Competitions",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VwInk
                )
                Text(
                    text = "Showing Master Group offers & ${uiState.selectedBranch?.displayTitle ?: "active branch"} promotions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VwSlateMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { label ->
                        FilterChip(
                            selected = selectedFilter == label,
                            onClick = { selectedFilter = label },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VwNavy,
                                selectedLabelColor = VwCanvasWhite
                            )
                        )
                    }
                }
            }
        }

        if (filteredPromos.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.LocalOffer,
                title = if (uiState.isLoading) "Loading Promotions" else "No Active Promotions",
                subtitle = if (uiState.isLoading) {
                    "Fetching current specials and dealership events..."
                } else {
                    "Check back soon or switch branches to view other regional promotions."
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredPromos, key = { it.id }) { promo ->
                    PromotionDetailCard(
                        promo = promo,
                        branchName = if (promo.scope.equals("MASTER", ignoreCase = true)) {
                            "All Group Branches"
                        } else {
                            getBranchName(promo.dealershipId)
                        },
                        onActionClick = {
                            val (leadType, ctaTitle, subjectPrefix) = when (promo.type.lowercase()) {
                                "event" -> Triple(LeadTypes.EVENT_RSVP, "RSVP for Event", "Event RSVP")
                                "competition" -> Triple(LeadTypes.COMPETITION_ENTRY, "Enter Competition", "Competition Entry")
                                else -> Triple(LeadTypes.VEHICLE_INQUIRY, "Enquire About Special", "Special Offer Enquiry")
                            }
                            onOpenLeadSheet(
                                LeadDraft(
                                    leadType = leadType,
                                    title = ctaTitle,
                                    subtitle = promo.title,
                                    defaultSubject = "$subjectPrefix: ${promo.title}",
                                    defaultDetails = buildString {
                                        appendLine("Promotion: ${promo.title}")
                                        if (promo.offerPrice.isNotBlank()) appendLine("Offer Price: ${promo.offerPrice}")
                                        if (promo.monthlyFrom.isNotBlank()) appendLine("Monthly From: ${promo.monthlyFrom}")
                                        if (promo.validUntil.isNotBlank()) appendLine("Valid Until: ${promo.validUntil}")
                                    },
                                    homeDealershipId = promo.dealershipId.takeIf {
                                        !promo.scope.equals("MASTER", ignoreCase = true) && it.isNotBlank()
                                    }
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PromotionDetailCard(
    promo: Promotion,
    branchName: String,
    onActionClick: () -> Unit
) {
    VwOutlinedCard(
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("promo_card_${promo.id}")
    ) {
        if (promo.imageUrl.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(VwSkyLight)
            ) {
                AsyncImage(
                    model = promo.imageUrl,
                    contentDescription = stringResource(R.string.cd_promotion_media),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VwNavy
                ) {
                    Text(
                        text = promo.type.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VwCanvasWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VwSkyLight
                ) {
                    Text(
                        text = branchName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = VwNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = promo.title,
                style = MaterialTheme.typography.headlineSmall,
                color = VwInk
            )

            if (promo.offerPrice.isNotBlank() || promo.monthlyFrom.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (promo.offerPrice.isNotBlank()) {
                        Text(
                            text = promo.offerPrice,
                            style = TabularNumTextStyle.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = VwNavy
                        )
                    }
                    if (promo.monthlyFrom.isNotBlank()) {
                        Text(
                            text = "From ${promo.monthlyFrom}",
                            style = TabularNumTextStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = VwSkyAccent
                        )
                    }
                }
            }

            if (promo.eventTime.isNotBlank() || promo.location.isNotBlank() || promo.validUntil.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (promo.eventTime.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Event, null, tint = VwSlateMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(promo.eventTime, style = MaterialTheme.typography.bodySmall, color = VwInk)
                        }
                    }
                    if (promo.location.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, null, tint = VwSlateMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(promo.location, style = MaterialTheme.typography.bodySmall, color = VwInk)
                        }
                    }
                    if (promo.validUntil.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarToday, null, tint = VwSlateMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Valid until ${promo.validUntil}",
                                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                color = VwSlateMuted
                            )
                        }
                    }
                }
            }

            if (promo.description.isNotBlank()) {
                Text(
                    text = promo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VwSlateMuted
                )
            }

            val buttonText = when (promo.type.lowercase()) {
                "event" -> "RSVP for Event"
                "competition" -> "Enter Competition"
                else -> "Enquire About This Offer"
            }

            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
