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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Dealership
import com.example.data.ExternalIntents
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
fun ContactScreen(
    uiState: VwUiState,
    leadState: LeadSubmissionState,
    onSubmitContactLead: (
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
    val context = LocalContext.current
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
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
            title = "Branches, Contact & Legal",
            subtitle = uiState.groupSettings.groupName,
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
                Text(
                    text = "Dealership Directory",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VwInk
                )
            }

            items(uiState.dealerships, key = { it.id }) { branch ->
                DealershipDirectoryCard(
                    branch = branch,
                    isActive = branch.id == uiState.selectedBranch?.id,
                    onCall = { ExternalIntents.dialPhone(context, branch.receptionNumber) },
                    onWhatsApp = {
                        ExternalIntents.openWhatsApp(
                            context,
                            branch.whatsappNumber,
                            "Hi ${branch.displayTitle}, I have a question."
                        )
                    },
                    onDirections = {
                        ExternalIntents.openMaps(
                            context,
                            branch.latitude,
                            branch.longitude,
                            branch.name,
                            branch.physicalAddress
                        )
                    }
                )
            }

            // Contact Us Form
            item {
                VwOutlinedCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Send Us a Message", style = MaterialTheme.typography.headlineSmall, color = VwNavy)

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
                                    Text("Message Sent", style = MaterialTheme.typography.titleMedium, color = VwSuccessGreen)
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
                                    Text("Send Another Message")
                                }
                            }
                        } else {
                            if (uiState.dealerships.isNotEmpty()) {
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

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone Number *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = subject,
                                onValueChange = { subject = it },
                                label = { Text("Subject *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text("Message *") },
                                minLines = 3,
                                maxLines = 5,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            PopiaConsentRow(
                                checked = popiaAccepted,
                                onCheckedChange = { popiaAccepted = it },
                                onViewPolicy = { showPopia = true }
                            )

                            val err = validationError ?: (leadState as? LeadSubmissionState.Error)?.message
                            if (!err.isNullOrBlank()) {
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
                                    Text(err, style = MaterialTheme.typography.bodySmall, color = VwErrorRed)
                                }
                            }

                            Button(
                                onClick = {
                                    validationError = when {
                                        fullName.trim().length < 2 -> "Enter your full name."
                                        phone.trim().length < 7 -> "Enter a valid phone number."
                                        !email.trim().contains("@") -> "Enter a valid email address."
                                        subject.trim().length < 2 -> "Enter a subject."
                                        branchId.isBlank() -> "Select a branch."
                                        !popiaAccepted -> "Accept the POPIA privacy consent."
                                        else -> null
                                    }
                                    if (validationError == null) {
                                        onSubmitContactLead(fullName, phone, email, subject, message, branchId)
                                    }
                                },
                                enabled = leadState !is LeadSubmissionState.Submitting,
                                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("contact_submit_btn")
                            ) {
                                if (leadState is LeadSubmissionState.Submitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = VwCanvasWhite,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Send Message")
                                }
                            }
                        }
                    }
                }
            }

            // Legal & FSP Card
            item {
                VwOutlinedCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, null, tint = VwNavy, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Regulatory & POPIA Compliance", style = MaterialTheme.typography.titleMedium, color = VwInk)
                        }
                        if (uiState.groupSettings.fspNumber.isNotBlank()) {
                            Text(
                                text = "${uiState.groupSettings.groupName} is an Authorised Financial Services Provider (FSP ${uiState.groupSettings.fspNumber}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = VwSlateMuted
                            )
                        }
                        TextButton(
                            onClick = { showPopia = true },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Read POPIA Privacy Policy", color = VwSkyAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DealershipDirectoryCard(
    branch: Dealership,
    isActive: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onDirections: () -> Unit
) {
    VwOutlinedCard(
        cornerRadius = 14.dp,
        borderColor = if (isActive) VwNavy else VwHairlineBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = branch.name.ifBlank { branch.displayTitle },
                    style = MaterialTheme.typography.titleLarge,
                    color = VwNavy,
                    modifier = Modifier.weight(1f)
                )
                if (isActive) {
                    Surface(shape = RoundedCornerShape(6.dp), color = VwSkyLight) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VwNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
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
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Schedule, null, tint = VwNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        if (branch.salesHours.isNotBlank()) {
                            Text("Sales: ${branch.salesHours}", style = MaterialTheme.typography.bodySmall, color = VwInk)
                        }
                        if (branch.serviceHours.isNotBlank()) {
                            Text("Service: ${branch.serviceHours}", style = MaterialTheme.typography.bodySmall, color = VwSlateMuted)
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
                        onClick = onCall,
                        colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Call, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", maxLines = 1)
                    }
                }
                if (branch.whatsappNumber.isNotBlank()) {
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
                    onClick = onDirections,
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
