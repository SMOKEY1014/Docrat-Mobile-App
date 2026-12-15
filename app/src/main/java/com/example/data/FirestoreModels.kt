package com.example.data

import com.google.firebase.firestore.DocumentSnapshot
import com.squareup.moshi.JsonClass

data class GroupSettings(
    val groupName: String = "Newcastle Volkswagen Motor Group",
    val fspNumber: String = "",
    val vwRoadsideTollFree: String = "0860 100 007",
    val vwRoadsideCrossBorder: String = "+27 11 996 0000",
    val groupLogoSrc: String = "",
    val emblemLogoSrc: String = "",
    val defaultBranchId: String = "",
    val testDriveHoursSummary: String = "Mon–Fri 08:00–17:00 | Sat 08:00–12:30",
    val licenceScannerEnabled: Boolean = true
)

data class Dealership(
    val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val city: String = "",
    val province: String = "",
    val physicalAddress: String = "",
    val salesHours: String = "",
    val serviceHours: String = "",
    val receptionNumber: String = "",
    val whatsappNumber: String = "",
    val roadsideAssist: String = "",
    val domain: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val archived: Boolean = false
) {
    val displayTitle: String
        get() = shortName.ifBlank { name }
}

data class Vehicle(
    val id: String = "",
    val title: String = "",
    val make: String = "Volkswagen",
    val model: String = "",
    val year: Int = 2025,
    val price: Double = 0.0,
    val priceFormatted: String = "",
    val monthlyFrom: String = "",
    val mileage: Int = 0,
    val transmission: String = "",
    val fuelType: String = "",
    val category: String = "",
    val bodyStyle: String = "",
    val powerKw: String = "",
    val fuelEconomy: String = "",
    val colour: String = "",
    val images: List<String> = emptyList(),
    val homeDealershipId: String = ""
) {
    val displayPrice: String
        get() = priceFormatted.ifBlank { AppConfig.formatZar(price) }

    val primaryImage: String
        get() = images.firstOrNull().orEmpty()
}

data class Promotion(
    val id: String = "",
    val title: String = "",
    val type: String = "special",
    val scope: String = "MASTER",
    val dealershipId: String = "",
    val validUntil: String = "",
    val imageUrl: String = "",
    val mediaType: String = "image",
    val offerPrice: String = "",
    val monthlyFrom: String = "",
    val eventTime: String = "",
    val location: String = "",
    val description: String = ""
)

data class NewsArticle(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val publishedDate: String = "",
    val readTime: String = "",
    val excerpt: String = "",
    val bodyText: String = "",
    val featured: Boolean = false,
    val imageSrc: String = ""
)

data class CareerJob(
    val id: String = "",
    val title: String = "",
    val department: String = "",
    val dealershipId: String = "",
    val locationLabel: String = "",
    val employmentType: String = "",
    val closingDate: String = "",
    val summary: String = "",
    val responsibilities: List<String> = emptyList(),
    val requirements: List<String> = emptyList(),
    val applicationMode: String = "internal",
    val externalApplyUrl: String = "",
    val requiresLicence: Boolean = false,
    val licenceDescription: String = ""
)

@JsonClass(generateAdapter = true)
data class NotifyLeadRequest(
    val leadId: String,
    val leadType: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val subject: String,
    val details: String,
    val submittedAtDealershipId: String,
    val homeDealershipId: String?
)

@JsonClass(generateAdapter = true)
data class LicenceDiscResult(
    val isValidLicenceDisc: Boolean = false,
    val vin: String = "",
    val engineNumber: String = "",
    val registrationNumber: String = "",
    val make: String = "",
    val model: String = "",
    val year: String = "",
    val colour: String = "",
    val discNumber: String = "",
    val expiryDate: String = "",
    val confidenceNote: String = ""
)

@JsonClass(generateAdapter = true)
data class CareerDocRef(
    val url: String = "",
    val fileName: String = "",
    val mimeType: String = "",
    val sizeBytes: Long = 0L
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "url" to url,
        "fileName" to fileName,
        "mimeType" to mimeType,
        "sizeBytes" to sizeBytes
    )
}

object LeadTypes {
    const val TEST_DRIVE = "test-drive"
    const val SERVICE = "service"
    const val PARTS = "parts"
    const val SPOTTER = "spotter"
    const val FINANCE = "finance"
    const val VEHICLE_INQUIRY = "vehicle-inquiry"
    const val CONTACT = "contact"
    const val EVENT_RSVP = "event-rsvp"
    const val COMPETITION_ENTRY = "competition-entry"

    val allowed = setOf(
        TEST_DRIVE,
        SERVICE,
        PARTS,
        SPOTTER,
        FINANCE,
        VEHICLE_INQUIRY,
        CONTACT,
        EVENT_RSVP,
        COMPETITION_ENTRY
    )
}

object FirestoreMappers {
    private fun DocumentSnapshot.str(key: String, default: String = ""): String {
        return getString(key)?.trim() ?: default
    }

