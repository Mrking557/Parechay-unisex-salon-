package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountStatus
import com.example.data.AppNotification
import com.example.data.Appointment
import com.example.data.AppointmentStatus
import com.example.data.AttendanceRecord
import com.example.data.FinanceTransaction
import com.example.data.LoyaltyEvent
import com.example.data.SalonConfig
import com.example.data.SalonRepository
import com.example.data.SalonService
import com.example.data.SlotLock
import com.example.data.StaffMember
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.Voucher
import com.example.data.toUserFriendlyFirestoreMessage
import com.example.util.todayDateKey
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SalonViewModel(
    private val repository: SalonRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error((fsError ?: error).toUserFriendlyFirestoreMessage()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedDateKey = MutableStateFlow(todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _isNepaliOverride = MutableStateFlow<Boolean?>(null)
    val isNepaliOverride: StateFlow<Boolean?> = _isNepaliOverride.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeMyProfile(currentUserId).asUiState()

    val configState: StateFlow<UiState<SalonConfig>> =
        repository.observeSalonConfig(currentUserId).asUiState()

    val servicesState: StateFlow<UiState<List<SalonService>>> =
        repository.observeServices(currentUserId).asUiState()

    val staffState: StateFlow<UiState<List<StaffMember>>> =
        repository.observeStaff(currentUserId).asUiState()

    val slotLocksState: StateFlow<UiState<List<SlotLock>>> =
        _selectedDateKey
            .flatMapLatest { dateKey -> repository.observeSlotLocksForDate(currentUserId, dateKey) }
            .asUiState()

    val appointmentsState: StateFlow<UiState<List<Appointment>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            when {
                p == null -> flowOf(emptyList())
                p.isStaff -> repository.observeAllAppointments(currentUserId)
                p.statusEnum == AccountStatus.APPROVED -> repository.observeMyAppointments(currentUserId)
                else -> flowOf(emptyList())
            }
        }.asUiState()

    val allProfilesState: StateFlow<UiState<List<UserProfile>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            if (p?.isManagement == true) repository.observeAllProfiles(currentUserId)
            else flowOf(emptyList())
        }.asUiState()

    val loyaltyEventsState: StateFlow<UiState<List<LoyaltyEvent>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            if (p != null && p.statusEnum == AccountStatus.APPROVED) {
                repository.observeMyLoyaltyEvents(currentUserId)
            } else flowOf(emptyList())
        }.asUiState()

    val vouchersState: StateFlow<UiState<List<Voucher>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            when {
                p == null -> flowOf(emptyList())
                p.isManagement -> repository.observeAllVouchers(currentUserId)
                p.statusEnum == AccountStatus.APPROVED -> repository.observeCustomerVouchers(currentUserId)
                else -> flowOf(emptyList())
            }
        }.asUiState()

    val transactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            if (p?.isManagement == true) repository.observeTransactions(currentUserId)
            else flowOf(emptyList())
        }.asUiState()

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            if (p?.isStaff == true) repository.observeAttendance(currentUserId)
            else flowOf(emptyList())
        }.asUiState()

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        profileState.flatMapLatest { pState ->
            val p = (pState as? UiState.Success)?.data
            if (p != null) repository.observeNotifications(currentUserId, p.isAdmin)
            else flowOf(emptyList())
        }.asUiState()

    fun setSelectedDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun clearMessage() {
        _feedbackMessage.value = null
    }

    fun toggleLanguage(currentProfile: UserProfile?) {
        val nextIsNe = !(_isNepaliOverride.value ?: (currentProfile?.preferredLanguage == "ne"))
        _isNepaliOverride.value = nextIsNe
        if (currentProfile != null) {
            viewModelScope.launch {
                repository.updateOwnProfile(
                    fullName = currentProfile.fullName,
                    phone = currentProfile.phone,
                    birthDate = currentProfile.birthDate,
                    preferredLanguage = if (nextIsNe) "ne" else "en"
                )
            }
        }
    }

    private fun runAction(successMessage: String? = null, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                if (successMessage != null) _feedbackMessage.value = successMessage
            }.onFailure { err ->
                _feedbackMessage.value = err.toUserFriendlyFirestoreMessage()
            }
        }
    }

    fun registerProfile(fullName: String, phone: String, birthDate: String, isNepali: Boolean, photoUrl: String) {
        runAction("Registration submitted for approval.") {
            repository.createInitialProfile(
                fullName = fullName,
                phone = phone,
                birthDate = birthDate,
                preferredLanguage = if (isNepali) "ne" else "en",
                photoUrl = photoUrl
            )
        }
    }

    fun updateProfile(fullName: String, phone: String, birthDate: String, isNepali: Boolean, photoUrl: String? = null) {
        runAction("Profile updated.") {
            repository.updateOwnProfile(fullName, phone, birthDate, if (isNepali) "ne" else "en", photoUrl)
        }
    }

    fun seedDefaultData() {
        runAction("Team & salon service menu initialized!") {
            repository.seedDefaultSalonData()
        }
    }

    fun saveSalonConfig(config: SalonConfig) {
        runAction("Salon settings saved to cloud.") {
            repository.saveSalonConfig(config)
        }
    }

    fun bookAppointment(
        profile: UserProfile,
        service: SalonService,
        staff: StaffMember,
        dateKey: String,
        timeSlot: String,
        voucher: Voucher?,
        notes: String,
        onBooked: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createAppointmentAtomic(profile, service, staff, dateKey, timeSlot, voucher, notes)
            _isBusy.value = false
            res.onSuccess {
                _feedbackMessage.value = "Appointment booked for $dateKey at $timeSlot!"
                onBooked()
            }.onFailure { err ->
                _feedbackMessage.value = err.toUserFriendlyFirestoreMessage()
            }
        }
    }

    fun cancelAppointment(appointment: Appointment) {
        runAction("Appointment cancelled and slot released.") {
            repository.cancelAppointment(appointment)
        }
    }

    fun updateAppointmentStatus(
        appointment: Appointment,
        status: AppointmentStatus,
        actor: UserProfile,
        pointsPerVisit: Long
    ) {
        runAction("Appointment marked ${status.labelEn}.") {
            repository.updateAppointmentStatus(
                appointment = appointment,
                newStatus = status,
                isAdminOrManager = actor.isManagement,
                isAdmin = actor.isAdmin,
                pointsPerVisit = pointsPerVisit
            )
        }
    }

    fun submitFeedback(appointmentId: String, rating: Int, feedback: String) {
        runAction("Thank you for your feedback!") {
            repository.submitFeedback(appointmentId, rating, feedback)
        }
    }

    fun updateCustomerStatus(target: UserProfile, status: AccountStatus) {
        runAction("${target.fullName} updated to ${status.key}.") {
            repository.updateCustomerStatus(target, status)
        }
    }

    fun assignRole(targetUid: String, role: UserRole, staffId: String) {
        runAction("Role updated to ${role.labelEn}.") {
            repository.assignUserRole(targetUid, role, staffId)
        }
    }

    fun removeAccount(target: UserProfile) {
        runAction("${target.fullName} removed.") {
            repository.removeUserAccount(target.userId)
        }
    }

    fun adjustPoints(target: UserProfile, delta: Long, eventType: String, description: String) {
        runAction("Loyalty updated for ${target.fullName}.") {
            repository.adjustLoyaltyPoints(target, delta, eventType, description)
        }
    }

    fun createVoucher(
        code: String,
        titleEn: String,
        titleNe: String,
        description: String,
        discountPercent: Long,
        startDate: String,
        expiryDate: String,
        maxQuantity: Long,
        offerType: String,
        broadcast: Boolean
    ) {
        runAction("Voucher ${code.uppercase()} published!") {
            repository.createVoucher(
                code, titleEn, titleNe, description, discountPercent,
                startDate, expiryDate, maxQuantity, offerType, broadcast
            )
        }
    }

    fun toggleVoucher(voucher: Voucher) {
        runAction(if (voucher.active) "Voucher paused." else "Voucher activated.") {
            repository.toggleVoucherActive(voucher)
        }
    }

    fun saveService(service: SalonService, isNew: Boolean) {
        runAction("Service saved.") {
            repository.saveService(service, isNew)
        }
    }

    fun addTransaction(
        entryType: String,
        category: String,
        title: String,
        amountNpr: Long,
        paymentMethod: String,
        staffName: String = ""
    ) {
        runAction("${entryType.replaceFirstChar { it.uppercase() }} recorded (NPR $amountNpr).") {
            repository.addTransaction(entryType, category, title, amountNpr, paymentMethod, staffName)
        }
    }

    fun markAttendance(staff: StaffMember, dateKey: String, status: String, checkInTime: String) {
        runAction("${staff.name} marked $status.") {
            repository.markAttendance(staff, dateKey, status, checkInTime)
        }
    }

    fun markNotificationRead(notif: AppNotification) {
        if (notif.recipientUid == "ALL" || notif.read) return
        viewModelScope.launch {
            repository.markNotificationRead(notif.id)
        }
    }
}
