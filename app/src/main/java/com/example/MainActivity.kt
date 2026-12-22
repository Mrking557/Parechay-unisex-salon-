package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.AccountStatus
import com.example.data.SalonConfig
import com.example.data.SalonRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.screens.AdminBookingsAndOffersScreen
import com.example.ui.screens.AdminCustomersScreen
import com.example.ui.screens.AdminOverviewScreen
import com.example.ui.screens.ApprovalGateScreen
import com.example.ui.screens.AttendanceAndTeamScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.FinanceAndAnalyticsScreen
import com.example.ui.screens.LoyaltyScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.StaffWorkspaceScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PoliteSalonTheme
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.util.SalonText
import com.example.viewmodel.SalonViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoliteSalonTheme {
                PoliteSalonAppRoot()
            }
        }
    }
}

private data class NavTab(val id: String, val label: String, val icon: ImageVector)

@Composable
private fun PoliteSalonAppRoot() {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestNepali by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = this
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isNepali = guestNepali,
            onToggleLanguage = { guestNepali = !guestNepali },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: SalonViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) { "Missing APPLICATION_KEY" }
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        SalonViewModel(SalonRepository(db), uid)
                    }
                }
            )
            AuthenticatedSalonApp(
                viewModel = viewModel,
                googleDisplayName = user.displayName.orEmpty(),
                googleEmail = user.email.orEmpty(),
                googlePhotoUrl = user.photoUrl?.toString().orEmpty(),
                onSignOut = {
                    currentUser = null
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSalonApp(
    viewModel: SalonViewModel,
    googleDisplayName: String,
    googleEmail: String,
    googlePhotoUrl: String,
    onSignOut: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val configState by viewModel.configState.collectAsStateWithLifecycle()
    val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
    val staffState by viewModel.staffState.collectAsStateWithLifecycle()
    val slotLocksState by viewModel.slotLocksState.collectAsStateWithLifecycle()
    val appointmentsState by viewModel.appointmentsState.collectAsStateWithLifecycle()
    val allProfilesState by viewModel.allProfilesState.collectAsStateWithLifecycle()
    val loyaltyEventsState by viewModel.loyaltyEventsState.collectAsStateWithLifecycle()
    val vouchersState by viewModel.vouchersState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val isNepaliOverride by viewModel.isNepaliOverride.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val config = (configState as? UiState.Success)?.data ?: SalonConfig()
    val services = (servicesState as? UiState.Success)?.data.orEmpty()
    val staff = (staffState as? UiState.Success)?.data.orEmpty()
    val slotLocks = (slotLocksState as? UiState.Success)?.data.orEmpty()
    val appointments = (appointmentsState as? UiState.Success)?.data.orEmpty()
    val allProfiles = (allProfilesState as? UiState.Success)?.data.orEmpty()
    val loyaltyEvents = (loyaltyEventsState as? UiState.Success)?.data.orEmpty()
    val vouchers = (vouchersState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.read }

    when (val pState = profileState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ObsidianVoid),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(38.dp))
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().background(ObsidianVoid).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(pState.message, color = WarmGoldBright, style = MaterialTheme.typography.bodyLarge)
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            val isNepali = isNepaliOverride ?: (profile?.preferredLanguage == "ne")

            if (profile == null) {
                RegistrationScreen(
                    defaultName = googleDisplayName,
                    email = googleEmail,
                    photoUrl = googlePhotoUrl,
                    isNepali = isNepali,
                    isBusy = isBusy,
                    onToggleLanguage = { viewModel.toggleLanguage(null) },
                    onSubmit = { name, phone, dob ->
                        viewModel.registerProfile(name, phone, dob, isNepali, googlePhotoUrl)
                    },
                    onSignOut = { signOut(credentialManager, scope, onSignOut) }
                )
            } else if (profile.statusEnum != AccountStatus.APPROVED) {
                ApprovalGateScreen(
                    profile = profile,
                    config = config,
                    isNepali = isNepali,
                    onToggleLanguage = { viewModel.toggleLanguage(profile) },
                    onSignOut = { signOut(credentialManager, scope, onSignOut) }
                )
            } else {
                RoleBasedMainScaffold(
                    profile = profile,
                    config = config,
                    services = services,
                    staff = staff,
                    slotLocks = slotLocks,
                    appointments = appointments,
                    allProfiles = allProfiles,
                    loyaltyEvents = loyaltyEvents,
                    vouchers = vouchers,
                    transactions = transactions,
                    attendance = attendance,
                    notifications = notifications,
                    unreadCount = unreadCount,
                    selectedDateKey = selectedDateKey,
                    isNepali = isNepali,
                    isBusy = isBusy,
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                    onSignOut = { signOut(credentialManager, scope, onSignOut) }
                )
            }
        }
    }
}