    private fun DocumentSnapshot.numDouble(key: String): Double? {
        val raw = get(key) ?: return null
        return when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.replace(",", "").replace("R", "", ignoreCase = true).trim().toDoubleOrNull()
            else -> null
        }
    }

    private fun DocumentSnapshot.numInt(key: String, default: Int = 0): Int {
        val raw = get(key) ?: return default
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.filter { it.isDigit() }.toIntOrNull() ?: default
            else -> default
        }
    }

    private fun DocumentSnapshot.strAny(key: String): String {
        val raw = get(key) ?: return ""
        return when (raw) {
            is String -> raw.trim()
            is Number -> raw.toString()
            else -> raw.toString()
        }
    }

    private fun DocumentSnapshot.stringList(key: String): List<String> {
        val raw = get(key) ?: return emptyList()
        return when (raw) {
            is List<*> -> raw.mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotEmpty() } }
            is String -> raw.lines().map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotEmpty() }
            else -> emptyList()
        }
    }

    fun toGroupSettings(doc: DocumentSnapshot): GroupSettings {
        return GroupSettings(
            groupName = doc.str("groupName", "Newcastle Volkswagen Motor Group"),
            fspNumber = doc.str("fspNumber"),
            vwRoadsideTollFree = doc.str("vwRoadsideTollFree", "0860 100 007"),
            vwRoadsideCrossBorder = doc.str("vwRoadsideCrossBorder", "+27 11 996 0000"),
            groupLogoSrc = AppConfig.normalizeMediaUrl(doc.str("groupLogoSrc")),
            emblemLogoSrc = AppConfig.normalizeMediaUrl(doc.str("emblemLogoSrc")),
            defaultBranchId = doc.str("defaultBranchId"),
            testDriveHoursSummary = doc.str("testDriveHoursSummary", "Mon–Fri 08:00–17:00 | Sat 08:00–12:30"),
            licenceScannerEnabled = doc.getBoolean("licenceScannerEnabled") ?: true
        )
    }

    fun toDealership(doc: DocumentSnapshot): Dealership {
        return Dealership(
            id = doc.str("id").ifBlank { doc.id },
            name = doc.str("name"),
            shortName = doc.str("shortName"),
            city = doc.str("city"),
            province = doc.str("province"),
            physicalAddress = doc.str("physicalAddress"),
            salesHours = doc.str("salesHours"),
            serviceHours = doc.str("serviceHours"),
            receptionNumber = doc.str("receptionNumber"),
            whatsappNumber = doc.str("whatsappNumber"),
            roadsideAssist = doc.str("roadsideAssist"),
            domain = doc.str("domain"),
            latitude = doc.numDouble("latitude"),
            longitude = doc.numDouble("longitude"),
            archived = doc.getBoolean("archived") ?: false
        )
    }

    fun toVehicle(doc: DocumentSnapshot): Vehicle {
        val rawImages = doc.stringList("images").map { AppConfig.normalizeMediaUrl(it) }.filter { it.isNotEmpty() }
        val price = doc.numDouble("price") ?: 0.0
        val monthlyRaw = doc.get("monthlyFrom")
        val monthlyFormatted = when (monthlyRaw) {
            is Number -> "${AppConfig.formatZar(monthlyRaw.toDouble())} p/m"
            is String -> monthlyRaw.trim()
            else -> ""
        }
        return Vehicle(
            id = doc.str("id").ifBlank { doc.id },
            title = doc.str("title"),
            make = doc.str("make", "Volkswagen"),
            model = doc.str("model"),
            year = doc.numInt("year", 2025),
            price = price,
            priceFormatted = doc.str("priceFormatted"),
            monthlyFrom = monthlyFormatted,
            mileage = doc.numInt("mileage", 0),
            transmission = doc.str("transmission"),
            fuelType = doc.str("fuelType"),
            category = doc.str("category"),
            bodyStyle = doc.str("bodyStyle"),
            powerKw = doc.strAny("powerKw"),
            fuelEconomy = doc.strAny("fuelEconomy"),
            colour = doc.str("colour"),
            images = rawImages,
            homeDealershipId = doc.str("homeDealershipId")
        )
    }

    fun toPromotion(doc: DocumentSnapshot): Promotion {
        return Promotion(
            id = doc.str("id").ifBlank { doc.id },
            title = doc.str("title"),
            type = doc.str("type", "special"),
            scope = doc.str("scope", "MASTER"),
            dealershipId = doc.str("dealershipId"),
            validUntil = doc.str("validUntil"),
            imageUrl = AppConfig.normalizeMediaUrl(doc.str("imageUrl")),
            mediaType = doc.str("mediaType", "image"),
            offerPrice = doc.strAny("offerPrice"),
            monthlyFrom = doc.strAny("monthlyFrom"),
            eventTime = doc.str("eventTime"),
            location = doc.str("location"),
            description = doc.str("description")
        )
    }

    fun toNewsArticle(doc: DocumentSnapshot): NewsArticle {
        return NewsArticle(
            id = doc.str("id").ifBlank { doc.id },
            title = doc.str("title"),
            category = doc.str("category"),
            publishedDate = doc.str("publishedDate"),
            readTime = doc.str("readTime"),
            excerpt = doc.str("excerpt"),
            bodyText = doc.str("bodyText"),
            featured = doc.getBoolean("featured") ?: false,
            imageSrc = AppConfig.normalizeMediaUrl(doc.str("imageSrc"))
        )
    }

    fun toCareerJob(doc: DocumentSnapshot): CareerJob {
        return CareerJob(
            id = doc.str("id").ifBlank { doc.id },
            title = doc.str("title"),
            department = doc.str("department"),
            dealershipId = doc.str("dealershipId"),
            locationLabel = doc.str("locationLabel"),
            employmentType = doc.str("employmentType"),
            closingDate = doc.str("closingDate"),
            summary = doc.str("summary"),
            responsibilities = doc.stringList("responsibilities"),
            requirements = doc.stringList("requirements"),
            applicationMode = doc.str("applicationMode", "internal"),
            externalApplyUrl = doc.str("externalApplyUrl"),
            requiresLicence = doc.getBoolean("requiresLicence") ?: false,
            licenceDescription = doc.str("licenceDescription")
        )
    }
}
