package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.LeadTypes
import com.example.data.SavedVehicle
import com.example.ui.CustomerUiState
import com.example.ui.LeadSubmissionState
import com.example.ui.LicenceScanState
import com.example.ui.VwUiState
import com.example.ui.components.PopiaConsentRow
import com.example.ui.components.PopiaPrivacyDialog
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
import java.io.File

private enum class ServiceMode(val label: String, val leadType: String) {
    SERVICE("Book a Service", LeadTypes.SERVICE),
    PARTS("Parts Inquiry", LeadTypes.PARTS)
}

@Composable
fun ServiceScreen(
    uiState: VwUiState,
    customerState: CustomerUiState,
    pendingVehicle: SavedVehicle?,
    onConsumePendingVehicle: () -> Unit,
    onSaveVehicleToGarage: (SavedVehicle) -> Unit,
    licenceScanState: LicenceScanState,
    leadState: LeadSubmissionState,
    onScanLicenceDisc: (Context, Uri) -> Unit,
    onResetScan: () -> Unit,
    onSubmitLead: (
        leadType: String,
        fullName: String,
        phone: String,
        email: String,
        subject: String,
        details: String,
        branchId: String
    ) -> Unit,
    onResetLead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(ServiceMode.SERVICE) }

    var registration by remember { mutableStateOf("") }
    var vin by remember { mutableStateOf("") }
    var engineNumber by remember { mutableStateOf("") }
    var makeModel by remember { mutableStateOf("") }
    var vehicleYear by remember { mutableStateOf("") }
    var colour by remember { mutableStateOf("") }
    var mileageOrPart by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedBranchId by remember(uiState.selectedBranch, uiState.dealerships) {
        mutableStateOf(
            uiState.selectedBranch?.id ?: uiState.dealerships.firstOrNull()?.id.orEmpty()
        )
    }
    var popiaAccepted by remember { mutableStateOf(false) }
    var showPopiaDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var selectedGarageVehicleId by remember { mutableStateOf<String?>(null) }
    var savedScannedToGarage by remember { mutableStateOf(false) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanLicenceDisc(context, uri)
        }
    }

    val launchCameraCapture = {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "licence_disc_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            validationError = "Camera permission is needed to take a photo, or choose a photo from Gallery."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onScanLicenceDisc(context, uri)
        }
    }

    val applyGarageVehicle: (SavedVehicle) -> Unit = { car ->
        selectedGarageVehicleId = car.id
        registration = car.registrationNumber
        vin = car.vin
        engineNumber = car.engineNumber
        makeModel = listOf(car.make, car.model).filter { it.isNotBlank() }.joinToString(" ")
        vehicleYear = if (car.year > 0) car.year.toString() else ""
        colour = car.colour
        if (mode == ServiceMode.SERVICE && car.currentMileage > 0) {
            mileageOrPart = car.currentMileage.toString()
        }
    }

    // Consume pending car selected from Profile & My Garage screen
    LaunchedEffect(pendingVehicle) {
        if (pendingVehicle != null) {
            mode = ServiceMode.SERVICE
            applyGarageVehicle(pendingVehicle)
            onConsumePendingVehicle()
        }
    }

    // Auto-fill contact details from signed-in member profile when blank
    LaunchedEffect(customerState.isSignedIn, customerState.profile, customerState.email, customerState.displayName) {
        if (customerState.isSignedIn) {
            val profile = customerState.profile
            if (fullName.isBlank()) {
                fullName = profile?.fullName?.takeIf { it.isNotBlank() } ?: customerState.displayName
            }
            if (phone.isBlank()) {
                phone = profile?.phone.orEmpty()
            }
            if (email.isBlank()) {
                email = profile?.email?.takeIf { it.isNotBlank() } ?: customerState.email
            }
        }
    }

    // Auto-fill form when AI Licence Disc Scanner returns
    LaunchedEffect(licenceScanState) {
        if (licenceScanState is LicenceScanState.Success) {
            savedScannedToGarage = false
            val d = licenceScanState.result
            if (d.registrationNumber.isNotBlank()) registration = d.registrationNumber
            if (d.vin.isNotBlank()) vin = d.vin
            if (d.engineNumber.isNotBlank()) engineNumber = d.engineNumber
            val combinedModel = listOf(d.make, d.model).filter { it.isNotBlank() }.joinToString(" ")
            if (combinedModel.isNotBlank()) makeModel = combinedModel
            if (d.year.isNotBlank()) vehicleYear = d.year
            if (d.colour.isNotBlank()) colour = d.colour
        }
    }

    if (showPopiaDialog) {
        PopiaPrivacyDialog(onDismiss = { showPopiaDialog = false })
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VwNavy,
        unfocusedBorderColor = VwHairlineBorder,
        focusedLabelColor = VwNavy
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Mode Segmented Toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Service & Parts Centre",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VwInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceMode.entries.forEach { option ->
                        val active = mode == option
                        Surface(
                            onClick = {
                                mode = option
                                onResetLead()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) VwNavy else VwCanvasWhite,
                            border = BorderStroke(1.dp, if (active) VwNavy else VwHairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("service_mode_${option.leadType}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (option == ServiceMode.SERVICE) Icons.Filled.Build else Icons.Filled.Settings,
                                    contentDescription = null,
                                    tint = if (active) VwCanvasWhite else VwNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) VwCanvasWhite else VwInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // AI Licence Disc Scanner Card
        if (uiState.groupSettings.licenceScannerEnabled) {
            item {
                VwOutlinedCard(
                    cornerRadius = 16.dp,
                    backgroundColor = VwCanvasWhite,
                    borderColor = VwSkyAccent.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(VwSkyLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = VwNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Scan Licence Disc",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VwNavy
                                )
                                Text(
                                    text = "Snap or pick your windscreen licence disc to auto-fill VIN, Registration, Make, Model & Year.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VwSlateMuted
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        launchCameraCapture()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                enabled = licenceScanState !is LicenceScanState.Scanning,
                                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scan_disc_camera_btn")
                            ) {
                                Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Camera")
                            }

                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = licenceScanState !is LicenceScanState.Scanning,
                                border = BorderStroke(1.dp, VwNavy),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scan_disc_gallery_btn")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, null, tint = VwNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gallery", color = VwNavy)
                            }
                        }

                        when (licenceScanState) {
                            is LicenceScanState.Scanning -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = VwSkyAccent,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Extracting licence disc details via AI...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VwNavy
                                    )
                                }
                            }
                            is LicenceScanState.Success -> {
                                val r = licenceScanState.result
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (r.isValidLicenceDisc) VwSuccessLight else VwErrorLight)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (r.isValidLicenceDisc) Icons.Filled.CheckCircle else Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = if (r.isValidLicenceDisc) VwSuccessGreen else VwErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (r.isValidLicenceDisc) "Licence Disc Extracted & Auto-Filled" else "Check Image Quality",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (r.isValidLicenceDisc) VwSuccessGreen else VwErrorRed
                                        )
                                    }
                                    if (r.expiryDate.isNotBlank() || r.discNumber.isNotBlank()) {
                                        Text(
                                            text = "Disc: ${r.discNumber.ifBlank { "—" }} • Expiry: ${r.expiryDate.ifBlank { "—" }}",
                                            style = TabularNumTextStyle.copy(fontSize = 12.sp),
                                            color = VwInk
                                        )
                                    }
                                    if (r.confidenceNote.isNotBlank()) {
                                        Text(
                                            text = r.confidenceNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VwSlateMuted
                                        )
                                    }
                                    if (customerState.isSignedIn && r.isValidLicenceDisc) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedButton(
                                            onClick = {
                                                val vehicle = SavedVehicle(
                                                    make = r.make,
                                                    model = r.model,
                                                    year = r.year.filter { it.isDigit() }.take(4).toIntOrNull() ?: 0,
                                                    colour = r.colour,
                                                    registrationNumber = r.registrationNumber.trim().uppercase(),
                                                    vin = r.vin.trim().uppercase(),
                                                    engineNumber = r.engineNumber.trim().uppercase(),
                                                    discNumber = r.discNumber.trim(),
                                                    discExpiryDate = r.expiryDate.trim(),
                                                    primaryVehicle = customerState.garage.isEmpty()
                                                )
                                                onSaveVehicleToGarage(vehicle)
                                                savedScannedToGarage = true
                                            },
                                            enabled = !savedScannedToGarage,
                                            border = BorderStroke(1.dp, if (savedScannedToGarage) VwSuccessGreen else VwNavy),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("save_scanned_to_garage_btn")
                                        ) {
                                            Icon(
                                                imageVector = if (savedScannedToGarage) Icons.Filled.CheckCircle else Icons.Filled.BookmarkAdd,
                                                contentDescription = null,
                                                tint = if (savedScannedToGarage) VwSuccessGreen else VwNavy,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (savedScannedToGarage) "Saved to My Garage" else "Save scanned car to My Garage",
                                                color = if (savedScannedToGarage) VwSuccessGreen else VwNavy
                                            )
                                        }
                                    }
                                }
                            }
                            is LicenceScanState.Error -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VwErrorLight)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Info, null, tint = VwErrorRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(licenceScanState.message, style = MaterialTheme.typography.bodySmall, color = VwErrorRed)
                                }
                            }
                            LicenceScanState.Idle -> Unit
                        }
                    }
                }
            }
        }

        // Service / Parts Form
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
                                    text = "${mode.label} Received",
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
                                onClick = {
                                    onResetLead()
                                    onResetScan()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VwNavy)
                            ) {
                                Text("Submit Another Request")
                            }
                        }
                    } else {
                        Text(
                            text = "Vehicle Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = VwInk
                        )

                        if (customerState.isSignedIn && customerState.garage.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Choose from My Garage",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = VwNavy
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(customerState.garage, key = { it.id }) { car ->
                                        val isSelected = selectedGarageVehicleId == car.id
                                        Surface(
                                            onClick = { applyGarageVehicle(car) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) VwNavy else VwSkyLight,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) VwNavy else VwSkyAccent.copy(alpha = 0.4f)
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("garage_chip_${car.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DirectionsCar,
                                                    contentDescription = null,
                                                    tint = if (isSelected) VwCanvasWhite else VwNavy,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = car.registrationNumber.ifBlank { car.displayTitle },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = if (isSelected) VwCanvasWhite else VwNavy,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = registration,
                                onValueChange = { registration = it },
                                label = { Text("Registration *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = vehicleYear,
                                onValueChange = { vehicleYear = it },
                                label = { Text("Year") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                modifier = Modifier.weight(0.65f)
                            )
                        }

                        OutlinedTextField(
                            value = vin,
                            onValueChange = { vin = it },
                            label = { Text("VIN / Chassis Number") },
                            singleLine = true,
                            textStyle = TabularNumTextStyle.copy(fontSize = 14.sp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = makeModel,
                                onValueChange = { makeModel = it },
                                label = { Text("Make & Model *") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = colour,
                                onValueChange = { colour = it },
                                label = { Text("Colour") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        if (engineNumber.isNotBlank()) {
                            OutlinedTextField(
                                value = engineNumber,
                                onValueChange = { engineNumber = it },
                                label = { Text("Engine Number") },
                                singleLine = true,
                                textStyle = TabularNumTextStyle.copy(fontSize = 14.sp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = mileageOrPart,
                            onValueChange = { mileageOrPart = it },
                            label = {
                                Text(
                                    if (mode == ServiceMode.SERVICE) "Current Mileage (km)"
                                    else "Part Name / Part Number *"
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (mode == ServiceMode.SERVICE) KeyboardType.Number else KeyboardType.Text
                            ),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (mode == ServiceMode.SERVICE) {
                            OutlinedTextField(
                                value = preferredDate,
                                onValueChange = { preferredDate = it },
                                label = { Text("Preferred Service Date (e.g. 2026-12-20)") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = {
                                Text(
                                    if (mode == ServiceMode.SERVICE) "Service Type / Concerns"
                                    else "Additional Part Details"
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (uiState.dealerships.isNotEmpty()) {
                            Text(
                                text = "Select Dealership Workshop",
                                style = MaterialTheme.typography.labelLarge,
                                color = VwInk
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.dealerships.take(3).forEach { branch ->
                                    val active = branch.id == selectedBranchId
                                    Surface(
                                        onClick = { selectedBranchId = branch.id },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) VwNavy else VwSurfaceOffWhite,
                                        border = BorderStroke(1.dp, if (active) VwNavy else VwHairlineBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = branch.displayTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) VwCanvasWhite else VwInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Your Contact Information",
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
                                Icon(Icons.Outlined.Info, null, tint = VwErrorRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(displayError, style = MaterialTheme.typography.bodySmall, color = VwErrorRed)
                            }
                        }

                        Button(
                            onClick = {
                                validationError = when {
                                    makeModel.trim().isEmpty() && registration.trim().isEmpty() ->
                                        "Please enter your vehicle make/model or scan your licence disc."
                                    mode == ServiceMode.PARTS && mileageOrPart.trim().isEmpty() ->
                                        "Please specify the part name or part number."
                                    fullName.trim().length < 2 -> "Please enter your full name."
                                    phone.trim().length < 7 -> "Please enter a valid phone number."
                                    !email.trim().contains("@") -> "Please enter a valid email address."
                                    selectedBranchId.isBlank() -> "Please select a dealership branch."
                                    !popiaAccepted -> "Please accept the POPIA privacy consent."
                                    else -> null
                                }
                                if (validationError == null) {
                                    val subj = if (mode == ServiceMode.SERVICE) {
                                        "Service Booking: ${makeModel.ifBlank { registration }} (${registration.ifBlank { "No Reg" }})"
                                    } else {
                                        "Parts Inquiry: ${mileageOrPart.trim()} (${makeModel.ifBlank { registration }})"
                                    }
                                    val compiledDetails = buildString {
                                        appendLine("Request Type: ${mode.label}")
                                        if (registration.isNotBlank()) appendLine("Registration: $registration")
                                        if (vin.isNotBlank()) appendLine("VIN: $vin")
                                        if (engineNumber.isNotBlank()) appendLine("Engine No: $engineNumber")
                                        if (makeModel.isNotBlank()) appendLine("Vehicle: $makeModel")
                                        if (vehicleYear.isNotBlank()) appendLine("Year: $vehicleYear")
                                        if (colour.isNotBlank()) appendLine("Colour: $colour")
                                        if (mileageOrPart.isNotBlank()) {
                                            appendLine(
                                                if (mode == ServiceMode.SERVICE) "Mileage: $mileageOrPart km"
                                                else "Part Requested: $mileageOrPart"
                                            )
                                        }
                                        if (preferredDate.isNotBlank()) appendLine("Preferred Date: $preferredDate")
                                        if (notes.isNotBlank()) appendLine("Notes: $notes")
                                    }
                                    onSubmitLead(
                                        mode.leadType,
                                        fullName,
                                        phone,
                                        email,
                                        subj,
                                        compiledDetails,
                                        selectedBranchId
                                    )
                                }
                            },
                            enabled = leadState !is LeadSubmissionState.Submitting,
                            colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("service_submit_btn")
                        ) {
                            if (leadState is LeadSubmissionState.Submitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = VwCanvasWhite,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sending...")
                            } else {
                                Text("Submit ${mode.label}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
