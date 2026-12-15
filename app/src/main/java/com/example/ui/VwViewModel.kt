package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BranchPreferences
import com.example.data.CareerDocRef
import com.example.data.CareerJob
import com.example.data.Dealership
import com.example.data.DealershipRepository
import com.example.data.GroupSettings
import com.example.data.LicenceDiscResult
import com.example.data.NewsArticle
import com.example.data.Promotion
import com.example.data.Vehicle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LeadSubmissionState {
    data object Idle : LeadSubmissionState
    data object Submitting : LeadSubmissionState
    data class Success(val leadId: String, val message: String) : LeadSubmissionState
    data class Error(val message: String) : LeadSubmissionState
}

sealed interface LicenceScanState {
    data object Idle : LicenceScanState
    data object Scanning : LicenceScanState
    data class Success(val result: LicenceDiscResult) : LicenceScanState
    data class Error(val message: String) : LicenceScanState
}

sealed interface JobApplicationState {
    data object Idle : JobApplicationState
    data class Uploading(val label: String) : JobApplicationState
    data object Submitting : JobApplicationState
    data class Success(val applicationId: String) : JobApplicationState
    data class Error(val message: String) : JobApplicationState
}

data class LeadDraft(
    val leadType: String,
    val title: String,
    val subtitle: String = "",
    val defaultSubject: String,
    val defaultDetails: String = "",
    val homeDealershipId: String? = null
)

