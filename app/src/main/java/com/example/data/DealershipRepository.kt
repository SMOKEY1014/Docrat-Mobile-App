package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class DealershipRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(
        FirebaseApp.getInstance(),
        AppConfig.FIRESTORE_DATABASE_ID
    ),
    private val apiClient: VwApiClient = VwApiClient()
) {
    fun observeGroupSettings(): Flow<GroupSettings> = callbackFlow {
        val registration: ListenerRegistration = firestore
            .collection("groupSettings")
            .document("main")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "groupSettings listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(FirestoreMappers.toGroupSettings(snapshot))
                } else {
                    trySend(GroupSettings())
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeDealerships(): Flow<List<Dealership>> = callbackFlow {
        val registration = firestore
            .collection("dealerships")
            .whereEqualTo("archived", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "dealerships listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toDealership(doc) }.getOrNull() }
                    ?.sortedBy { it.name }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeVehicles(): Flow<List<Vehicle>> = callbackFlow {
        val registration = firestore
            .collection("vehicles")
            .whereEqualTo("status", "available")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "vehicles listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toVehicle(doc) }.getOrNull() }
                    ?.sortedByDescending { it.year }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observePromotions(): Flow<List<Promotion>> = callbackFlow {
        val registration = firestore
            .collection("promotions")
            .whereEqualTo("active", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "promotions listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toPromotion(doc) }.getOrNull() }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeNews(): Flow<List<NewsArticle>> = callbackFlow {
        val registration = firestore
            .collection("news")
            .whereEqualTo("archived", false)
            .orderBy("publishedDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "news ordered listener fallback: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toNewsArticle(doc) }.getOrNull() }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeNewsUnorderedFallback(): Flow<List<NewsArticle>> = callbackFlow {
        val registration = firestore
            .collection("news")
            .whereEqualTo("archived", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toNewsArticle(doc) }.getOrNull() }
                    ?.sortedByDescending { it.publishedDate }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeCareersJobs(): Flow<List<CareerJob>> = callbackFlow {
        val registration = firestore
            .collection("careersJobs")
            .whereEqualTo("active", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "careersJobs listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> runCatching { FirestoreMappers.toCareerJob(doc) }.getOrNull() }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun submitLead(
        leadType: String,
        fullName: String,
        phone: String,
        email: String,
        subject: String,
        details: String,
        submittedAtDealershipId: String,
        homeDealershipId: String?
    ): Result<String> {
        return try {
            require(leadType in LeadTypes.allowed) { "Unsupported lead type: $leadType" }
            val cleanName = fullName.trim().take(120)
            val cleanPhone = phone.trim().take(30)
            val cleanEmail = email.trim().take(140)
            val cleanSubject = subject.trim().take(200)
            val cleanDetails = details.trim().take(6000)

            require(cleanName.length in 2..120) { "Full name must be between 2 and 120 characters." }
            require(cleanPhone.length in 7..30) { "Phone number must be between 7 and 30 characters." }
            require(cleanEmail.length in 5..140 && cleanEmail.contains("@")) {
                "Please enter a valid email address."
            }
            require(cleanSubject.length in 2..200) { "Subject must be between 2 and 200 characters." }
            require(submittedAtDealershipId.isNotBlank()) { "Please select a dealership branch." }

            val leadId = AppConfig.generateId("lead")
            val normalizedHomeBranch = homeDealershipId?.takeIf { it.isNotBlank() }

            // Exact 11 keys required by Firestore security rules (hasOnly enforced)
            val payload = hashMapOf<String, Any?>(
                "id" to leadId,
                "leadType" to leadType,
                "fullName" to cleanName,
                "phone" to cleanPhone,
                "email" to cleanEmail,
                "subject" to cleanSubject,
                "details" to cleanDetails,
                "submittedAtDealershipId" to submittedAtDealershipId,
                "homeDealershipId" to normalizedHomeBranch,
                "status" to "new",
                "createdAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("leads").document(leadId).set(payload).await()

            // Immediately trigger email notification to branch
            apiClient.notifyLead(
                NotifyLeadRequest(
                    leadId = leadId,
                    leadType = leadType,
                    fullName = cleanName,
                    phone = cleanPhone,
                    email = cleanEmail,
                    subject = cleanSubject,
                    details = cleanDetails,
                    submittedAtDealershipId = submittedAtDealershipId,
                    homeDealershipId = normalizedHomeBranch
                )
            ).onFailure { err ->
                Log.w(TAG, "notify-lead API warning (lead saved in Firestore): ${err.message}")
            }

            Result.success(leadId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "submitLead failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun scanLicenceDisc(context: Context, imageUri: Uri): Result<LicenceDiscResult> {
        return try {
            val (bytes, mimeType) = apiClient.prepareCompressedLicenceImage(context, imageUri).getOrThrow()
            apiClient.extractLicenceDisc(bytes, mimeType, "licence-disc.jpg")
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "scanLicenceDisc failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun uploadCareerDocument(context: Context, uri: Uri): Result<CareerDocRef> {
        return try {
            val (bytes, mimeType, fileName) = apiClient.readCareerFileBytes(context, uri).getOrThrow()
            apiClient.uploadCareerDoc(bytes, mimeType, fileName)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "uploadCareerDocument failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun submitJobApplication(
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
        resumeDoc: CareerDocRef,
        qualificationDoc: CareerDocRef?,
        idCopyDoc: CareerDocRef?,
        licenceDoc: CareerDocRef?
    ): Result<String> {
        return try {
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanIdNumber = idNumber.trim()
            val cleanCity = cityOrSuburb.trim()
            val cleanQual = highestQualification.trim()
            val cleanLicenceCode = driversLicenceCode.trim()
            val cleanCover = coverNote.trim()

            require(cleanName.length >= 2) { "Please enter your full name." }
            require(cleanEmail.contains("@")) { "Please enter a valid email address." }
            require(cleanPhone.length >= 7) { "Please enter a valid phone number." }
            require(cleanIdNumber.length >= 6) { "Please enter a valid ID / passport number." }
            require(cleanCity.isNotBlank()) { "Please enter your city or suburb." }
            require(resumeDoc.url.isNotBlank()) { "Please upload your CV / Resume." }

            val applicationId = AppConfig.generateId("app")
            val targetBranchId = branchId.ifBlank { job.dealershipId }

            val payload = hashMapOf<String, Any?>(
                "id" to applicationId,
                "jobId" to job.id,
                "jobTitle" to job.title,
                "branchId" to targetBranchId,
                "fullName" to cleanName,
                "email" to cleanEmail,
                "phone" to cleanPhone,
                "idNumber" to cleanIdNumber,
                "cityOrSuburb" to cleanCity,
                "yearsExperience" to yearsExperience,
                "highestQualification" to cleanQual,
                "driversLicenceCode" to cleanLicenceCode,
                "coverNote" to cleanCover,
                "resumeDoc" to resumeDoc.toFirestoreMap(),
                "qualificationDoc" to qualificationDoc?.toFirestoreMap(),
                "idCopyDoc" to idCopyDoc?.toFirestoreMap(),
                "licenceDoc" to licenceDoc?.toFirestoreMap(),
                "status" to "new",
                "createdAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("jobApplications").document(applicationId).set(payload).await()

            apiClient.notifyLead(
                NotifyLeadRequest(
                    leadId = applicationId,
                    leadType = "job-application",
                    fullName = cleanName,
                    phone = cleanPhone,
                    email = cleanEmail,
                    subject = "Job Application: ${job.title}",
                    details = buildString {
                        appendLine("Position: ${job.title}")
                        appendLine("City/Suburb: $cleanCity")
                        appendLine("Experience: $yearsExperience years")
                        appendLine("Qualification: $cleanQual")
                        if (cleanLicenceCode.isNotEmpty()) appendLine("Licence Code: $cleanLicenceCode")
                        appendLine("CV: ${resumeDoc.fileName} (${resumeDoc.url})")
                        if (cleanCover.isNotEmpty()) {
                            appendLine()
                            appendLine("Cover Note:")
                            appendLine(cleanCover)
                        }
                    },
                    submittedAtDealershipId = targetBranchId,
                    homeDealershipId = job.dealershipId.takeIf { it.isNotBlank() }
                )
            ).onFailure { err ->
                Log.w(TAG, "notify-lead API warning for job app: ${err.message}")
            }

            Result.success(applicationId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "submitJobApplication failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "DealershipRepository"
    }
}
