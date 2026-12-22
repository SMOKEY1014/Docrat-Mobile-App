package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Dealership
import com.example.data.GroupSettings
import com.example.ui.LeadDraft
import com.example.ui.LeadSubmissionState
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
fun VwTopBar(
    groupSettings: GroupSettings,
    selectedBranch: Dealership?,
    onOpenBranchSelector: () -> Unit,
    isSignedIn: Boolean = false,
    memberInitials: String? = null,
    onOpenProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        color = VwCanvasWhite,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(VwCanvasWhite)
                            .border(1.dp, VwHairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.docrat_group_logo),
                            contentDescription = stringResource(R.string.cd_group_emblem),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "DOCRAT GROUP VW",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = VwNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Motor Group",
                            style = MaterialTheme.typography.labelSmall,
                            color = VwSlateMuted,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    onClick = onOpenBranchSelector,
                    shape = RoundedCornerShape(999.dp),
                    color = VwSurfaceOffWhite,
                    border = BorderStroke(1.dp, VwHairlineBorder),
                    modifier = Modifier
                        .testTag("branch_selector_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = VwSkyAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedBranch?.displayTitle ?: "Branch",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = VwInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = stringResource(R.string.cd_branch_selector),
                            tint = VwSlateMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("topbar_profile_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSignedIn) VwNavy else VwSurfaceOffWhite)
                                .border(
                                    width = 1.dp,
                                    color = if (isSignedIn) VwNavy else VwHairlineBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSignedIn && !memberInitials.isNullOrBlank()) {
                                Text(
                                    text = memberInitials,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VwCanvasWhite,
                                    maxLines = 1
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "My Profile and Garage",
                                    tint = if (isSignedIn) VwCanvasWhite else VwNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (isSignedIn) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(VwSkyAccent)
                                    .border(1.5.dp, VwCanvasWhite, CircleShape)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = VwHairlineBorder)
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VwCanvasWhite,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("subscreen_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = VwInk
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = VwInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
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
            HorizontalDivider(thickness = 1.dp, color = VwHairlineBorder)
        }
    }
}

@Composable
fun VwOutlinedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    backgroundColor: Color = VwCanvasWhite,
    borderColor: Color = VwHairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 0.dp,
            modifier = modifier
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = backgroundColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 0.dp,
            modifier = modifier
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = VwInk
        )
        if (!actionText.isNullOrBlank() && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = VwSkyAccent
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(VwSkyLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VwNavy,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = VwInk
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = VwSlateMuted
        )
    }
}

@Composable
fun PopiaConsentRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onViewPolicy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(VwSurfaceOffWhite)
            .border(1.dp, VwHairlineBorder, RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = VwNavy,
                checkmarkColor = VwCanvasWhite
            ),
            modifier = Modifier.testTag("popia_consent_checkbox")
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.popia_consent_label),
                style = MaterialTheme.typography.bodySmall,
                color = VwInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Read POPIA Privacy Notice",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = VwSkyAccent,
                modifier = Modifier.clickable { onViewPolicy() }
            )
        }
    }
}

