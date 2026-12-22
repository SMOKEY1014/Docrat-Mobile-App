package com.example.ui.screens

import android.content.Context
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.AppConfig
import com.example.data.CustomerAuthHelper
import com.example.data.LoyaltyTier
import com.example.data.SavedVehicle
import com.example.data.SyncStatus
import com.example.ui.CustomerUiState
import com.example.ui.LicenceScanState
import com.example.ui.VwUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GarageVehicleSheet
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
fun ProfileAndGarageScreen(
    uiState: VwUiState,
    customerState: CustomerUiState,
    licenceScanState: LicenceScanState,
    onRefresh: () -> Unit,
    onSaveProfile: (
        fullName: String,
        phone: String,
        recoveryPhone: String,
        preferredBranchId: String,
        marketingOptIn: Boolean,
        popiaAccepted: Boolean
    ) -> Unit,
    onSaveVehicle: (SavedVehicle, onSaved: () -> Unit) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onSetPrimaryVehicle: (String) -> Unit,
    onBookServiceForVehicle: (SavedVehicle) -> Unit,
    onScanLicenceDisc: (Context, Uri) -> Unit,
    onResetScan: () -> Unit,
    onDeleteAllData: (onComplete: () -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authError by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    var showVehicleSheet by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<SavedVehicle?>(null) }
    var vehicleToDelete by remember { mutableStateOf<SavedVehicle?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showPopiaDialog by remember { mutableStateOf(false) }

    if (showPopiaDialog) {
        PopiaPrivacyDialog(onDismiss = { showPopiaDialog = false })
    }

    if (showVehicleSheet) {
        GarageVehicleSheet(
            existingVehicle = editingVehicle,
            scannerEnabled = uiState.groupSettings.licenceScannerEnabled,
            licenceScanState = licenceScanState,
            isSaving = customerState.isBusy,
            onScanLicenceDisc = onScanLicenceDisc,
            onResetScan = onResetScan,
            onSave = { vehicle ->
                onSaveVehicle(vehicle) {
                    showVehicleSheet = false
                    editingVehicle = null
                    onResetScan()
                }
            },
            onDismiss = {
                showVehicleSheet = false
                editingVehicle = null
            }
        )
    }

    vehicleToDelete?.let { car ->
        AlertDialog(
            onDismissRequest = { vehicleToDelete = null },
            containerColor = VwCanvasWhite,
            title = { Text("Remove Vehicle?", color = VwNavy) },
            text = {
                Text(
                    "Remove ${car.displayTitle} (${car.registrationNumber.ifBlank { "no plate" }}) from My Garage?",
                    color = VwInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVehicle(car.id)
                        vehicleToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VwErrorRed)
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { vehicleToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = VwCanvasWhite,
            title = { Text("Delete Saved Profile & Cars?", color = VwErrorRed) },
            text = {
                Text(
                    "In line with POPIA, this removes your saved contact details and all vehicles from My Garage and signs you out. You can still browse the app as a guest.",
                    color = VwInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAllData {
                            CustomerAuthHelper.signOut(credentialManager, scope)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VwErrorRed)
                ) { Text("Delete & Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "My Profile & Garage",
            subtitle = if (customerState.isSignedIn) "Loyalty Member" else "Guest Mode",
            onBack = onBack
        )

        if (!customerState.isSignedIn) {
            GuestProfileContent(
                isSigningIn = isSigningIn,
                authError = authError,
                onSignInClicked = {
                    isSigningIn = true
                    authError = null
                    CustomerAuthHelper.onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = { isSigningIn = false },
                        onAuthCancelled = { isSigningIn = false },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        }
                    )
                },
                onContinueAsGuest = onBack
            )
        } else {
            val profile = customerState.profile
            val memberCode = profile?.memberCode ?: "DG-MEMBER"
            val tier = profile?.tier ?: LoyaltyTier.MEMBER
            val points = profile?.loyaltyPoints ?: 0

            var fullName by remember(profile?.fullName, customerState.displayName) {
                mutableStateOf(profile?.fullName?.ifBlank { customerState.displayName } ?: customerState.displayName)
            }
            var phone by remember(profile?.phone) { mutableStateOf(profile?.phone.orEmpty()) }
            var recoveryPhone by remember(profile?.recoveryPhone) { mutableStateOf(profile?.recoveryPhone.orEmpty()) }
            var preferredBranchId by remember(profile?.preferredBranchId, uiState.selectedBranch) {
                mutableStateOf(
                    profile?.preferredBranchId?.ifBlank { uiState.selectedBranch?.id.orEmpty() }
                        ?: uiState.selectedBranch?.id.orEmpty()
                )
            }
            var marketingOptIn by remember(profile?.marketingOptIn) {
                mutableStateOf(profile?.marketingOptIn ?: false)
            }
            var popiaAccepted by remember(profile?.popiaAccepted) {
                mutableStateOf(profile?.popiaAccepted ?: true)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Member Header Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VwNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(VwSkyAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (customerState.photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = customerState.photoUrl,
                                            contentDescription = "Member avatar",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        val initials = (fullName.ifBlank { customerState.email })
                                            .trim()
                                            .take(2)
                                            .uppercase()
                                            .ifBlank { "VW" }
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = VwCanvasWhite
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fullName.ifBlank { "Docrat Group Member" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = VwCanvasWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = customerState.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VwCanvasWhite.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Member ID: $memberCode",
                                        style = TabularNumTextStyle.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = VwSkyLight
                                    )
                                }
                                IconButton(
                                    onClick = onRefresh,
                                    enabled = !customerState.isBusy
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Refresh profile",
                                        tint = VwCanvasWhite
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VwSkyAccent
                                ) {
                                    Text(
                                        text = "${tier.displayName} • ${tier.discountPercent}% Off",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VwCanvasWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VwCanvasWhite.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (customerState.syncStatus == SyncStatus.SYNCED) {
                                                Icons.Filled.CloudDone
                                            } else {
                                                Icons.Filled.CloudOff
                                            },
                                            contentDescription = null,
                                            tint = VwCanvasWhite,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = customerState.syncStatus.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VwCanvasWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Inline Feedback Banner
                if (!customerState.statusMessage.isNullOrBlank() || !customerState.errorMessage.isNullOrBlank()) {
                    item {
                        val isError = !customerState.errorMessage.isNullOrBlank()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isError) VwErrorLight else VwSuccessLight)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (isError) VwErrorRed else VwSuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = customerState.errorMessage ?: customerState.statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isError) VwErrorRed else VwInk
                            )
                        }
                    }
                }

                // Loyalty & Discounts Card
                item {
                    val nextTier = tier.nextTier()
                    val progress = if (nextTier == null) {
                        1f
                    } else {
                        ((points - tier.minPoints).toFloat() / (nextTier.minPoints - tier.minPoints).coerceAtLeast(1))
                            .coerceIn(0f, 1f)
                    }
                    VwOutlinedCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocalOffer, null, tint = VwSkyAccent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Loyalty Discounts & Rewards",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VwInk
                                )
                            }
                            Text(
                                text = tier.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = VwSlateMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$points pts",
                                    style = TabularNumTextStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                    color = VwNavy
                                )
                                Text(
                                    text = if (nextTier != null) {
                                        "${(nextTier.minPoints - points).coerceAtLeast(0)} pts to ${nextTier.displayName} (${nextTier.discountPercent}% off)"
                                    } else {
                                        "Top tier unlocked"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VwSkyAccent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = VwSkyAccent,
                                trackColor = VwSkyLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatPill("Services", "${profile?.serviceVisits ?: 0}", Modifier.weight(1f))
                                StatPill("Parts Orders", "${profile?.partsPurchases ?: 0}", Modifier.weight(1f))
                                StatPill("Discount", "${tier.discountPercent}%", Modifier.weight(1f))
                            }
                            Text(
                                text = "Show your Member ID ($memberCode) at the service or parts counter so our team can credit verified invoices.",
                                style = MaterialTheme.typography.labelSmall,
                                color = VwSlateMuted
                            )
                        }
                    }
                }

                // My Garage Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "My Garage (${customerState.garage.size})",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VwInk
                            )
                            Text(
                                text = "Save cars, update number plates & book faster",
                                style = MaterialTheme.typography.bodySmall,
                                color = VwSlateMuted
                            )
                        }
                        Button(
                            onClick = {
                                editingVehicle = null
                                onResetScan()
                                showVehicleSheet = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("garage_add_vehicle_btn")
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Car")
                        }
                    }
                }

                if (customerState.garage.isEmpty()) {
                    item {
                        VwOutlinedCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                            EmptyStateView(
                                icon = Icons.Filled.DirectionsCar,
                                title = "No Vehicles Saved Yet",
                                subtitle = "Add your Volkswagen (or any car you service with us) by scanning your licence disc or entering your number plate."
                            )
                        }
                    }
                } else {
                    items(customerState.garage, key = { it.id }) { car ->
                        SavedVehicleCard(
                            vehicle = car,
                            onBookService = { onBookServiceForVehicle(car) },
                            onEdit = {
                                editingVehicle = car
                                onResetScan()
                                showVehicleSheet = true
                            },
                            onDelete = { vehicleToDelete = car },
                            onSetPrimary = { onSetPrimaryVehicle(car.id) }
                        )
                    }
                }

                // Profile & Privacy Preferences Form
                item {
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VwNavy,
                        unfocusedBorderColor = VwHairlineBorder,
                        focusedLabelColor = VwNavy
                    )
                    VwOutlinedCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Profile & Privacy Settings",
                                style = MaterialTheme.typography.titleLarge,
                                color = VwInk
                            )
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
                                label = { Text("Mobile Number") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = recoveryPhone,
                                onValueChange = { recoveryPhone = it },
                                label = { Text("Recovery Contact Number (Optional)") },
                                supportingText = {
                                    Text(
                                        text = "Backup number for account verification if you lose access to your email."
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_recovery_phone_input")
                            )
                            if (uiState.dealerships.isNotEmpty()) {
                                Text(
                                    text = "Preferred Dealership Branch",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VwInk
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.dealerships.take(3).forEach { branch ->
                                        val active = branch.id == preferredBranchId
                                        Surface(
                                            onClick = { preferredBranchId = branch.id },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) VwNavy else VwSurfaceOffWhite,
                                            border = BorderStroke(1.dp, if (active) VwNavy else VwHairlineBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = branch.displayTitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) VwCanvasWhite else VwInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Specials & Event Alerts",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = VwInk
                                    )
                                    Text(
                                        text = "Receive loyalty promos, service reminders & event invites.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VwSlateMuted
                                    )
                                }
                                Switch(
                                    checked = marketingOptIn,
                                    onCheckedChange = { marketingOptIn = it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = VwNavy)
                                )
                            }
                            PopiaConsentRow(
                                checked = popiaAccepted,
                                onCheckedChange = { popiaAccepted = it },
                                onViewPolicy = { showPopiaDialog = true }
                            )
                            Button(
                                onClick = {
                                    onSaveProfile(
                                        fullName,
                                        phone,
                                        recoveryPhone,
                                        preferredBranchId,
                                        marketingOptIn,
                                        popiaAccepted
                                    )
                                },
                                enabled = !customerState.isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_save_btn")
                            ) {
                                Text("Save Profile Preferences")
                            }
                        }
                    }
                }

                // Sign Out & POPIA Delete
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { CustomerAuthHelper.signOut(credentialManager, scope) },
                            border = BorderStroke(1.dp, VwHairlineBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_sign_out_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = VwNavy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign Out (Continue as Guest)", color = VwNavy)
                        }
                        TextButton(
                            onClick = { showDeleteAccountDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete My Saved Profile & Vehicles (POPIA)", color = VwErrorRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestProfileContent(
    isSigningIn: Boolean,
    authError: String?,
    onSignInClicked: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VwNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(VwSkyAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = VwCanvasWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Save Your Cars & Earn Discounts",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VwCanvasWhite
                    )
                    Text(
                        text = "You can always browse as a guest. Sign in with Google to save your vehicles in My Garage, update number plates anytime, pre-fill service bookings, and unlock loyalty discounts on parts and services.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VwCanvasWhite.copy(alpha = 0.88f)
                    )

                    if (!authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VwErrorLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authError,
                                style = MaterialTheme.typography.bodySmall,
                                color = VwErrorRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onSignInClicked,
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VwCanvasWhite,
                            contentColor = VwNavy
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_btn")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = VwNavy,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Signing in…")
                        } else {
                            Text(
                                text = "Sign in with Google",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    TextButton(
                        onClick = onContinueAsGuest,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Continue as Guest", color = VwSkyLight)
                    }
                    Text(
                        text = "Sign in securely with Google — password reset and account recovery are protected by your Google Account. You can also add a backup recovery phone number inside your profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VwCanvasWhite.copy(alpha = 0.78f)
                    )
                }
            }
        }

        item {
            Text(
                text = "Loyalty Discount Tiers",
                style = MaterialTheme.typography.headlineSmall,
                color = VwInk
            )
        }

        items(LoyaltyTier.entries) { tier ->
            VwOutlinedCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tier.displayName} Tier",
                            style = MaterialTheme.typography.titleMedium,
                            color = VwNavy
                        )
                        Text(
                            text = tier.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = VwSlateMuted
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (tier.discountPercent > 0) VwSkyLight else VwSurfaceOffWhite
                    ) {
                        Text(
                            text = if (tier.discountPercent > 0) "${tier.discountPercent}% OFF" else "${tier.minPoints} pts",
                            style = TabularNumTextStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = VwNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedVehicleCard(
    vehicle: SavedVehicle,
    onBookService: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSetPrimary: () -> Unit
) {
    VwOutlinedCard(
        cornerRadius = 14.dp,
        borderColor = if (vehicle.primaryVehicle) VwSkyAccent else VwHairlineBorder,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garage_vehicle_card_${vehicle.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (vehicle.registrationNumber.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VwNavy
                            ) {
                                Text(
                                    text = vehicle.registrationNumber,
                                    style = TabularNumTextStyle.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = VwCanvasWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (vehicle.primaryVehicle) {
                            Surface(shape = RoundedCornerShape(6.dp), color = VwSkyLight) {
                                Text(
                                    text = "PRIMARY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VwNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = vehicle.displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = VwInk
                    )
                    if (vehicle.subtitleLine.isNotBlank()) {
                        Text(
                            text = vehicle.subtitleLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = VwSlateMuted
                        )
                    }
                }
                IconButton(onClick = onSetPrimary) {
                    Icon(
                        imageVector = if (vehicle.primaryVehicle) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = "Set as primary vehicle",
                        tint = if (vehicle.primaryVehicle) VwSkyAccent else VwSlateMuted
                    )
                }
            }

            if (vehicle.vin.isNotBlank() || vehicle.currentMileage > 0 || vehicle.discExpiryDate.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (vehicle.currentMileage > 0) {
                        StatPill("Mileage", AppConfig.formatMileage(vehicle.currentMileage), Modifier.weight(1f))
                    }
                    if (vehicle.discExpiryDate.isNotBlank()) {
                        StatPill("Disc Expiry", vehicle.discExpiryDate, Modifier.weight(1f))
                    }
                }
                if (vehicle.vin.isNotBlank()) {
                    Text(
                        text = "VIN: ${vehicle.vin}",
                        style = TabularNumTextStyle.copy(fontSize = 12.sp),
                        color = VwSlateMuted
                    )
                }
            }

            if (vehicle.plateHistory.isNotEmpty()) {
                Text(
                    text = "Previous plate(s): ${vehicle.plateHistory.joinToString(", ")}",
                    style = TabularNumTextStyle.copy(fontSize = 11.sp),
                    color = VwSlateMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBookService,
                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Build, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Service / Parts", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, VwHairlineBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit vehicle", tint = VwNavy, modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = onDelete,
                    border = BorderStroke(1.dp, VwErrorRed.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete vehicle", tint = VwErrorRed, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VwSurfaceOffWhite)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
            color = VwSlateMuted
        )
        Text(
            text = value,
            style = TabularNumTextStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = VwNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
