package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.squareup.moshi.JsonClass

enum class LoyaltyTier(
    val displayName: String,
    val minPoints: Int,
    val discountPercent: Int,
    val summary: String
) {
    MEMBER(
        displayName = "Member",
        minPoints = 0,
        discountPercent = 0,
        summary = "Earn 10 pts per service & 1 pt per R100 on parts."
    ),
    SILVER(
        displayName = "Silver",
        minPoints = 50,
        discountPercent = 5,
        summary = "5% off eligible parts & workshop labour."
    ),
    GOLD(
        displayName = "Gold",
        minPoints = 150,
        discountPercent = 10,
        summary = "10% off parts & labour + priority service booking."
    ),
    PLATINUM(
        displayName = "Platinum",
        minPoints = 300,
        discountPercent = 15,
        summary = "15% off parts & labour + VIP event invites."
    );

    fun nextTier(): LoyaltyTier? = when (this) {
        MEMBER -> SILVER
        SILVER -> GOLD
        GOLD -> PLATINUM
        PLATINUM -> null
    }

    companion object {
        fun fromPoints(points: Int): LoyaltyTier {
            return entries.lastOrNull { points >= it.minPoints } ?: MEMBER
        }

        fun fromRaw(raw: String?, fallbackPoints: Int): LoyaltyTier {
            val matched = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
            return matched ?: fromPoints(fallbackPoints)
        }
    }
}

enum class SyncStatus(val label: String) {
    LOCAL_ONLY("Saved on device"),
    SYNCING("Syncing…"),
    SYNCED("Synced to cloud"),
    CLOUD_PENDING("Saved on device • Cloud pending")
}

@Keep
@IgnoreExtraProperties
data class CustomerProfile(
    @DocumentId val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val recoveryPhone: String = "",
    val preferredBranchId: String = "",
    val marketingOptIn: Boolean = false,
    val popiaAccepted: Boolean = false,
    val loyaltyPoints: Int = 0,
    val serviceVisits: Int = 0,
    val partsPurchases: Int = 0,
    val loyaltyTierName: String = LoyaltyTier.MEMBER.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val tier: LoyaltyTier
        get() = LoyaltyTier.fromRaw(loyaltyTierName, loyaltyPoints)

    val memberCode: String
        get() {
            val suffix = uid.take(6).uppercase().ifBlank { "GUEST" }
            return "DG-$suffix"
        }
}

@Keep
@IgnoreExtraProperties
data class SavedVehicle(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nickname: String = "",
    val registrationNumber: String = "",
    val vin: String = "",
    val engineNumber: String = "",
    val make: String = "Volkswagen",
    val model: String = "",
    val year: Int = 0,
    val colour: String = "",
    val currentMileage: Int = 0,
    val discExpiryDate: String = "",
    val discNumber: String = "",
    val primaryVehicle: Boolean = false,
    val plateHistory: List<String> = emptyList(),
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val displayTitle: String
        get() {
            val makeModel = listOf(make, model).filter { it.isNotBlank() }.joinToString(" ")
            val yearPrefix = if (year > 1900) "$year " else ""
            return nickname.ifBlank {
                (yearPrefix + makeModel).trim().ifBlank { registrationNumber.ifBlank { "Saved Vehicle" } }
            }
        }

    val subtitleLine: String
        get() = listOfNotNull(
            listOf(make, model).filter { it.isNotBlank() }.joinToString(" ").takeIf { it.isNotBlank() && nickname.isNotBlank() },
            year.takeIf { it > 1900 }?.toString(),
            colour.takeIf { it.isNotBlank() }
        ).joinToString(" • ")
}

@JsonClass(generateAdapter = true)
data class CachedCustomerProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val recoveryPhone: String = "",
    val preferredBranchId: String = "",
    val marketingOptIn: Boolean = false,
    val popiaAccepted: Boolean = false,
    val loyaltyPoints: Int = 0,
    val serviceVisits: Int = 0,
    val partsPurchases: Int = 0,
    val loyaltyTierName: String = LoyaltyTier.MEMBER.name
) {
    fun toModel(): CustomerProfile = CustomerProfile(
        uid = uid,
        fullName = fullName,
        email = email,
        phone = phone,
        recoveryPhone = recoveryPhone,
        preferredBranchId = preferredBranchId,
        marketingOptIn = marketingOptIn,
        popiaAccepted = popiaAccepted,
        loyaltyPoints = loyaltyPoints,
        serviceVisits = serviceVisits,
        partsPurchases = partsPurchases,
        loyaltyTierName = loyaltyTierName
    )

    companion object {
        fun fromModel(profile: CustomerProfile): CachedCustomerProfile = CachedCustomerProfile(
            uid = profile.uid,
            fullName = profile.fullName,
            email = profile.email,
            phone = profile.phone,
            recoveryPhone = profile.recoveryPhone,
            preferredBranchId = profile.preferredBranchId,
            marketingOptIn = profile.marketingOptIn,
            popiaAccepted = profile.popiaAccepted,
            loyaltyPoints = profile.loyaltyPoints,
            serviceVisits = profile.serviceVisits,
            partsPurchases = profile.partsPurchases,
            loyaltyTierName = profile.loyaltyTierName
        )
    }
}

@JsonClass(generateAdapter = true)
data class CachedSavedVehicle(
    val id: String = "",
    val userId: String = "",
    val nickname: String = "",
    val registrationNumber: String = "",
    val vin: String = "",
    val engineNumber: String = "",
    val make: String = "Volkswagen",
    val model: String = "",
    val year: Int = 0,
    val colour: String = "",
    val currentMileage: Int = 0,
    val discExpiryDate: String = "",
    val discNumber: String = "",
    val primaryVehicle: Boolean = false,
    val plateHistory: List<String> = emptyList(),
    val notes: String = ""
) {
    fun toModel(): SavedVehicle = SavedVehicle(
        id = id,
        userId = userId,
        nickname = nickname,
        registrationNumber = registrationNumber,
        vin = vin,
        engineNumber = engineNumber,
        make = make,
        model = model,
        year = year,
        colour = colour,
        currentMileage = currentMileage,
        discExpiryDate = discExpiryDate,
        discNumber = discNumber,
        primaryVehicle = primaryVehicle,
        plateHistory = plateHistory,
        notes = notes
    )

    companion object {
        fun fromModel(v: SavedVehicle): CachedSavedVehicle = CachedSavedVehicle(
            id = v.id,
            userId = v.userId,
            nickname = v.nickname,
            registrationNumber = v.registrationNumber,
            vin = v.vin,
            engineNumber = v.engineNumber,
            make = v.make,
            model = v.model,
            year = v.year,
            colour = v.colour,
            currentMileage = v.currentMileage,
            discExpiryDate = v.discExpiryDate,
            discNumber = v.discNumber,
            primaryVehicle = v.primaryVehicle,
            plateHistory = v.plateHistory,
            notes = v.notes
        )
    }
}
