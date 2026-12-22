package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class CustomerSyncResult<T>(
    val data: T,
    val syncStatus: SyncStatus,
    val note: String? = null
)

class CustomerRepository(
    context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(
        FirebaseApp.getInstance(),
        AppConfig.FIRESTORE_DATABASE_ID
    )
) {
    private val prefs = CustomerPreferences(context.applicationContext)
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to manage your profile and garage.")
    }

    suspend fun loadCustomerState(
        defaultBranchId: String
    ): Pair<CustomerSyncResult<CustomerProfile>, CustomerSyncResult<List<SavedVehicle>>> {
        val user = auth.currentUser
            ?: return CustomerSyncResult(CustomerProfile(), SyncStatus.LOCAL_ONLY) to
                CustomerSyncResult(emptyList(), SyncStatus.LOCAL_ONLY)

        val uid = user.uid
        val cachedProfile = prefs.readProfile(uid)
        val cachedGarage = prefs.readGarage(uid)

        val fallbackProfile = cachedProfile ?: CustomerProfile(
            uid = uid,
            fullName = user.displayName.orEmpty(),
            email = user.email.orEmpty(),
            preferredBranchId = defaultBranchId
        )

        val profileResult = try {
            val path = "customerProfiles/$uid"
            val doc = firestore.collection("customerProfiles").document(uid).get().await()
            if (doc.exists()) {
                val remote = doc.toObject(CustomerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: fallbackProfile
                val merged = remote.copy(
                    uid = uid,
                    fullName = remote.fullName.ifBlank { fallbackProfile.fullName },
                    email = remote.email.ifBlank { user.email.orEmpty() },
                    preferredBranchId = remote.preferredBranchId.ifBlank { defaultBranchId }
                )
                prefs.saveProfile(merged)
                CustomerSyncResult(merged, SyncStatus.SYNCED)
            } else {
                prefs.saveProfile(fallbackProfile)
                CustomerSyncResult(fallbackProfile, SyncStatus.SYNCED)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "customerProfiles/$uid")
            val status = if (e.isPermissionDenied()) SyncStatus.CLOUD_PENDING else SyncStatus.LOCAL_ONLY
            CustomerSyncResult(
                data = fallbackProfile,
                syncStatus = status,
                note = if (e.isPermissionDenied()) {
                    "Saved safely on this device. Cloud sync will activate once production rules enable customerProfiles."
                } else {
                    "Offline — showing your last saved profile."
                }
            )
        }

        val garageResult = try {
            val path = "customerProfiles/$uid/garage"
            val snapshot = firestore.collection("customerProfiles")
                .document(uid)
                .collection("garage")
                .get()
                .await()
            val remoteVehicles = snapshot.documents
                .mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SavedVehicle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                }
                .sortedWith(compareByDescending<SavedVehicle> { it.primaryVehicle }.thenBy { it.displayTitle })
            if (remoteVehicles.isNotEmpty() || cachedGarage.isEmpty()) {
                prefs.saveGarage(uid, remoteVehicles)
                CustomerSyncResult(remoteVehicles, SyncStatus.SYNCED)
            } else {
                CustomerSyncResult(cachedGarage, SyncStatus.CLOUD_PENDING)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "customerProfiles/$uid/garage")
            val status = if (e.isPermissionDenied()) SyncStatus.CLOUD_PENDING else SyncStatus.LOCAL_ONLY
            CustomerSyncResult(cachedGarage, status)
        }

        return profileResult to garageResult
    }

    suspend fun saveProfile(
        fullName: String,
        phone: String,
        recoveryPhone: String = "",
        preferredBranchId: String,
        marketingOptIn: Boolean,
        popiaAccepted: Boolean,
        existingProfile: CustomerProfile?
    ): Result<CustomerSyncResult<CustomerProfile>> {
        return try {
            val uid = requireUserId()
            val userEmail = auth.currentUser?.email.orEmpty().trim()
            val cleanName = fullName.trim().take(120)
            val cleanPhone = phone.trim().take(30)
            val cleanRecoveryPhone = recoveryPhone.trim().take(30)

            require(cleanName.length in 2..120) { "Full name must be between 2 and 120 characters." }
            if (cleanPhone.isNotEmpty()) {
                require(cleanPhone.length in 7..30) { "Phone number must be between 7 and 30 characters." }
            }
            if (cleanRecoveryPhone.isNotEmpty()) {
                require(cleanRecoveryPhone.length in 7..30) { "Recovery phone number must be between 7 and 30 characters." }
            }
            require(popiaAccepted) { "Please accept the POPIA privacy notice to save your profile." }

            val updatedLocal = (existingProfile ?: CustomerProfile(uid = uid)).copy(
                uid = uid,
                fullName = cleanName,
                email = userEmail.ifBlank { existingProfile?.email.orEmpty() },
                phone = cleanPhone,
                recoveryPhone = cleanRecoveryPhone,
                preferredBranchId = preferredBranchId.trim(),
                marketingOptIn = marketingOptIn,
                popiaAccepted = true
            )
            // Always save locally first so customer never loses their profile edits
            prefs.saveProfile(updatedLocal)

            val path = "customerProfiles/$uid"
            // Never write loyaltyPoints/serviceVisits/partsPurchases/loyaltyTierName from client
            val payload = hashMapOf<String, Any>(
                "fullName" to updatedLocal.fullName,
                "email" to updatedLocal.email,
                "phone" to updatedLocal.phone,
                "recoveryPhone" to updatedLocal.recoveryPhone,
                "preferredBranchId" to updatedLocal.preferredBranchId,
                "marketingOptIn" to updatedLocal.marketingOptIn,
                "popiaAccepted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingProfile?.createdAt == null) {
                payload["createdAt"] = FieldValue.serverTimestamp()
            }

            return try {
                firestore.collection("customerProfiles")
                    .document(uid)
                    .set(payload, SetOptions.merge())
                    .await()
                Result.success(CustomerSyncResult(updatedLocal, SyncStatus.SYNCED))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, path)
                Result.success(
                    CustomerSyncResult(
                        data = updatedLocal,
                        syncStatus = if (e.isPermissionDenied()) SyncStatus.CLOUD_PENDING else SyncStatus.LOCAL_ONLY,
                        note = if (e.isPermissionDenied()) {
                            "Profile saved on this device. Enable customerProfiles rules in Firestore to sync across devices."
                        } else {
                            "Profile saved on this device (offline)."
                        }
                    )
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "saveProfile validation failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun saveVehicle(
        vehicle: SavedVehicle,
        existingGarage: List<SavedVehicle>
    ): Result<CustomerSyncResult<List<SavedVehicle>>> {
        return try {
            val uid = requireUserId()
            val cleanReg = vehicle.registrationNumber.trim().uppercase().take(24)
            val cleanVin = vehicle.vin.trim().uppercase().take(24)
            val cleanEngine = vehicle.engineNumber.trim().uppercase().take(32)
            val cleanMake = vehicle.make.trim().take(60).ifBlank { "Volkswagen" }
            val cleanModel = vehicle.model.trim().take(80)
            val cleanNickname = vehicle.nickname.trim().take(60)
            val cleanColour = vehicle.colour.trim().take(40)
            val cleanExpiry = vehicle.discExpiryDate.trim().take(24)
            val cleanDiscNo = vehicle.discNumber.trim().take(32)
            val cleanNotes = vehicle.notes.trim().take(500)

            require(cleanReg.isNotBlank() || cleanModel.isNotBlank() || cleanNickname.isNotBlank()) {
                "Please enter a registration number or vehicle model."
            }

            val isNew = vehicle.id.isBlank()
            val vehicleId = if (isNew) AppConfig.generateId("car") else vehicle.id
            val previous = existingGarage.firstOrNull { it.id == vehicleId }

            // Automatically retain old plate number in plateHistory when updated
            val updatedHistory = buildList {
                addAll(previous?.plateHistory.orEmpty())
                val oldReg = previous?.registrationNumber?.trim()?.uppercase().orEmpty()
                if (oldReg.isNotBlank() && oldReg != cleanReg && !contains(oldReg)) {
                    add(oldReg)
                }
            }.takeLast(10)

            val shouldBePrimary = vehicle.primaryVehicle || existingGarage.isEmpty()
            val finalVehicle = vehicle.copy(
                id = vehicleId,
                userId = uid,
                nickname = cleanNickname,
                registrationNumber = cleanReg,
                vin = cleanVin,
                engineNumber = cleanEngine,
                make = cleanMake,
                model = cleanModel,
                year = vehicle.year.coerceIn(0, 2100),
                colour = cleanColour,
                currentMileage = vehicle.currentMileage.coerceAtLeast(0),
                discExpiryDate = cleanExpiry,
                discNumber = cleanDiscNo,
                primaryVehicle = shouldBePrimary,
                plateHistory = updatedHistory,
                notes = cleanNotes
            )

            val nextGarage = existingGarage
                .filterNot { it.id == vehicleId }
                .map { if (shouldBePrimary) it.copy(primaryVehicle = false) else it }
                .plus(finalVehicle)
                .sortedWith(compareByDescending<SavedVehicle> { it.primaryVehicle }.thenBy { it.displayTitle })

            prefs.saveGarage(uid, nextGarage)

            val docPath = "customerProfiles/$uid/garage/$vehicleId"
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "nickname" to finalVehicle.nickname,
                "registrationNumber" to finalVehicle.registrationNumber,
                "vin" to finalVehicle.vin,
                "engineNumber" to finalVehicle.engineNumber,
                "make" to finalVehicle.make,
                "model" to finalVehicle.model,
                "year" to finalVehicle.year,
                "colour" to finalVehicle.colour,
                "currentMileage" to finalVehicle.currentMileage,
                "discExpiryDate" to finalVehicle.discExpiryDate,
                "discNumber" to finalVehicle.discNumber,
                "primaryVehicle" to finalVehicle.primaryVehicle,
                "plateHistory" to finalVehicle.plateHistory,
                "notes" to finalVehicle.notes,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew) {
                payload["createdAt"] = FieldValue.serverTimestamp()
            }

            return try {
                val garageCol = firestore.collection("customerProfiles").document(uid).collection("garage")
                garageCol.document(vehicleId).set(payload, SetOptions.merge()).await()
                if (shouldBePrimary) {
                    existingGarage
                        .filter { it.id != vehicleId && it.primaryVehicle }
                        .forEach { other ->
                            garageCol.document(other.id)
                                .update(mapOf("primaryVehicle" to false, "updatedAt" to FieldValue.serverTimestamp()))
                                .await()
                        }
                }
                Result.success(CustomerSyncResult(nextGarage, SyncStatus.SYNCED))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, docPath)
                Result.success(
                    CustomerSyncResult(
                        data = nextGarage,
                        syncStatus = if (e.isPermissionDenied()) SyncStatus.CLOUD_PENDING else SyncStatus.LOCAL_ONLY,
                        note = if (e.isPermissionDenied()) {
                            "Vehicle saved on this device. Enable customerProfiles/garage rules in Firestore for cloud sync."
                        } else {
                            "Vehicle saved on this device (offline)."
                        }
                    )
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "saveVehicle validation failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteVehicle(
        vehicleId: String,
        existingGarage: List<SavedVehicle>
    ): Result<CustomerSyncResult<List<SavedVehicle>>> {
        return try {
            val uid = requireUserId()
            require(vehicleId.isNotBlank()) { "Invalid vehicle ID." }

            val remaining = existingGarage.filterNot { it.id == vehicleId }
            val nextGarage = if (remaining.isNotEmpty() && remaining.none { it.primaryVehicle }) {
                remaining.mapIndexed { idx, v -> if (idx == 0) v.copy(primaryVehicle = true) else v }
            } else {
                remaining
            }
            prefs.saveGarage(uid, nextGarage)

            val docPath = "customerProfiles/$uid/garage/$vehicleId"
            return try {
                val garageCol = firestore.collection("customerProfiles").document(uid).collection("garage")
                garageCol.document(vehicleId).delete().await()
                val newPrimary = nextGarage.firstOrNull { it.primaryVehicle }
                if (newPrimary != null && existingGarage.firstOrNull { it.id == vehicleId }?.primaryVehicle == true) {
                    garageCol.document(newPrimary.id)
                        .update(mapOf("primaryVehicle" to true, "updatedAt" to FieldValue.serverTimestamp()))
                        .await()
                }
                Result.success(CustomerSyncResult(nextGarage, SyncStatus.SYNCED))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, docPath)
                Result.success(
                    CustomerSyncResult(
                        data = nextGarage,
                        syncStatus = if (e.isPermissionDenied()) SyncStatus.CLOUD_PENDING else SyncStatus.LOCAL_ONLY
                    )
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setPrimaryVehicle(
        vehicleId: String,
        existingGarage: List<SavedVehicle>
    ): Result<CustomerSyncResult<List<SavedVehicle>>> {
        val target = existingGarage.firstOrNull { it.id == vehicleId }
            ?: return Result.failure(IllegalArgumentException("Vehicle not found."))
        return saveVehicle(target.copy(primaryVehicle = true), existingGarage)
    }

    suspend fun deleteAllCustomerData(existingGarage: List<SavedVehicle>): Result<Unit> {
        return try {
            val uid = requireUserId()
            // Clear local DataStore immediately (POPIA right to erasure)
            prefs.clearUserData(uid)

            try {
                val profileDoc = firestore.collection("customerProfiles").document(uid)
                val garageCol = profileDoc.collection("garage")
                existingGarage.forEach { car ->
                    garageCol.document(car.id).delete().await()
                }
                profileDoc.delete().await()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "customerProfiles/$uid")
            }
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "CustomerRepository"
    }
}
