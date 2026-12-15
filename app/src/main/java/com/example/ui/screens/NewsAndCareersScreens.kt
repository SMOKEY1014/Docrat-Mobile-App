package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CareerJob
import com.example.data.ExternalIntents
import com.example.data.NewsArticle
import com.example.ui.JobApplicationState
import com.example.ui.VwUiState
import com.example.ui.components.EmptyStateView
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
fun NewsListScreen(
    uiState: VwUiState,
    onOpenArticle: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember(uiState.news) {
        listOf("All") + uiState.news.mapNotNull { it.category.takeIf(String::isNotBlank) }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(uiState.news, selectedCategory) {
        if (selectedCategory == "All") uiState.news
        else uiState.news.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "News & Updates",
            subtitle = "Docrat Group VW",
            onBack = onBack
        )

        if (categories.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VwCanvasWhite)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VwNavy,
                            selectedLabelColor = VwCanvasWhite
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Article,
                title = "No News Articles",
                subtitle = "No articles are currently published in this category."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { article ->
                    NewsArticleCard(
                        article = article,
                        onClick = { onOpenArticle(article.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit
) {
    VwOutlinedCard(
        onClick = onClick,
        cornerRadius = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (article.imageSrc.isNotBlank()) {
            AsyncImage(
                model = article.imageSrc,
                contentDescription = stringResource(R.string.cd_news_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (article.category.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = VwSkyLight) {
                        Text(
                            text = article.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VwNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = listOf(article.publishedDate, article.readTime)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = TabularNumTextStyle.copy(fontSize = 12.sp),
                    color = VwSlateMuted
                )
            }
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge,
                color = VwInk
            )
            if (article.excerpt.isNotBlank()) {
                Text(
                    text = article.excerpt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VwSlateMuted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NewsDetailScreen(
    article: NewsArticle?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwCanvasWhite)
    ) {
        SubScreenTopBar(
            title = article?.category?.ifBlank { "Article" } ?: "Article",
            subtitle = article?.publishedDate,
            onBack = onBack
        )

        if (article == null) {
            EmptyStateView(
                icon = Icons.Filled.Article,
                title = "Article Not Found",
                subtitle = "This news item is no longer available."
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            if (article.imageSrc.isNotBlank()) {
                AsyncImage(
                    model = article.imageSrc,
                    contentDescription = stringResource(R.string.cd_news_cover),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = listOf(article.category, article.publishedDate, article.readTime)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  "),
                    style = TabularNumTextStyle.copy(fontSize = 12.sp),
                    color = VwSkyAccent
                )
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = VwInk
                )
                HorizontalDivider(thickness = 1.dp, color = VwHairlineBorder)
                Text(
                    text = article.bodyText.ifBlank { article.excerpt },
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                    color = VwInk
                )
            }
        }
    }
}

@Composable
fun CareersScreen(
    uiState: VwUiState,
    jobAppState: JobApplicationState,
    getBranchName: (String) -> String,
    onSubmitJobApplication: (
        context: Context,
        job: CareerJob,
        branchId: String,
        fullName: String,
        email: String,
        phone: String,
        idNumber: String,
        cityOrSuburb: String,
        yearsExperience: Int,
        highestQualification: String,
        driversLicenceCode: String,
        coverNote: String,
        resumeUri: Uri?,
        qualificationUri: Uri?,
        idCopyUri: Uri?,
        licenceUri: Uri?
    ) -> Unit,
    onResetJobApp: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedBranchFilter by remember { mutableStateOf<String?>(null) }
    var activeJobForModal by remember { mutableStateOf<CareerJob?>(null) }

    val filteredJobs = remember(uiState.jobs, selectedBranchFilter) {
        if (selectedBranchFilter == null) uiState.jobs
        else uiState.jobs.filter { it.dealershipId == selectedBranchFilter }
    }

    activeJobForModal?.let { job ->
        JobApplicationSheet(
            job = job,
            branchName = getBranchName(job.dealershipId),
            jobAppState = jobAppState,
            onSubmit = { fullName, email, phone, idNumber, city, exp, qual, licCode, cover, resUri, qualUri, idUri, licUri ->
                onSubmitJobApplication(
                    context,
                    job,
                    job.dealershipId.ifBlank { uiState.selectedBranch?.id.orEmpty() },
                    fullName,
                    email,
                    phone,
                    idNumber,
                    city,
                    exp,
                    qual,
                    licCode,
                    cover,
                    resUri,
                    qualUri,
                    idUri,
                    licUri
                )
            },
            onDismiss = {
                activeJobForModal = null
                onResetJobApp()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VwSurfaceOffWhite)
    ) {
        SubScreenTopBar(
            title = "Careers",
            subtitle = "Join Docrat Group VW",
            onBack = onBack
        )

        if (uiState.dealerships.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VwCanvasWhite)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedBranchFilter == null,
                    onClick = { selectedBranchFilter = null },
                    label = { Text("All Branches") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VwNavy,
                        selectedLabelColor = VwCanvasWhite
                    )
                )
                uiState.dealerships.forEach { branch ->
                    FilterChip(
                        selected = selectedBranchFilter == branch.id,
                        onClick = { selectedBranchFilter = branch.id },
                        label = { Text(branch.displayTitle) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VwNavy,
                            selectedLabelColor = VwCanvasWhite
                        )
                    )
                }
            }
        }

        if (filteredJobs.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Work,
                title = "No Open Vacancies",
                subtitle = "There are currently no active openings for this branch selection."
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredJobs, key = { it.id }) { job ->
                    CareerJobCard(
                        job = job,
                        branchName = getBranchName(job.dealershipId),
                        onApplyClick = {
                            if (job.applicationMode.equals("external", ignoreCase = true) &&
                                job.externalApplyUrl.isNotBlank()
                            ) {
                                ExternalIntents.openUrl(context, job.externalApplyUrl)
                            } else {
                                onResetJobApp()
                                activeJobForModal = job
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CareerJobCard(
    job: CareerJob,
    branchName: String,
    onApplyClick: () -> Unit
) {
    VwOutlinedCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (job.department.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = VwNavy) {
                        Text(
                            text = job.department,
                            style = MaterialTheme.typography.labelSmall,
                            color = VwCanvasWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (job.employmentType.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = VwSkyLight) {
                        Text(
                            text = job.employmentType,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VwNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(text = job.title, style = MaterialTheme.typography.titleLarge, color = VwInk)

            Text(
                text = listOf(
                    job.locationLabel.ifBlank { branchName },
                    if (job.closingDate.isNotBlank()) "Closes ${job.closingDate}" else ""
                ).filter { it.isNotBlank() }.joinToString("  •  "),
                style = TabularNumTextStyle.copy(fontSize = 12.sp),
                color = VwSlateMuted
            )

            if (job.summary.isNotBlank()) {
                Text(text = job.summary, style = MaterialTheme.typography.bodyMedium, color = VwInk)
            }

            if (job.responsibilities.isNotEmpty()) {
                Text("Key Responsibilities", style = MaterialTheme.typography.labelLarge, color = VwNavy)
                job.responsibilities.take(4).forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall, color = VwSlateMuted)
                }
            }

            if (job.requirements.isNotEmpty()) {
                Text("Requirements", style = MaterialTheme.typography.labelLarge, color = VwNavy)
                job.requirements.take(4).forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall, color = VwSlateMuted)
                }
            }

            if (job.requiresLicence) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(VwSkyLight)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Badge, null, tint = VwNavy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = job.licenceDescription.ifBlank { "Valid driver's licence required for this role." },
                        style = MaterialTheme.typography.bodySmall,
                        color = VwNavy
                    )
                }
            }

            val isExternal = job.applicationMode.equals("external", ignoreCase = true) &&
                job.externalApplyUrl.isNotBlank()

            Button(
                onClick = onApplyClick,
                colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("career_apply_btn_${job.id}")
            ) {
                if (isExternal) {
                    Icon(Icons.Filled.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply Externally")
                } else {
                    Text("Apply Now")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JobApplicationSheet(
    job: CareerJob,
    branchName: String,
    jobAppState: JobApplicationState,
    onSubmit: (
        fullName: String,
        email: String,
        phone: String,
        idNumber: String,
        cityOrSuburb: String,
        yearsExperience: Int,
        highestQualification: String,
        driversLicenceCode: String,
        coverNote: String,
        resumeUri: Uri?,
        qualificationUri: Uri?,
        idCopyUri: Uri?,
        licenceUri: Uri?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var cityOrSuburb by remember { mutableStateOf("") }
    var yearsExpText by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var licenceCode by remember { mutableStateOf("") }
    var coverNote by remember { mutableStateOf("") }

    var resumeUri by remember { mutableStateOf<Uri?>(null) }
    var qualificationUri by remember { mutableStateOf<Uri?>(null) }
    var idCopyUri by remember { mutableStateOf<Uri?>(null) }
    var licenceUri by remember { mutableStateOf<Uri?>(null) }
    var activePickerTarget by remember { mutableStateOf<String?>(null) }

    var popiaAccepted by remember { mutableStateOf(false) }
    var showPopia by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (activePickerTarget) {
                "resume" -> resumeUri = uri
                "qual" -> qualificationUri = uri
                "id" -> idCopyUri = uri
                "licence" -> licenceUri = uri
            }
        }
    }

    if (showPopia) {
        PopiaPrivacyDialog(onDismiss = { showPopia = false })
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VwNavy,
        unfocusedBorderColor = VwHairlineBorder,
        focusedLabelColor = VwNavy
    )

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
                    Text(job.title, style = MaterialTheme.typography.headlineSmall, color = VwNavy)
                    Text(job.locationLabel.ifBlank { branchName }, style = MaterialTheme.typography.bodySmall, color = VwSlateMuted)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            if (jobAppState is JobApplicationState.Success) {
                VwOutlinedCard(
                    backgroundColor = VwSuccessLight,
                    borderColor = VwSuccessGreen.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = VwSuccessGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Application Submitted", style = MaterialTheme.typography.titleMedium, color = VwSuccessGreen)
                        }
                        Text(
                            text = "Thank you for applying for ${job.title}. Our HR & dealership management team has received your documents.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VwInk
                        )
                        Text(
                            text = "Reference: ${jobAppState.applicationId}",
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
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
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
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = idNumber,
                    onValueChange = { idNumber = it },
                    label = { Text("SA ID / Passport Number *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cityOrSuburb,
                    onValueChange = { cityOrSuburb = it },
                    label = { Text("City or Suburb *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = yearsExpText,
                        onValueChange = { yearsExpText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Years Exp *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(0.75f)
                    )
                    OutlinedTextField(
                        value = licenceCode,
                        onValueChange = { licenceCode = it },
                        label = { Text("Licence Code") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("Highest Qualification *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = coverNote,
                    onValueChange = { coverNote = it },
                    label = { Text("Cover Note") },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Supporting Documents (PDF, JPG, or PNG)", style = MaterialTheme.typography.titleMedium, color = VwNavy)
                DocAttachmentRow(
                    label = "CV / Resume *",
                    selectedName = resumeUri?.let { getDisplayFileName(context, it) },
                    onPick = {
                        activePickerTarget = "resume"
                        docPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                    }
                )
                DocAttachmentRow(
                    label = "Qualification (Optional)",
                    selectedName = qualificationUri?.let { getDisplayFileName(context, it) },
                    onPick = {
                        activePickerTarget = "qual"
                        docPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                    }
                )
                DocAttachmentRow(
                    label = "ID Copy (Optional)",
                    selectedName = idCopyUri?.let { getDisplayFileName(context, it) },
                    onPick = {
                        activePickerTarget = "id"
                        docPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                    }
                )
                DocAttachmentRow(
                    label = if (job.requiresLicence) "Driver's Licence (Recommended)" else "Driver's Licence (Optional)",
                    selectedName = licenceUri?.let { getDisplayFileName(context, it) },
                    onPick = {
                        activePickerTarget = "licence"
                        docPicker.launch(arrayOf("application/pdf", "image/jpeg", "image/png"))
                    }
                )

                PopiaConsentRow(
                    checked = popiaAccepted,
                    onCheckedChange = { popiaAccepted = it },
                    onViewPolicy = { showPopia = true }
                )

                val err = validationError ?: (jobAppState as? JobApplicationState.Error)?.message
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

                val isBusy = jobAppState is JobApplicationState.Uploading || jobAppState is JobApplicationState.Submitting
                Button(
                    onClick = {
                        validationError = when {
                            fullName.trim().length < 2 -> "Please enter your full name."
                            !email.trim().contains("@") -> "Please enter a valid email address."
                            phone.trim().length < 7 -> "Please enter a valid phone number."
                            idNumber.trim().length < 6 -> "Please enter a valid ID / passport number."
                            cityOrSuburb.trim().isEmpty() -> "Please enter your city or suburb."
                            qualification.trim().isEmpty() -> "Please enter your highest qualification."
                            resumeUri == null -> "Please attach your CV / Resume."
                            !popiaAccepted -> "Please accept the POPIA privacy consent."
                            else -> null
                        }
                        if (validationError == null) {
                            onSubmit(
                                fullName,
                                email,
                                phone,
                                idNumber,
                                cityOrSuburb,
                                yearsExpText.toIntOrNull() ?: 0,
                                qualification,
                                licenceCode,
                                coverNote,
                                resumeUri,
                                qualificationUri,
                                idCopyUri,
                                licenceUri
                            )
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = VwNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("job_submit_btn")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = VwCanvasWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (jobAppState is JobApplicationState.Uploading) jobAppState.label else "Submitting Application..."
                        )
                    } else {
                        Text("Submit Application")
                    }
                }
            }
        }
    }
}

@Composable
private fun DocAttachmentRow(
    label: String,
    selectedName: String?,
    onPick: () -> Unit
) {
    OutlinedButton(
        onClick = onPick,
        border = BorderStroke(1.dp, if (selectedName != null) VwNavy else VwHairlineBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (selectedName != null) Icons.Filled.CheckCircle else Icons.Filled.AttachFile,
                    contentDescription = null,
                    tint = if (selectedName != null) VwSuccessGreen else VwNavy,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedName ?: label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedName != null) VwInk else VwSlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (selectedName != null) "Change" else "Attach",
                style = MaterialTheme.typography.labelMedium,
                color = VwSkyAccent
            )
        }
    }
}

private fun getDisplayFileName(context: Context, uri: Uri): String {
    return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
    } ?: "Selected File"
}
