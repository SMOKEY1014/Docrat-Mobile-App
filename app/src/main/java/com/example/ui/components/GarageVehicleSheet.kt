package com.example.ui.components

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.SavedVehicle
import com.example.ui.LicenceScanState
import com.example.ui.theme.TabularNumTextStyle
import com.example.ui.theme.VwCanvasWhite
import com.example.ui.theme.VwErrorLight
import com.example.ui.theme.VwErrorRed
import com.example.ui.theme.VwHairlineBorder
import com.example.ui.theme.VwInk
import com.example.ui.theme.VwNavy
import com.example.ui.theme.VwSkyAccent
import com.example.ui.theme.VwSlateMuted
import com.example.ui.theme.VwSuccessGreen
import com.example.ui.theme.VwSuccessLight
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageVehicleSheet(
    existingVehicle: SavedVehicle?,
    scannerEnabled: Boolean,
    licenceScanState: LicenceScanState,
    isSaving: Boolean,
    onScanLicenceDisc: (Context, Uri) -> Unit,
    onResetScan: () -> Unit,
    onSave: (SavedVehicle) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = existingVehicle != null

    var nickname by remember(existingVehicle) { mutableStateOf(existingVehicle?.nickname.orEmpty()) }
    var registration by remember(existingVehicle) { mutableStateOf(existingVehicle?.registrationNumber.orEmpty()) }
    var vin by remember(existingVehicle) { mutableStateOf(existingVehicle?.vin.orEmpty()) }
    var engineNumber by remember(existingVehicle) { mutableStateOf(existingVehicle?.engineNumber.orEmpty()) }
    var make by remember(existingVehicle) { mutableStateOf(existingVehicle?.make?.ifBlank { "Volkswagen" } ?: "Volkswagen") }
    var model by remember(existingVehicle) { mutableStateOf(existingVehicle?.model.orEmpty()) }
    var yearText by remember(existingVehicle) {
        mutableStateOf(existingVehicle?.year?.takeIf { it > 1900 }?.toString().orEmpty())
    }
    var colour by remember(existingVehicle) { mutableStateOf(existingVehicle?.colour.orEmpty()) }
    var mileageText by remember(existingVehicle) {
        mutableStateOf(existingVehicle?.currentMileage?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var discExpiry by remember(existingVehicle) { mutableStateOf(existingVehicle?.discExpiryDate.orEmpty()) }
    var discNumber by remember(existingVehicle) { mutableStateOf(existingVehicle?.discNumber.orEmpty()) }
    var notes by remember(existingVehicle) { mutableStateOf(existingVehicle?.notes.orEmpty()) }
    var isPrimary by remember(existingVehicle) { mutableStateOf(existingVehicle?.primaryVehicle ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanLicenceDisc(context, uri)
        }
    }

    val launchCamera = {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "garage_disc_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else validationError = "Camera permission is required to scan, or pick a photo from Gallery."
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onScanLicenceDisc(context, uri)
    }

    LaunchedEffect(licenceScanState) {
        if (licenceScanState is LicenceScanState.Success) {
            val d = licenceScanState.result
            if (d.registrationNumber.isNotBlank()) registration = d.registrationNumber
            if (d.vin.isNotBlank()) vin = d.vin
            if (d.engineNumber.isNotBlank()) engineNumber = d.engineNumber
            if (d.make.isNotBlank()) make = d.make
            if (d.model.isNotBlank()) model = d.model
            if (d.year.isNotBlank()) yearText = d.year.filter { it.isDigit() }.take(4)
            if (d.colour.isNotBlank()) colour = d.colour
            if (d.expiryDate.isNotBlank()) discExpiry = d.expiryDate
            if (d.discNumber.isNotBlank()) discNumber = d.discNumber
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VwNavy,
        unfocusedBorderColor = VwHairlineBorder,
        focusedLabelColor = VwNavy
    )

    ModalBottomSheet(
        onDismissRequest = {
            onResetScan()
            onDismiss()
        },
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
                        text = if (isEditing) "Update Saved Vehicle" else "Add Vehicle to My Garage",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VwNavy
                    )
                    Text(
                        text = if (isEditing) {
                            "Changed number plate or mileage? Old plates are saved in history."
                        } else {
                            "Scan your licence disc or enter your car details below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = VwSlateMuted
                    )
                }
                IconButton(onClick = {
                    onResetScan()
                    onDismiss()
                }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = VwSlateMuted)
                }
            }

            if (scannerEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) launchCamera()
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        enabled = licenceScanState !is LicenceScanState.Scanning,
                        border = BorderStroke(1.dp, VwNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("garage_scan_camera_btn")
                    ) {
                        Icon(Icons.Filled.CameraAlt, null, tint = VwNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan Disc", color = VwNavy)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = licenceScanState !is LicenceScanState.Scanning,
                        border = BorderStroke(1.dp, VwHairlineBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("garage_scan_gallery_btn")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, null, tint = VwNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery", color = VwNavy)
                    }
                }

                when (licenceScanState) {
                    is LicenceScanState.Scanning -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = VwSkyAccent,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reading licence disc details…",
                                style = MaterialTheme.typography.bodySmall,
                                color = VwNavy
                            )
                        }
                    }
                    is LicenceScanState.Success -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(VwSuccessLight)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, tint = VwSuccessGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Licence disc details filled automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VwSuccessGreen
                            )
                        }
                    }
                    is LicenceScanState.Error -> {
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
                            Text(licenceScanState.message, style = MaterialTheme.typography.bodySmall, color = VwErrorRed)
                        }
                    }
                    LicenceScanState.Idle -> Unit
                }
            }

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname (Optional, e.g. My Daily Polo)") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = registration,
                    onValueChange = { registration = it.uppercase() },
                    label = { Text("Number Plate / Reg *") },
                    singleLine = true,
                    textStyle = TabularNumTextStyle.copy(fontSize = 14.sp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("garage_reg_input")
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Year") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.6f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = make,
                    onValueChange = { make = it },
                    label = { Text("Make") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("garage_model_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = colour,
                    onValueChange = { colour = it },
                    label = { Text("Colour") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = mileageText,
                    onValueChange = { mileageText = it.filter(Char::isDigit).take(7) },
                    label = { Text("Mileage (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = vin,
                onValueChange = { vin = it.uppercase() },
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
                    value = discExpiry,
                    onValueChange = { discExpiry = it },
                    label = { Text("Disc Expiry (YYYY-MM-DD)") },
                    singleLine = true,
                    textStyle = TabularNumTextStyle.copy(fontSize = 13.sp),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = engineNumber,
                    onValueChange = { engineNumber = it.uppercase() },
                    label = { Text("Engine No.") },
                    singleLine = true,
                    textStyle = TabularNumTextStyle.copy(fontSize = 13.sp),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.9f)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (e.g. Service plan, towbar, rim size)") },
                minLines = 2,
                maxLines = 3,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isPrimary,
                    onCheckedChange = { isPrimary = it },
                    colors = CheckboxDefaults.colors(checkedColor = VwNavy)
                )
                Text(
                    text = "Set as my primary vehicle",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VwInk
                )
            }

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = VwErrorRed
                )
            }

            Button(
                onClick = {
                    if (registration.trim().isEmpty() && model.trim().isEmpty() && nickname.trim().isEmpty()) {
                        validationError = "Please enter at least a number plate or vehicle model."
                        return@Button
                    }
                    validationError = null
                    onSave(
                        SavedVehicle(
                            id = existingVehicle?.id.orEmpty(),
                            userId = existingVehicle?.userId.orEmpty(),
                            nickname = nickname,
                            registrationNumber = registration,
                            vin = vin,
                            engineNumber = engineNumber,
                            make = make,
                            model = model,
                            year = yearText.toIntOrNull() ?: 0,
                            colour = colour,
                            currentMileage = mileageText.toIntOrNull() ?: 0,
                            discExpiryDate = discExpiry,
                            discNumber = discNumber,
                            primaryVehicle = isPrimary,
                            plateHistory = existingVehicle?.plateHistory.orEmpty(),
                            notes = notes
                        )
                    )
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("garage_save_btn")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = VwCanvasWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditing) "Save Changes" else "Save to My Garage")
                }
            }
        }
    }
}