@Composable
private fun RoleBasedMainScaffold(
    profile: UserProfile,
    config: SalonConfig,
    services: List<com.example.data.SalonService>,
    staff: List<com.example.data.StaffMember>,
    slotLocks: List<com.example.data.SlotLock>,
    appointments: List<com.example.data.Appointment>,
    allProfiles: List<UserProfile>,
    loyaltyEvents: List<com.example.data.LoyaltyEvent>,
    vouchers: List<com.example.data.Voucher>,
    transactions: List<com.example.data.FinanceTransaction>,
    attendance: List<com.example.data.AttendanceRecord>,
    notifications: List<com.example.data.AppNotification>,
    unreadCount: Int,
    selectedDateKey: String,
    isNepali: Boolean,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState,
    viewModel: SalonViewModel,
    onSignOut: () -> Unit
) {
    val text = SalonText(isNepali)
    val tabs = remember(profile.roleEnum, isNepali) {
        when (profile.roleEnum) {
            UserRole.ADMIN -> listOf(
                NavTab("admin_home", text.dashboard, Icons.Rounded.Dashboard),
                NavTab("approvals", text.approvals, Icons.Rounded.Group),
                NavTab("ops_bookings", text.bookings, Icons.Rounded.CalendarMonth),
                NavTab("finance", text.finance, Icons.Rounded.Assessment),
                NavTab("profile", text.profile, Icons.Rounded.Person)
            )
            UserRole.MANAGER, UserRole.CEO -> listOf(
                NavTab("finance", text.dashboard, Icons.Rounded.Assessment),
                NavTab("ops_bookings", text.bookings, Icons.Rounded.CalendarMonth),
                NavTab("attendance", text.team, Icons.Rounded.Badge),
                NavTab("profile", text.profile, Icons.Rounded.Person)
            )
            UserRole.STYLIST, UserRole.BEAUTICIAN -> listOf(
                NavTab("staff_work", text.schedule, Icons.Rounded.WorkHistory),
                NavTab("attendance", text.team, Icons.Rounded.Badge),
                NavTab("profile", text.profile, Icons.Rounded.Person)
            )
            UserRole.CUSTOMER -> listOf(
                NavTab("home", text.home, Icons.Rounded.Home),
                NavTab("book", text.book, Icons.Rounded.CalendarMonth),
                NavTab("loyalty", text.loyalty, Icons.Rounded.Stars),
                NavTab("offers", text.offers, Icons.Rounded.LocalOffer),
                NavTab("profile", text.profile, Icons.Rounded.Person)
            )
        }
    }

    var currentTab by remember(tabs) { mutableStateOf(tabs.first().id) }
    var showNotifications by remember { mutableStateOf(false) }

    if (showNotifications) {
        BackHandler { showNotifications = false }
    } else if (currentTab != tabs.first().id) {
        BackHandler { currentTab = tabs.first().id }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !showNotifications) {
                    NavigationBar(containerColor = CharcoalSurface) {
                        tabs.forEach { tab ->
                            val selected = currentTab == tab.id
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab.id },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = WarmGoldBright,
                                    selectedTextColor = WarmGoldBright,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = WarmStone,
                                    unselectedTextColor = WarmStone
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail && !showNotifications) {
                    NavigationRail(containerColor = CharcoalSurface) {
                        tabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentTab == tab.id,
                                onClick = { currentTab = tab.id },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = WarmGoldBright,
                                    selectedTextColor = WarmGoldBright,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = WarmStone,
                                    unselectedTextColor = WarmStone
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (showNotifications) {
                        NotificationsScreen(
                            notifications = notifications,
                            isNepali = isNepali,
                            onBack = { showNotifications = false },
                            onMarkRead = viewModel::markNotificationRead
                        )
                    } else {
                        when (currentTab) {
                            "home" -> CustomerHomeScreen(
                                profile = profile,
                                config = config,
                                services = services,
                                staff = staff,
                                appointments = appointments,
                                vouchers = vouchers,
                                unreadCount = unreadCount,
                                isNepali = isNepali,
                                onToggleLanguage = { viewModel.toggleLanguage(profile) },
                                onNavigateBook = { currentTab = "book" },
                                onNavigateLoyalty = { currentTab = "loyalty" },
                                onNavigateOffers = { currentTab = "offers" },
                                onNavigateNotifications = { showNotifications = true },
                                onCancelAppointment = viewModel::cancelAppointment,
                                onSubmitFeedback = viewModel::submitFeedback
                            )
                            "book" -> BookingScreen(
                                profile = profile,
                                services = services,
                                staff = staff,
                                vouchers = vouchers,
                                selectedDateKey = selectedDateKey,
                                slotLocks = slotLocks,
                                isBusy = isBusy,
                                isNepali = isNepali,
                                onDateSelected = viewModel::setSelectedDate,
                                onConfirmBooking = { svc, st, date, slot, v, notes ->
                                    viewModel.bookAppointment(profile, svc, st, date, slot, v, notes) {
                                        currentTab = "home"
                                    }
                                }
                            )
                            "loyalty" -> LoyaltyScreen(
                                profile = profile,
                                config = config,
                                events = loyaltyEvents,
                                isNepali = isNepali
                            )
                            "offers" -> OffersScreen(vouchers = vouchers, isNepali = isNepali)
                            "admin_home" -> AdminOverviewScreen(
                                actor = profile,
                                config = config,
                                profiles = allProfiles,
                                appointments = appointments,
                                transactions = transactions,
                                services = services,
                                staff = staff,
                                unreadCount = unreadCount,
                                isNepali = isNepali,
                                onToggleLanguage = { viewModel.toggleLanguage(profile) },
                                onOpenNotifications = { showNotifications = true },
                                onSeedDefaultData = viewModel::seedDefaultData,
                                onSaveConfig = viewModel::saveSalonConfig,
                                onSaveService = viewModel::saveService,
                                onGoApprovals = { currentTab = "approvals" },
                                onGoBookings = { currentTab = "ops_bookings" }
                            )
                            "approvals" -> AdminCustomersScreen(
                                profiles = allProfiles,
                                staff = staff,
                                isNepali = isNepali,
                                onUpdateStatus = viewModel::updateCustomerStatus,
                                onAssignRole = viewModel::assignRole,
                                onAdjustPoints = viewModel::adjustPoints,
                                onRemoveAccount = viewModel::removeAccount
                            )
                            "ops_bookings" -> AdminBookingsAndOffersScreen(
                                actor = profile,
                                config = config,
                                appointments = appointments,
                                vouchers = vouchers,
                                isNepali = isNepali,
                                onUpdateAppointmentStatus = { appt, st ->
                                    viewModel.updateAppointmentStatus(appt, st, profile, config.pointsPerVisit)
                                },
                                onCreateVoucher = viewModel::createVoucher,
                                onToggleVoucher = viewModel::toggleVoucher
                            )
                            "finance" -> FinanceAndAnalyticsScreen(
                                actor = profile,
                                transactions = transactions,
                                appointments = appointments,
                                staff = staff,
                                isNepali = isNepali,
                                onAddTransaction = viewModel::addTransaction
                            )
                            "attendance" -> AttendanceAndTeamScreen(
                                staff = staff,
                                attendance = attendance,
                                isManagement = profile.isManagement,
                                isNepali = isNepali,
                                onMarkAttendance = viewModel::markAttendance
                            )
                            "staff_work" -> StaffWorkspaceScreen(
                                actor = profile,
                                staff = staff,
                                appointments = appointments,
                                isNepali = isNepali,
                                onUpdateAppointmentStatus = { appt, st ->
                                    viewModel.updateAppointmentStatus(appt, st, profile, config.pointsPerVisit)
                                }
                            )
                            "profile" -> ProfileScreen(
                                profile = profile,
                                config = config,
                                isNepali = isNepali,
                                isBusy = isBusy,
                                onToggleLanguage = { viewModel.toggleLanguage(profile) },
                                onSaveProfile = { n, p, d -> viewModel.updateProfile(n, p, d, isNepali) },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
