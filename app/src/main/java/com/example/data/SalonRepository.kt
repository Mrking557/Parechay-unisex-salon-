package com.example.data

import com.example.util.buildSlotLockKey
import com.example.util.currentMonthKey
import com.example.util.generateMembershipId
import com.example.util.todayDateKey
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SalonRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val ex = fsError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- Real-time Streams ---

    fun observeMyProfile(uid: String): Flow<UserProfile?> =
        db.collection("user_profiles").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                else null
            }
            .logAndRethrow(uid, OperationType.GET, "user_profiles/$uid")

    fun observeAllProfiles(uid: String): Flow<List<UserProfile>> =
        db.collection("user_profiles")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.status == AccountStatus.PENDING.key }
            }
            .logAndRethrow(uid, OperationType.LIST, "user_profiles")

    fun observeSalonConfig(uid: String): Flow<SalonConfig> =
        db.collection("salon_config").document(SALON_CONFIG_DOC_ID)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(SalonConfig::class.java, ServerTimestampBehavior.ESTIMATE) ?: SalonConfig()
                } else SalonConfig()
            }
            .logAndRethrow(uid, OperationType.GET, "salon_config/$SALON_CONFIG_DOC_ID")

    fun observeServices(uid: String): Flow<List<SalonService>> =
        db.collection("services")
            .snapshots()
            .map { snap ->
                snap.toObjects(SalonService::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.category }, { it.priceNpr }))
            }
            .logAndRethrow(uid, OperationType.LIST, "services")

    fun observeStaff(uid: String): Flow<List<StaffMember>> =
        db.collection("staff_members")
            .snapshots()
            .map { snap ->
                snap.toObjects(StaffMember::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { member ->
                        when (member.roleKey) {
                            UserRole.ADMIN.key -> 0
                            UserRole.CEO.key -> 1
                            UserRole.MANAGER.key -> 2
                            UserRole.STYLIST.key -> 3
                            else -> 4
                        }
                    }
            }
            .logAndRethrow(uid, OperationType.LIST, "staff_members")

    fun observeMyAppointments(uid: String): Flow<List<Appointment>> =
        db.collection("appointments")
            .whereEqualTo("customerUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(Appointment::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<Appointment> { it.dateKey }.thenByDescending { it.timeSlot })
            }
            .logAndRethrow(uid, OperationType.LIST, "appointments")

    fun observeAllAppointments(uid: String): Flow<List<Appointment>> =
        db.collection("appointments")
            .snapshots()
            .map { snap ->
                snap.toObjects(Appointment::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<Appointment> { it.dateKey }.thenBy { it.timeSlot })
            }
            .logAndRethrow(uid, OperationType.LIST, "appointments")

    fun observeSlotLocksForDate(uid: String, dateKey: String): Flow<List<SlotLock>> =
        db.collection("slot_locks")
            .whereEqualTo("dateKey", dateKey)
            .snapshots()
            .map { snap -> snap.toObjects(SlotLock::class.java, ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(uid, OperationType.LIST, "slot_locks")

    fun observeMyLoyaltyEvents(uid: String): Flow<List<LoyaltyEvent>> =
        db.collection("loyalty_events")
            .whereEqualTo("customerUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(LoyaltyEvent::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(uid, OperationType.LIST, "loyalty_events")

    fun observeCustomerVouchers(uid: String): Flow<List<Voucher>> {
        val publicFlow = db.collection("vouchers")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { it.toObjects(Voucher::class.java, ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(uid, OperationType.LIST, "vouchers")
        val personalFlow = db.collection("vouchers")
            .whereEqualTo("targetCustomerUid", uid)
            .snapshots()
            .map { it.toObjects(Voucher::class.java, ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(uid, OperationType.LIST, "vouchers")
        return combine(publicFlow, personalFlow) { pub, pers ->
            (pub + pers).distinctBy { it.id }.sortedByDescending { it.discountPercent }
        }
    }

    fun observeAllVouchers(uid: String): Flow<List<Voucher>> =
        db.collection("vouchers")
            .snapshots()
            .map { snap ->
                snap.toObjects(Voucher::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.active }
            }
            .logAndRethrow(uid, OperationType.LIST, "vouchers")

    fun observeTransactions(uid: String): Flow<List<FinanceTransaction>> =
        db.collection("transactions")
            .snapshots()
            .map { snap ->
                snap.toObjects(FinanceTransaction::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }
            .logAndRethrow(uid, OperationType.LIST, "transactions")

    fun observeAttendance(uid: String): Flow<List<AttendanceRecord>> =
        db.collection("attendance")
            .snapshots()
            .map { snap ->
                snap.toObjects(AttendanceRecord::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }
            .logAndRethrow(uid, OperationType.LIST, "attendance")

    fun observeNotifications(uid: String, includeAdmin: Boolean): Flow<List<AppNotification>> {
        val mineFlow = db.collection("notifications")
            .whereEqualTo("recipientUid", uid)
            .snapshots()
            .map { it.toObjects(AppNotification::class.java, ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(uid, OperationType.LIST, "notifications")
        val allFlow = db.collection("notifications")
            .whereEqualTo("recipientUid", "ALL")
            .snapshots()
            .map { it.toObjects(AppNotification::class.java, ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(uid, OperationType.LIST, "notifications")
        return if (includeAdmin) {
            val adminFlow = db.collection("notifications")
                .whereEqualTo("recipientUid", "ADMIN")
                .snapshots()
                .map { it.toObjects(AppNotification::class.java, ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "notifications")
            combine(mineFlow, allFlow, adminFlow) { a, b, c ->
                (a + b + c).distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        } else {
            combine(mineFlow, allFlow) { a, b ->
                (a + b).distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        }
    }

    // --- Mutations ---

    suspend fun createInitialProfile(
        fullName: String,
        phone: String,
        birthDate: String,
        preferredLanguage: String,
        photoUrl: String
    ): Result<Unit> {
        val path = "user_profiles"
        return try {
            val user = auth.currentUser ?: error("Not signed in with Google.")
            val uid = user.uid
            val email = user.email?.trim().orEmpty().ifBlank { "member@politesalon.local" }
            val isBootstrap = email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
            val cleanName = fullName.trim()
            val cleanPhone = phone.trim()
            require(cleanName.length >= 2) { "Full name must be at least 2 characters." }
            require(cleanPhone.length in 7..24) { "Please enter a valid mobile number." }

            val role = if (isBootstrap) UserRole.ADMIN.key else UserRole.CUSTOMER.key
            val status = if (isBootstrap) AccountStatus.APPROVED.key else AccountStatus.PENDING.key

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName.take(100),
                "phone" to cleanPhone.take(24),
                "email" to email.take(160),
                "role" to role,
                "status" to status,
                "membershipId" to generateMembershipId(uid),
                "loyaltyPoints" to 0L,
                "totalVisits" to 0L,
                "vipTier" to VipTier.BRONZE.key,
                "preferredLanguage" to if (preferredLanguage == "ne") "ne" else "en",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (birthDate.isNotBlank()) payload["birthDate"] = birthDate.trim().take(20)
            if (photoUrl.isNotBlank()) payload["photoUrl"] = photoUrl.trim().take(1000)

            val batch = db.batch()
            batch.set(db.collection("user_profiles").document(uid), payload)

            if (!isBootstrap) {
                val notifRef = db.collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientUid" to "ADMIN",
                        "title" to "New Customer Approval Request",
                        "body" to "$cleanName ($cleanPhone) requested access to Polite Unisex Salon.",
                        "notifType" to "approval_request",
                        "read" to false,
                        "relatedId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(
        fullName: String,
        phone: String,
        birthDate: String,
        preferredLanguage: String,
        photoUrl: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauth"
        return try {
            val activeUid = requireUserId()
            val payload = mutableMapOf<String, Any>(
                "fullName" to fullName.trim().take(100),
                "phone" to phone.trim().take(24),
                "preferredLanguage" to if (preferredLanguage == "ne") "ne" else "en",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (birthDate.isNotBlank()) payload["birthDate"] = birthDate.trim().take(20)
            if (!photoUrl.isNullOrBlank()) payload["photoUrl"] = photoUrl.trim().take(1000)
            db.collection("user_profiles").document(activeUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun seedDefaultSalonData(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            val configRef = db.collection("salon_config").document(SALON_CONFIG_DOC_ID)
            batch.set(
                configRef,
                mapOf(
                    "salonName" to "POLITE UNISEX SALON",
                    "tagline" to "Your Style, Our Priority",
                    "ownerPhone" to "",
                    "whatsappNumber" to "",
                    "address" to "Kathmandu, Nepal",
                    "timeZone" to "Asia/Kathmandu",
                    "openHours" to "08:00 AM – 08:30 PM",
                    "visitsForFreeHaircut" to 8L,
                    "pointsPerVisit" to 50L,
                    "birthdayBonusPoints" to 100L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            SalonSeedData.defaultStaff.forEach { (id, s) ->
                val map = mapOf(
                    "name" to s.name,
                    "roleTitleEn" to s.roleTitleEn,
                    "roleTitleNe" to s.roleTitleNe,
                    "roleKey" to s.roleKey,
                    "specialty" to s.specialty,
                    "workDays" to s.workDays,
                    "workHours" to s.workHours,
                    "bookable" to s.bookable,
                    "rating" to s.rating,
                    "completedCount" to s.completedCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(db.collection("staff_members").document(id), map)
            }
            SalonSeedData.defaultServices.forEach { (id, svc) ->
                val map = mapOf(
                    "nameEn" to svc.nameEn,
                    "nameNe" to svc.nameNe,
                    "category" to svc.category,
                    "priceNpr" to svc.priceNpr,
                    "durationMinutes" to svc.durationMinutes,
                    "descriptionEn" to svc.descriptionEn,
                    "descriptionNe" to svc.descriptionNe,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(db.collection("services").document(id), map)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_salon")
            Result.failure(e)
        }
    }

    suspend fun saveSalonConfig(config: SalonConfig): Result<Unit> {
        return try {
            requireUserId()
            db.collection("salon_config").document(SALON_CONFIG_DOC_ID).set(
                mapOf(
                    "salonName" to config.salonName.trim().ifBlank { "POLITE UNISEX SALON" }.take(100),
                    "tagline" to config.tagline.trim().take(160),
                    "ownerPhone" to config.ownerPhone.trim().take(30),
                    "whatsappNumber" to config.whatsappNumber.trim().take(30),
                    "address" to config.address.trim().take(200),
                    "timeZone" to "Asia/Kathmandu",
                    "openHours" to config.openHours.trim().take(100),
                    "visitsForFreeHaircut" to config.visitsForFreeHaircut.coerceIn(1L, 100L),
                    "pointsPerVisit" to config.pointsPerVisit.coerceIn(1L, 10000L),
                    "birthdayBonusPoints" to config.birthdayBonusPoints.coerceIn(0L, 50000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "salon_config/$SALON_CONFIG_DOC_ID")
            Result.failure(e)
        }
    }

    suspend fun createAppointmentAtomic(
        profile: UserProfile,
        service: SalonService,
        staff: StaffMember,
        dateKey: String,
        timeSlot: String,
        voucher: Voucher?,
        notes: String
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val lockKey = buildSlotLockKey(staff.id, dateKey, timeSlot)
            val lockRef = db.collection("slot_locks").document(lockKey)
            val apptRef = db.collection("appointments").document()
            val discountNpr = if (voucher != null && voucher.active) {
                (service.priceNpr * voucher.discountPercent) / 100L
            } else 0L
            val finalPriceNpr = (service.priceNpr - discountNpr).coerceAtLeast(0L)

            db.runTransaction { tx ->
                val existingLock = tx.get(lockRef)
                if (existingLock.exists()) {
                    throw FirebaseFirestoreException(
                        "This slot was just reserved. Please pick another time.",
                        FirebaseFirestoreException.Code.ALREADY_EXISTS
                    )
                }
                val apptData = mutableMapOf<String, Any>(
                    "customerUid" to uid,
                    "customerName" to profile.fullName.take(100),
                    "customerPhone" to profile.phone.take(30),
                    "serviceId" to service.id,
                    "serviceName" to service.nameEn.take(120),
                    "priceNpr" to service.priceNpr,
                    "discountNpr" to discountNpr,
                    "finalPriceNpr" to finalPriceNpr,
                    "durationMinutes" to service.durationMinutes,
                    "staffId" to staff.id,
                    "staffName" to staff.name.take(100),
                    "dateKey" to dateKey,
                    "timeSlot" to timeSlot,
                    "slotLockKey" to lockKey,
                    "status" to AppointmentStatus.PENDING.key,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (voucher != null && voucher.code.isNotBlank()) {
                    apptData["voucherCode"] = voucher.code.take(40)
                }
                if (notes.isNotBlank()) {
                    apptData["notes"] = notes.trim().take(500)
                }
                tx.set(apptRef, apptData)
                tx.set(
                    lockRef,
                    mapOf(
                        "appointmentId" to apptRef.id,
                        "staffId" to staff.id,
                        "dateKey" to dateKey,
                        "timeSlot" to timeSlot,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (voucher != null && voucher.id.isNotBlank()) {
                    val vRef = db.collection("vouchers").document(voucher.id)
                    tx.update(
                        vRef,
                        mapOf(
                            "redeemedCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val adminNotifRef = db.collection("notifications").document()
                tx.set(
                    adminNotifRef,
                    mapOf(
                        "recipientUid" to "ADMIN",
                        "title" to "New Booking: ${service.nameEn}",
                        "body" to "${profile.fullName} booked ${staff.name} on $dateKey at $timeSlot (NPR $finalPriceNpr).",
                        "notifType" to "booking",
                        "read" to false,
                        "relatedId" to apptRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(apptRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "appointments")
            Result.failure(e)
        }
    }

    suspend fun cancelAppointment(appointment: Appointment): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("appointments").document(appointment.id),
                mapOf(
                    "status" to AppointmentStatus.CANCELLED.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (appointment.slotLockKey.isNotBlank()) {
                batch.delete(db.collection("slot_locks").document(appointment.slotLockKey))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "appointments/${appointment.id}")
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(
        appointment: Appointment,
        newStatus: AppointmentStatus,
        isAdminOrManager: Boolean,
        isAdmin: Boolean,
        pointsPerVisit: Long
    ): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("appointments").document(appointment.id),
                mapOf(
                    "status" to newStatus.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (newStatus == AppointmentStatus.CANCELLED && appointment.slotLockKey.isNotBlank()) {
                batch.delete(db.collection("slot_locks").document(appointment.slotLockKey))
            }
            if (newStatus == AppointmentStatus.COMPLETED && isAdminOrManager) {
                val txRef = db.collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "entryType" to "income",
                        "category" to "Salon Service",
                        "title" to "${appointment.serviceName} - ${appointment.customerName}".take(140),
                        "amountNpr" to appointment.finalPriceNpr.coerceAtLeast(1L),
                        "dateKey" to todayDateKey(),
                        "monthKey" to currentMonthKey(),
                        "staffId" to appointment.staffId,
                        "staffName" to appointment.staffName,
                        "serviceName" to appointment.serviceName,
                        "customerUid" to appointment.customerUid,
                        "customerName" to appointment.customerName,
                        "paymentMethod" to "cash",
                        "recordedBy" to actorUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val loyaltyRef = db.collection("loyalty_events").document()
                batch.set(
                    loyaltyRef,
                    mapOf(
                        "customerUid" to appointment.customerUid,
                        "customerName" to appointment.customerName,
                        "eventType" to "visit",
                        "pointsDelta" to pointsPerVisit,
                        "description" to "Completed ${appointment.serviceName} visit",
                        "createdBy" to actorUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (isAdmin) {
                    val userSnap = db.collection("user_profiles").document(appointment.customerUid).get().await()
                    val currentPts = userSnap.getLong("loyaltyPoints") ?: 0L
                    val newPts = currentPts + pointsPerVisit
                    batch.update(
                        db.collection("user_profiles").document(appointment.customerUid),
                        mapOf(
                            "loyaltyPoints" to newPts,
                            "totalVisits" to FieldValue.increment(1L),
                            "vipTier" to VipTier.forPoints(newPts).key,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (isAdminOrManager) {
                val notifRef = db.collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientUid" to appointment.customerUid,
                        "title" to "Appointment ${newStatus.labelEn}",
                        "body" to "${appointment.serviceName} with ${appointment.staffName} on ${appointment.dateKey} (${appointment.timeSlot}).",
                        "notifType" to "booking",
                        "read" to false,
                        "relatedId" to appointment.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "appointments/${appointment.id}")
            Result.failure(e)
        }
    }

    suspend fun submitFeedback(appointmentId: String, rating: Int, feedback: String): Result<Unit> {
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "rating" to rating.coerceIn(1, 5).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (feedback.isNotBlank()) payload["feedback"] = feedback.trim().take(500)
            db.collection("appointments").document(appointmentId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "appointments/$appointmentId")
            Result.failure(e)
        }
    }

    suspend fun updateCustomerStatus(target: UserProfile, status: AccountStatus): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("user_profiles").document(target.userId),
                mapOf(
                    "status" to status.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val msg = when (status) {
                AccountStatus.APPROVED -> "Your account has been approved! You can now book appointments."
                AccountStatus.REJECTED -> "Your registration was declined. Contact the salon for details."
                AccountStatus.SUSPENDED -> "Your account has been temporarily suspended."
                AccountStatus.PENDING -> "Your account is pending review."
            }
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "recipientUid" to target.userId,
                    "title" to "Account ${status.key.replaceFirstChar { it.uppercase() }}",
                    "body" to msg,
                    "notifType" to "system",
                    "read" to false,
                    "relatedId" to target.userId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_profiles/${target.userId}")
            Result.failure(e)
        }
    }

    suspend fun assignUserRole(targetUid: String, role: UserRole, staffId: String): Result<Unit> {
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "role" to role.key,
                "status" to AccountStatus.APPROVED.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (staffId.isNotBlank()) payload["staffId"] = staffId
            db.collection("user_profiles").document(targetUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun removeUserAccount(targetUid: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("user_profiles").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "user_profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adjustLoyaltyPoints(
        target: UserProfile,
        delta: Long,
        eventType: String,
        description: String
    ): Result<Unit> {
        return try {
            val adminUid = requireUserId()
            val newPoints = (target.loyaltyPoints + delta).coerceAtLeast(0L)
            val newTier = VipTier.forPoints(newPoints).key
            val batch = db.batch()
            batch.update(
                db.collection("user_profiles").document(target.userId),
                mapOf(
                    "loyaltyPoints" to newPoints,
                    "vipTier" to newTier,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("loyalty_events").document(),
                mapOf(
                    "customerUid" to target.userId,
                    "customerName" to target.fullName.take(100),
                    "eventType" to eventType,
                    "pointsDelta" to delta,
                    "description" to description.take(300),
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "recipientUid" to target.userId,
                    "title" to "Loyalty Update (${if (delta >= 0) "+$delta" else "$delta"} pts)",
                    "body" to description.take(300),
                    "notifType" to "loyalty",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "loyalty_events")
            Result.failure(e)
        }
    }

    suspend fun createVoucher(
        code: String,
        titleEn: String,
        titleNe: String,
        description: String,
        discountPercent: Long,
        startDate: String,
        expiryDate: String,
        maxQuantity: Long,
        offerType: String,
        broadcastPromo: Boolean
    ): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            val ref = db.collection("vouchers").document()
            batch.set(
                ref,
                mapOf(
                    "code" to code.trim().uppercase().take(32),
                    "titleEn" to titleEn.trim().take(100),
                    "titleNe" to titleNe.trim().ifBlank { titleEn.trim() }.take(120),
                    "description" to description.trim().take(400),
                    "discountPercent" to discountPercent.coerceIn(1L, 100L),
                    "startDate" to startDate,
                    "expiryDate" to expiryDate,
                    "maxQuantity" to maxQuantity.coerceIn(1L, 100000L),
                    "redeemedCount" to 0L,
                    "offerType" to offerType,
                    "targetCustomerUid" to "ALL",
                    "visibility" to "public",
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (broadcastPromo) {
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "recipientUid" to "ALL",
                        "title" to "${discountPercent}% OFF • $titleEn".take(120),
                        "body" to "Use code ${code.uppercase()} before $expiryDate. $description".take(600),
                        "notifType" to "promo",
                        "read" to false,
                        "relatedId" to ref.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "vouchers")
            Result.failure(e)
        }
    }

    suspend fun toggleVoucherActive(voucher: Voucher): Result<Unit> {
        return try {
            requireUserId()
            db.collection("vouchers").document(voucher.id).update(
                mapOf(
                    "active" to !voucher.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "vouchers/${voucher.id}")
            Result.failure(e)
        }
    }

    suspend fun saveService(service: SalonService, isNew: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val ref = if (isNew || service.id.isBlank()) {
                db.collection("services").document()
            } else {
                db.collection("services").document(service.id)
            }
            val map = mutableMapOf<String, Any>(
                "nameEn" to service.nameEn.trim().take(100),
                "nameNe" to service.nameNe.trim().ifBlank { service.nameEn.trim() }.take(120),
                "category" to service.category,
                "priceNpr" to service.priceNpr.coerceIn(0L, 500000L),
                "durationMinutes" to service.durationMinutes.coerceIn(5L, 600L),
                "descriptionEn" to service.descriptionEn.trim().take(500),
                "descriptionNe" to service.descriptionNe.trim().take(500),
                "active" to service.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isNew || service.id.isBlank()) {
                map["createdAt"] = FieldValue.serverTimestamp()
                ref.set(map).await()
            } else {
                ref.update(map).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "services")
            Result.failure(e)
        }
    }

    suspend fun addTransaction(
        entryType: String,
        category: String,
        title: String,
        amountNpr: Long,
        paymentMethod: String,
        staffName: String = ""
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any>(
                "entryType" to entryType,
                "category" to category.trim().ifBlank { "General" }.take(60),
                "title" to title.trim().take(140),
                "amountNpr" to amountNpr.coerceIn(1L, 100000000L),
                "dateKey" to todayDateKey(),
                "monthKey" to currentMonthKey(),
                "paymentMethod" to paymentMethod,
                "recordedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (staffName.isNotBlank()) payload["staffName"] = staffName.take(100)
            db.collection("transactions").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "transactions")
            Result.failure(e)
        }
    }

    suspend fun markAttendance(
        staff: StaffMember,
        dateKey: String,
        status: String,
        checkInTime: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docId = "${staff.id}_$dateKey".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val ref = db.collection("attendance").document(docId)
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "staffId" to staff.id,
                "staffName" to staff.name.take(100),
                "dateKey" to dateKey,
                "status" to status,
                "recordedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (checkInTime.isNotBlank()) payload["checkInTime"] = checkInTime.take(20)
            if (!exists) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            } else {
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "attendance")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId).update(
                mapOf("read" to true)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
            Result.failure(e)
        }
    }
}