@Composable
fun PopiaPrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VwCanvasWhite,
        title = {
            Text(
                text = "POPIA Privacy Notice",
                style = MaterialTheme.typography.headlineSmall,
                color = VwNavy
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "In accordance with the Protection of Personal Information Act (POPIA), Newcastle Volkswagen Motor Group collects your contact and enquiry details solely to respond to your vehicle, service, parts, finance, spotter, or career request.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VwInk
                )
                Text(
                    text = "Your submission is routed securely to the selected dealership branch (Newcastle VW, Ermelo VW, Vryheid VW, or active group branches) and will not be sold to third parties.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VwSlateMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = VwNavy)
            ) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BranchSelectorSheet(
    dealerships: List<Dealership>,
    selectedBranchId: String?,
    onSelectBranch: (Dealership) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VwCanvasWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Choose Dealership Branch",
                style = MaterialTheme.typography.headlineSmall,
                color = VwInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Specials, roadside contacts, and enquiries will route to your chosen branch.",
                style = MaterialTheme.typography.bodySmall,
                color = VwSlateMuted
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (dealerships.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.Storefront,
                    title = "Loading Dealerships",
                    subtitle = "Fetching active Volkswagen Motor Group branches..."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(dealerships, key = { it.id }) { branch ->
                        val isSelected = branch.id == selectedBranchId
                        VwOutlinedCard(
                            onClick = {
                                onSelectBranch(branch)
                                onDismiss()
                            },
                            backgroundColor = if (isSelected) VwSkyLight else VwCanvasWhite,
                            borderColor = if (isSelected) VwNavy else VwHairlineBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("branch_option_${branch.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) VwNavy else VwSurfaceOffWhite),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Storefront,
                                        contentDescription = null,
                                        tint = if (isSelected) VwCanvasWhite else VwNavy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = branch.name.ifBlank { branch.displayTitle },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = VwInk
                                    )
                                    Text(
                                        text = listOf(branch.city, branch.province)
                                            .filter { it.isNotBlank() }
                                            .joinToString(", "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VwSlateMuted
                                    )
                                    if (branch.physicalAddress.isNotBlank()) {
                                        Text(
                                            text = branch.physicalAddress,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VwSlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected branch",
                                        tint = VwNavy
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeadInquirySheet(
    draft: LeadDraft,
    dealerships: List<Dealership>,
    selectedBranch: Dealership?,
    leadState: LeadSubmissionState,
    onSubmit: (
        fullName: String,
        phone: String,
        email: String,
        subject: String,
        details: String,
        submittedBranchId: String
    ) -> Unit,
    onDismiss: () -> Unit,
    prefillName: String = "",
    prefillPhone: String = "",
    prefillEmail: String = ""
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember(draft, prefillName) { mutableStateOf(prefillName) }
    var phone by remember(draft, prefillPhone) { mutableStateOf(prefillPhone) }
    var email by remember(draft, prefillEmail) { mutableStateOf(prefillEmail) }
    var subject by remember(draft) { mutableStateOf(draft.defaultSubject) }
    var details by remember(draft) { mutableStateOf(draft.defaultDetails) }
    var branchId by remember(draft, selectedBranch) {
        mutableStateOf(
            draft.homeDealershipId?.takeIf { id -> dealerships.any { it.id == id } }
                ?: selectedBranch?.id
                ?: dealerships.firstOrNull()?.id.orEmpty()
        )
    }
    var popiaAccepted by remember(draft) { mutableStateOf(false) }
    var showPopiaDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    if (showPopiaDialog) {
        PopiaPrivacyDialog(onDismiss = { showPopiaDialog = false })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VwCanvasWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = draft.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = VwNavy
                    )
                    if (draft.subtitle.isNotBlank()) {
                        Text(
                            text = draft.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = VwSlateMuted
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close form", tint = VwSlateMuted)
                }
            }

            if (leadState is LeadSubmissionState.Success) {
                VwOutlinedCard(
                    backgroundColor = VwSuccessLight,
                    borderColor = VwSuccessGreen.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = VwSuccessGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enquiry Submitted",
                                style = MaterialTheme.typography.titleMedium,
                                color = VwSuccessGreen
                            )
                        }
                        Text(
                            text = leadState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VwInk
                        )
                        Text(
                            text = "Reference: ${leadState.leadId}",
                            style = TabularNumTextStyle.copy(fontSize = 12.sp),
                            color = VwSlateMuted
                        )
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Done")
                        }
                    }
                }
            } else {
                if (dealerships.isNotEmpty()) {
                    Text(
                        text = "Submit To Dealership Branch",
                        style = MaterialTheme.typography.labelLarge,
                        color = VwInk
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dealerships.take(3).forEach { branch ->
                            val selected = branch.id == branchId
                            Surface(
                                onClick = { branchId = branch.id },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) VwNavy else VwSurfaceOffWhite,
                                border = BorderStroke(1.dp, if (selected) VwNavy else VwHairlineBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = branch.displayTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) VwCanvasWhite else VwInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VwNavy,
                    unfocusedBorderColor = VwHairlineBorder,
                    focusedLabelColor = VwNavy
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_full_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile / Phone Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_phone_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_email_input")
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_subject_input")
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Additional Notes / Preferred Dates") },
                    minLines = 3,
                    maxLines = 5,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lead_details_input")
                )

                PopiaConsentRow(
                    checked = popiaAccepted,
                    onCheckedChange = { popiaAccepted = it },
                    onViewPolicy = { showPopiaDialog = true }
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
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = VwErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = displayError,
                            style = MaterialTheme.typography.bodySmall,
                            color = VwErrorRed
                        )
                    }
                }

                Button(
                    onClick = {
                        validationError = when {
                            fullName.trim().length < 2 -> "Please enter your full name (min 2 characters)."
                            phone.trim().length < 7 -> "Please enter a valid phone number (min 7 digits)."
                            !email.trim().contains("@") || email.trim().length < 5 -> "Please enter a valid email address."
                            subject.trim().length < 2 -> "Please enter an enquiry subject."
                            branchId.isBlank() -> "Please select a dealership branch."
                            !popiaAccepted -> "Please accept the POPIA privacy consent to continue."
                            else -> null
                        }
                        if (validationError == null) {
                            onSubmit(fullName, phone, email, subject, details, branchId)
                        }
                    },
                    enabled = leadState !is LeadSubmissionState.Submitting,
                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("lead_submit_button")
                ) {
                    if (leadState is LeadSubmissionState.Submitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = VwCanvasWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Submitting...")
                    } else {
                        Text("Submit Enquiry", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun SpecBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VwSurfaceOffWhite)
            .border(1.dp, VwHairlineBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
            color = VwSlateMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value.ifBlank { "—" },
            style = TabularNumTextStyle.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = VwInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
