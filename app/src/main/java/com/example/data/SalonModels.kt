package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAP_ADMIN_EMAIL = "rajt76212@gmail.com"
const val SALON_CONFIG_DOC_ID = "main"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class UserRole(val key: String, val labelEn: String, val labelNe: String) {
    CUSTOMER("customer", "Customer", "ग्राहक"),
    STYLIST("stylist", "Assistant Hairstylist", "सहायक हेयरस्टाइलिस्ट"),
    BEAUTICIAN("beautician", "Assistant Beautician", "सहायक ब्युटिसियन"),
    MANAGER("manager", "Manager", "प्रबन्धक"),
    CEO("ceo", "CEO", "सीईओ"),
    ADMIN("admin", "Administrator / Owner", "प्रशासक / सञ्चालक");

    companion object {
        fun fromKey(raw: String?): UserRole = entries.firstOrNull { it.key == raw } ?: CUSTOMER
    }
}

enum class AccountStatus(val key: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    SUSPENDED("suspended");

    companion object {
        fun fromKey(raw: String?): AccountStatus = entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

enum class VipTier(val key: String, val minPoints: Long, val labelEn: String, val labelNe: String) {
    BRONZE("BRONZE", 0L, "Bronze", "ब्रोन्ज"),
    SILVER("SILVER", 250L, "Silver", "सिल्भर"),
    GOLD("GOLD", 600L, "Gold", "गोल्ड"),
    PLATINUM("PLATINUM", 1200L, "Platinum", "प्लाटिनम");

    companion object {
        fun fromKey(raw: String?): VipTier = entries.firstOrNull { it.key == raw } ?: BRONZE
        fun forPoints(points: Long): VipTier = when {
            points >= PLATINUM.minPoints -> PLATINUM
            points >= GOLD.minPoints -> GOLD
            points >= SILVER.minPoints -> SILVER
            else -> BRONZE
        }
    }
}

enum class AppointmentStatus(val key: String, val labelEn: String, val labelNe: String) {
    PENDING("pending", "Pending", "विचाराधीन"),
    CONFIRMED("confirmed", "Confirmed", "निश्चित"),
    COMPLETED("completed", "Completed", "सम्पन्न"),
    CANCELLED("cancelled", "Cancelled", "रद्द"),
    RESCHEDULED("rescheduled", "Rescheduled", "पुनर्निर्धारित");

    companion object {
        fun fromKey(raw: String?): AppointmentStatus = entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

enum class ServiceCategory(val key: String, val labelEn: String, val labelNe: String) {
    HAIR("hair", "Hair", "कपाल"),
    BEARD("beard", "Beard", "दाह्री"),
    SKIN("skin", "Skin & Facial", "छाला र फेसियल"),
    BRIDAL("bridal", "Bridal & Glam", "दुलही र मेकअप"),
    NAILS("nails", "Nails", "नङ"),
    SPA("spa", "Spa & Care", "स्पा र हेरचाह");

    companion object {
        fun fromKey(raw: String?): ServiceCategory = entries.firstOrNull { it.key == raw } ?: HAIR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val birthDate: String = "",
    val role: String = UserRole.CUSTOMER.key,
    val status: String = AccountStatus.PENDING.key,
    val staffId: String = "",
    val membershipId: String = "",
    val loyaltyPoints: Long = 0L,
    val totalVisits: Long = 0L,
    val vipTier: String = VipTier.BRONZE.key,
    val preferredLanguage: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: UserRole get() = UserRole.fromKey(role)
    val statusEnum: AccountStatus get() = AccountStatus.fromKey(status)
    val tierEnum: VipTier get() = VipTier.fromKey(vipTier)
    val isAdmin: Boolean get() = roleEnum == UserRole.ADMIN && statusEnum == AccountStatus.APPROVED
    val isManagement: Boolean get() = roleEnum in setOf(UserRole.ADMIN, UserRole.CEO, UserRole.MANAGER) && statusEnum == AccountStatus.APPROVED
    val isStaff: Boolean get() = roleEnum in setOf(UserRole.ADMIN, UserRole.CEO, UserRole.MANAGER, UserRole.STYLIST, UserRole.BEAUTICIAN) && statusEnum == AccountStatus.APPROVED
}

@Keep
@IgnoreExtraProperties
data class SalonConfig(
    @DocumentId val id: String = "",
    val salonName: String = "POLITE UNISEX SALON",
    val tagline: String = "Your Style, Our Priority",
    val ownerPhone: String = "",
    val whatsappNumber: String = "",
    val address: String = "Kathmandu, Nepal",
    val timeZone: String = "Asia/Kathmandu",
    val openHours: String = "08:00 AM – 08:30 PM",
    val visitsForFreeHaircut: Long = 8L,
    val pointsPerVisit: Long = 50L,
    val birthdayBonusPoints: Long = 100L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SalonService(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameNe: String = "",
    val category: String = ServiceCategory.HAIR.key,
    val priceNpr: Long = 0L,
    val durationMinutes: Long = 30L,
    val descriptionEn: String = "",
    val descriptionNe: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val name: String = "",
    val roleTitleEn: String = "",
    val roleTitleNe: String = "",
    val roleKey: String = UserRole.STYLIST.key,
    val specialty: String = "",
    val workDays: String = "Sun – Fri",
    val workHours: String = "09:00 AM – 07:00 PM",
    val bookable: Boolean = true,
    val rating: Double = 5.0,
    val completedCount: Long = 0L,
    val linkedUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val priceNpr: Long = 0L,
    val discountNpr: Long = 0L,
    val finalPriceNpr: Long = 0L,
    val durationMinutes: Long = 30L,
    val staffId: String = "",
    val staffName: String = "",
    val dateKey: String = "",
    val timeSlot: String = "",
    val slotLockKey: String = "",
    val status: String = AppointmentStatus.PENDING.key,
    val voucherCode: String = "",
    val notes: String = "",
    val rating: Long = 0L,
    val feedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: AppointmentStatus get() = AppointmentStatus.fromKey(status)
}

@Keep
@IgnoreExtraProperties
data class SlotLock(
    @DocumentId val id: String = "",
    val appointmentId: String = "",
    val staffId: String = "",
    val dateKey: String = "",
    val timeSlot: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoyaltyEvent(
    @DocumentId val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val eventType: String = "visit",
    val pointsDelta: Long = 0L,
    val description: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Voucher(
    @DocumentId val id: String = "",
    val code: String = "",
    val titleEn: String = "",
    val titleNe: String = "",
    val description: String = "",
    val discountPercent: Long = 10L,
    val startDate: String = "",
    val expiryDate: String = "",
    val maxQuantity: Long = 50L,
    val redeemedCount: Long = 0L,
    val offerType: String = "monthly",
    val targetCustomerUid: String = "ALL",
    val visibility: String = "public",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinanceTransaction(
    @DocumentId val id: String = "",
    val entryType: String = "income",
    val category: String = "",
    val title: String = "",
    val amountNpr: Long = 0L,
    val dateKey: String = "",
    val monthKey: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val serviceName: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val paymentMethod: String = "cash",
    val recordedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val dateKey: String = "",
    val status: String = "present",
    val checkInTime: String = "",
    val notes: String = "",
    val recordedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val body: String = "",
    val notifType: String = "system",
    val read: Boolean = false,
    val relatedId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