data class VwUiState(
    val groupSettings: GroupSettings = GroupSettings(),
    val dealerships: List<Dealership> = emptyList(),
    val selectedBranch: Dealership? = null,
    val vehicles: List<Vehicle> = emptyList(),
    val promotions: List<Promotion> = emptyList(),
    val scopedPromotions: List<Promotion> = emptyList(),
    val news: List<NewsArticle> = emptyList(),
    val jobs: List<CareerJob> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class VwViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DealershipRepository()
    private val branchPrefs = BranchPreferences(application.applicationContext)

    private val _leadState = MutableStateFlow<LeadSubmissionState>(LeadSubmissionState.Idle)
    val leadState: StateFlow<LeadSubmissionState> = _leadState.asStateFlow()

    private val _licenceScanState = MutableStateFlow<LicenceScanState>(LicenceScanState.Idle)
    val licenceScanState: StateFlow<LicenceScanState> = _licenceScanState.asStateFlow()

    private val _jobAppState = MutableStateFlow<JobApplicationState>(JobApplicationState.Idle)
    val jobAppState: StateFlow<JobApplicationState> = _jobAppState.asStateFlow()

    private val _dataError = MutableStateFlow<String?>(null)

    private val groupSettingsFlow = repository.observeGroupSettings()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.e(TAG, "Group settings error", e)
            _dataError.value = e.localizedMessage
            emit(GroupSettings())
        }

    private val dealershipsFlow = repository.observeDealerships()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.e(TAG, "Dealerships error", e)
            _dataError.value = e.localizedMessage
            emit(emptyList())
        }

    private val vehiclesFlow = repository.observeVehicles()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.e(TAG, "Vehicles error", e)
            _dataError.value = e.localizedMessage
            emit(emptyList())
        }

    private val promotionsFlow = repository.observePromotions()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.e(TAG, "Promotions error", e)
            emit(emptyList())
        }

    private val newsFlow = repository.observeNews()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.w(TAG, "News ordered query fallback", e)
            repository.observeNewsUnorderedFallback()
                .catch { fallbackErr ->
                    if (fallbackErr is CancellationException) throw fallbackErr
                    emit(emptyList())
                }
                .collect { emit(it) }
        }

    private val jobsFlow = repository.observeCareersJobs()
        .catch { e ->
            if (e is CancellationException) throw e
            Log.e(TAG, "Jobs error", e)
            emit(emptyList())
        }

    val uiState: StateFlow<VwUiState> = combine(
        groupSettingsFlow,
        dealershipsFlow,
        branchPrefs.selectedBranchId,
        vehiclesFlow,
        promotionsFlow,
        newsFlow,
        jobsFlow,
        _dataError
    ) { values ->
        val settings = values[0] as GroupSettings
        @Suppress("UNCHECKED_CAST")
        val branches = values[1] as List<Dealership>
        val savedBranchId = values[2] as String?
        @Suppress("UNCHECKED_CAST")
        val vehicles = values[3] as List<Vehicle>
        @Suppress("UNCHECKED_CAST")
        val promos = values[4] as List<Promotion>
        @Suppress("UNCHECKED_CAST")
        val articles = values[5] as List<NewsArticle>
        @Suppress("UNCHECKED_CAST")
        val jobs = values[6] as List<CareerJob>
        val err = values[7] as String?

        val activeBranch = branches.firstOrNull { it.id == savedBranchId }
            ?: branches.firstOrNull { it.id == settings.defaultBranchId }
            ?: branches.firstOrNull()

        val activeBranchId = activeBranch?.id.orEmpty()
        val scopedPromos = promos.filter { promo ->
            promo.scope.equals("MASTER", ignoreCase = true) ||
                (activeBranchId.isNotBlank() && promo.dealershipId == activeBranchId)
        }

        VwUiState(
            groupSettings = settings,
            dealerships = branches,
            selectedBranch = activeBranch,
            vehicles = vehicles,
            promotions = promos,
            scopedPromotions = scopedPromos,
            news = articles,
            jobs = jobs,
            isLoading = false,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VwUiState(isLoading = true)
    )

    fun selectBranch(branchId: String) {
        viewModelScope.launch {
            branchPrefs.setSelectedBranchId(branchId)
        }
    }

    fun getBranchDisplayName(branchId: String): String {
        val branch = uiState.value.dealerships.firstOrNull { it.id == branchId }
        return branch?.displayTitle ?: branchId.replaceFirstChar { it.uppercase() }
    }

    fun submitLead(
        leadType: String,
        fullName: String,
        phone: String,
        email: String,
        subject: String,
        details: String,
        submittedAtDealershipId: String,
        homeDealershipId: String?,
        successMessage: String = "Your enquiry has been sent to the dealership team."
    ) {
        viewModelScope.launch {
            _leadState.value = LeadSubmissionState.Submitting
            val result = repository.submitLead(
                leadType = leadType,
                fullName = fullName,
                phone = phone,
                email = email,
                subject = subject,
                details = details,
                submittedAtDealershipId = submittedAtDealershipId,
                homeDealershipId = homeDealershipId
            )
            _leadState.value = result.fold(
                onSuccess = { id -> LeadSubmissionState.Success(id, successMessage) },
                onFailure = { err ->
                    LeadSubmissionState.Error(err.localizedMessage ?: "Failed to submit enquiry.")
                }
            )
        }
    }

    fun resetLeadState() {
        _leadState.value = LeadSubmissionState.Idle
    }

    fun scanLicenceDisc(context: Context, uri: Uri) {
        viewModelScope.launch {
            _licenceScanState.value = LicenceScanState.Scanning
            val result = repository.scanLicenceDisc(context, uri)
            _licenceScanState.value = result.fold(
                onSuccess = { disc -> LicenceScanState.Success(disc) },
                onFailure = { err ->
                    LicenceScanState.Error(
                        err.localizedMessage ?: "Could not scan licence disc. Please try a clearer photo."
                    )
                }
            )
        }
    }

    fun resetLicenceScanState() {
        _licenceScanState.value = LicenceScanState.Idle
    }

    fun submitJobApplication(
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
    ) {
        viewModelScope.launch {
            if (resumeUri == null) {
                _jobAppState.value = JobApplicationState.Error("Please attach your CV / Resume (PDF or image).")
                return@launch
            }
            try {
                _jobAppState.value = JobApplicationState.Uploading("Uploading CV / Resume...")
                val resumeDoc: CareerDocRef = repository.uploadCareerDocument(context, resumeUri).getOrThrow()

                val qualDoc: CareerDocRef? = qualificationUri?.let {
                    _jobAppState.value = JobApplicationState.Uploading("Uploading qualification...")
                    repository.uploadCareerDocument(context, it).getOrThrow()
                }

                val idDoc: CareerDocRef? = idCopyUri?.let {
                    _jobAppState.value = JobApplicationState.Uploading("Uploading ID copy...")
                    repository.uploadCareerDocument(context, it).getOrThrow()
                }

                val licDoc: CareerDocRef? = licenceUri?.let {
                    _jobAppState.value = JobApplicationState.Uploading("Uploading driver's licence...")
                    repository.uploadCareerDocument(context, it).getOrThrow()
                }

                _jobAppState.value = JobApplicationState.Submitting
                val result = repository.submitJobApplication(
                    job = job,
                    branchId = branchId,
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    idNumber = idNumber,
                    cityOrSuburb = cityOrSuburb,
                    yearsExperience = yearsExperience,
                    highestQualification = highestQualification,
                    driversLicenceCode = driversLicenceCode,
                    coverNote = coverNote,
                    resumeDoc = resumeDoc,
                    qualificationDoc = qualDoc,
                    idCopyDoc = idDoc,
                    licenceDoc = licDoc
                )
                _jobAppState.value = result.fold(
                    onSuccess = { appId -> JobApplicationState.Success(appId) },
                    onFailure = { err ->
                        JobApplicationState.Error(err.localizedMessage ?: "Application submission failed.")
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _jobAppState.value = JobApplicationState.Error(
                    e.localizedMessage ?: "Failed to upload documents or submit application."
                )
            }
        }
    }

    fun resetJobApplicationState() {
        _jobAppState.value = JobApplicationState.Idle
    }

    companion object {
        private const val TAG = "VwViewModel"
    }
}
