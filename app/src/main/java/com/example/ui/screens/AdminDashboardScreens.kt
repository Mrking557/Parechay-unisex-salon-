package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AccountStatus
import com.example.data.Appointment
import com.example.data.AppointmentStatus
import com.example.data.FinanceTransaction
import com.example.data.SalonConfig
import com.example.data.SalonService
import com.example.data.ServiceCategory
import com.example.data.StaffMember
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.Voucher
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KpiTile
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.util.SalonText
import com.example.util.currentMonthKey
import com.example.util.formatNpr
import com.example.util.formatTime12h
import com.example.util.todayDateKey

@Composable
fun AdminOverviewScreen(
    actor: UserProfile,
    config: SalonConfig,
    profiles: List<UserProfile>,
    appointments: List<Appointment>,
    transactions: List<FinanceTransaction>,
    services: List<SalonService>,
    staff: List<StaffMember>,
    unreadCount: Int,
    isNepali: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSeedDefaultData: () -> Unit,
    onSaveConfig: (SalonConfig) -> Unit,
    onSaveService: (SalonService, Boolean) -> Unit,
    onGoApprovals: () -> Unit,
    onGoBookings: () -> Unit
) {
    val text = SalonText(isNepali)
    val today = remember { todayDateKey() }
    val month = remember { currentMonthKey() }
    val pendingUsers = profiles.count { it.statusEnum == AccountStatus.PENDING }
    val todayAppts = appointments.count { it.dateKey == today && it.statusEnum != AppointmentStatus.CANCELLED }
    val completedAppts = appointments.count { it.statusEnum == AppointmentStatus.COMPLETED }
    val dailyIncome = transactions.filter { it.entryType == "income" && it.dateKey == today }.sumOf { it.amountNpr }
    val monthlyIncome = transactions.filter { it.entryType == "income" && it.monthKey == month }.sumOf { it.amountNpr }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAddServiceDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isNepali) "प्रशासक कमान्ड सेन्टर" else "Admin Command Center",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryText
                    )
                    Text("${actor.fullName} • ${text.brandName}", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
                    Box {
                        IconButton(onClick = onOpenNotifications) {
                            Icon(Icons.Rounded.Notifications, contentDescription = text.notifications, tint = ChampagneGold)
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonDanger)
                            )
                        }
                    }
                }
            }
        }

        if (staff.isEmpty() || services.isEmpty()) {
            item {
                LuxuryCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("First-Time Salon Setup", style = MaterialTheme.typography.titleLarge, color = WarmGoldBright)
                        Text(
                            "Seed the 5 official team members (Raj Thakur, Thomas Bhantawa, Sara Lamichhane, Surya Gurung, Anish Subedi) and default NPR service menu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmStone
                        )
                        GoldPrimaryButton(
                            text = text.seedSalonData,
                            icon = Icons.Rounded.AdminPanelSettings,
                            onClick = onSeedDefaultData,
                            modifier = Modifier.fillMaxWidth().testTag("seed_salon_button")
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Pending Approvals",
                    value = "$pendingUsers",
                    icon = Icons.Rounded.HourglassTop,
                    accent = if (pendingUsers > 0) AmberPending else EmeraldSuccess,
                    modifier = Modifier.weight(1f).clickable(onClick = onGoApprovals)
                )
                KpiTile(
                    label = "Customers",
                    value = "${profiles.count { it.roleEnum == UserRole.CUSTOMER }}",
                    icon = Icons.Rounded.Group,
                    modifier = Modifier.weight(1f).clickable(onClick = onGoApprovals)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Today Bookings",
                    value = "$todayAppts",
                    icon = Icons.Rounded.CalendarMonth,
                    modifier = Modifier.weight(1f).clickable(onClick = onGoBookings),
                    subtitle = "$completedAppts completed"
                )
                KpiTile(
                    label = "Daily Revenue",
                    value = formatNpr(dailyIncome),
                    icon = Icons.Rounded.Payments,
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    subtitle = "Mo: ${formatNpr(monthlyIncome)}"
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldOutlinedButton(
                    text = "Salon Settings",
                    icon = Icons.Rounded.Settings,
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier.weight(1f).testTag("salon_settings_button")
                )
                GoldOutlinedButton(
                    text = "Add Service",
                    icon = Icons.Rounded.Add,
                    onClick = { showAddServiceDialog = true },
                    modifier = Modifier.weight(1f).testTag("add_service_button")
                )
            }
        }

        item {
            SectionHeader(title = "Services Menu (${services.size})")
        }
        items(services, key = { it.id }) { svc ->
            LuxuryCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(svc.nameEn, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text("${svc.category.uppercase()} • ${svc.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = WarmStone)
                    }
                    Text(formatNpr(svc.priceNpr), style = MaterialTheme.typography.titleMedium, color = WarmGoldBright)
                }
            }
        }
    }

    if (showSettingsDialog) {
        SalonConfigDialog(
            current = config,
            onDismiss = { showSettingsDialog = false },
            onSave = {
                onSaveConfig(it)
                showSettingsDialog = false
            }
        )
    }
    if (showAddServiceDialog) {
        AddServiceDialog(
            onDismiss = { showAddServiceDialog = false },
            onSave = {
                onSaveService(it, true)
                showAddServiceDialog = false
            }
        )
    }
}

@Composable
fun AdminCustomersScreen(
    profiles: List<UserProfile>,
    staff: List<StaffMember>,
    isNepali: Boolean,
    onUpdateStatus: (UserProfile, AccountStatus) -> Unit,
    onAssignRole: (String, UserRole, String) -> Unit,
    onAdjustPoints: (UserProfile, Long, String, String) -> Unit,
    onRemoveAccount: (UserProfile) -> Unit
) {
    val text = SalonText(isNepali)
    var filter by remember { mutableStateOf("all") }
    var loyaltyTarget by remember { mutableStateOf<UserProfile?>(null) }
    var roleTarget by remember { mutableStateOf<UserProfile?>(null) }

    val filtered = remember(profiles, filter) {
        when (filter) {
            "pending" -> profiles.filter { it.statusEnum == AccountStatus.PENDING }
            "approved" -> profiles.filter { it.statusEnum == AccountStatus.APPROVED }
            "suspended" -> profiles.filter { it.statusEnum == AccountStatus.SUSPENDED }
            else -> profiles
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text.approvals, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("all" to "All (${profiles.size})", "pending" to "Pending", "approved" to "Approved", "suspended" to "Suspended").forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianVoid
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                LuxuryEmptyState(icon = Icons.Rounded.Group, title = "No accounts found", subtitle = "Try switching the status filter above.")
            }
        } else {
            items(filtered, key = { it.userId }) { user ->
                LuxuryCard(highlighted = user.statusEnum == AccountStatus.PENDING) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text("${user.phone} • ${user.membershipId}", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                                Text("${user.roleEnum.labelEn} • ${user.loyaltyPoints} pts • ${user.totalVisits} visits", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                            }
                            StatusBadge(label = user.status, tone = user.status)
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (user.statusEnum == AccountStatus.PENDING) {
                                TextButton(onClick = { onUpdateStatus(user, AccountStatus.APPROVED) }) {
                                    Text(text.approve, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { onUpdateStatus(user, AccountStatus.REJECTED) }) {
                                    Text(text.reject, color = CrimsonDanger)
                                }
                            } else if (user.statusEnum == AccountStatus.APPROVED) {
                                TextButton(onClick = { onUpdateStatus(user, AccountStatus.SUSPENDED) }) {
                                    Text(text.suspend, color = AmberPending)
                                }
                            } else {
                                TextButton(onClick = { onUpdateStatus(user, AccountStatus.APPROVED) }) {
                                    Text(text.reactivate, color = EmeraldSuccess)
                                }
                            }
                            TextButton(onClick = { loyaltyTarget = user }) {
                                Icon(Icons.Rounded.Stars, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                Text(" Points", color = WarmGoldBright)
                            }
                            TextButton(onClick = { roleTarget = user }) {
                                Text("Role", color = ChampagneGold)
                            }
                            if (user.roleEnum != UserRole.ADMIN) {
                                IconButton(onClick = { onRemoveAccount(user) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = text.remove, tint = CrimsonDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (loyaltyTarget != null) {
        LoyaltyAdjustDialog(
            target = loyaltyTarget!!,
            onDismiss = { loyaltyTarget = null },
            onSave = { delta, type, desc ->
                onAdjustPoints(loyaltyTarget!!, delta, type, desc)
                loyaltyTarget = null
            }
        )
    }

    if (roleTarget != null) {
        RoleAssignDialog(
            target = roleTarget!!,
            staff = staff,
            onDismiss = { roleTarget = null },
            onSave = { role, staffId ->
                onAssignRole(roleTarget!!.userId, role, staffId)
                roleTarget = null
            }
        )
    }
}

@Composable
fun AdminBookingsAndOffersScreen(
    actor: UserProfile,
    config: SalonConfig,
    appointments: List<Appointment>,
    vouchers: List<Voucher>,
    isNepali: Boolean,
    onUpdateAppointmentStatus: (Appointment, AppointmentStatus) -> Unit,
    onCreateVoucher: (String, String, String, String, Long, String, String, Long, String, Boolean) -> Unit,
    onToggleVoucher: (Voucher) -> Unit
) {
    val text = SalonText(isNepali)
    var showVouchersTab by remember { mutableStateOf(false) }
    var showNewVoucherDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (showVouchersTab) text.offers else text.bookings, style = MaterialTheme.typography.displayMedium, color = IvoryText)
                if (actor.isAdmin && showVouchersTab) {
                    GoldOutlinedButton(text = "New Offer", icon = Icons.Rounded.Add, onClick = { showNewVoucherDialog = true })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showVouchersTab,
                    onClick = { showVouchersTab = false },
                    label = { Text("Appointments (${appointments.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChampagneGold, selectedLabelColor = ObsidianVoid),
                    modifier = Modifier.height(48.dp)
                )
                FilterChip(
                    selected = showVouchersTab,
                    onClick = { showVouchersTab = true },
                    label = { Text("Vouchers (${vouchers.size})") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChampagneGold, selectedLabelColor = ObsidianVoid),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        if (!showVouchersTab) {
            if (appointments.isEmpty()) {
                item {
                    LuxuryEmptyState(icon = Icons.Rounded.ContentCut, title = "No bookings yet", subtitle = "Customer bookings sync here in real time.")
                }
            } else {
                items(appointments, key = { it.id }) { appt ->
                    LuxuryCard(highlighted = appt.statusEnum == AppointmentStatus.PENDING) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appt.serviceName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    Text("${appt.customerName} (${appt.customerPhone})", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                                    Text("${appt.staffName} • ${appt.dateKey} at ${formatTime12h(appt.timeSlot)}", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                                }
                                StatusBadge(label = appt.status, tone = appt.status)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(formatNpr(appt.finalPriceNpr), style = MaterialTheme.typography.titleSmall, color = WarmGoldBright)
                                Row {
                                    if (appt.statusEnum == AppointmentStatus.PENDING) {
                                        TextButton(onClick = { onUpdateAppointmentStatus(appt, AppointmentStatus.CONFIRMED) }) {
                                            Text(text.confirm, color = EmeraldSuccess)
                                        }
                                    }
                                    if (appt.statusEnum in setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED, AppointmentStatus.RESCHEDULED)) {
                                        TextButton(onClick = { onUpdateAppointmentStatus(appt, AppointmentStatus.COMPLETED) }) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                            Text(" ${text.markComplete}", color = WarmGoldBright)
                                        }
                                        TextButton(onClick = { onUpdateAppointmentStatus(appt, AppointmentStatus.CANCELLED) }) {
                                            Text(text.cancel, color = CrimsonDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (vouchers.isEmpty()) {
                item {
                    LuxuryEmptyState(icon = Icons.Rounded.LocalOffer, title = "No vouchers created", subtitle = "Create monthly or birthday offers and broadcast to customers.")
                }
            } else {
                items(vouchers, key = { it.id }) { v ->
                    LuxuryCard(highlighted = v.active) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${v.code} • ${v.discountPercent}% OFF", style = MaterialTheme.typography.titleMedium, color = WarmGoldBright)
                                Text(v.titleEn, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                Text("Used ${v.redeemedCount}/${v.maxQuantity} • Exp ${v.expiryDate}", style = MaterialTheme.typography.labelSmall, color = WarmStone)
                            }
                            if (actor.isAdmin) {
                                Switch(checked = v.active, onCheckedChange = { onToggleVoucher(v) })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewVoucherDialog) {
        CreateVoucherDialog(
            onDismiss = { showNewVoucherDialog = false },
            onCreate = { code, titleEn, titleNe, desc, pct, start, exp, maxQty, type, broadcast ->
                onCreateVoucher(code, titleEn, titleNe, desc, pct, start, exp, maxQty, type, broadcast)
                showNewVoucherDialog = false
            }
        )
    }
}

@Composable
private fun SalonConfigDialog(current: SalonConfig, onDismiss: () -> Unit, onSave: (SalonConfig) -> Unit) {
    var ownerPhone by remember { mutableStateOf(current.ownerPhone) }
    var whatsapp by remember { mutableStateOf(current.whatsappNumber) }
    var address by remember { mutableStateOf(current.address) }
    var visitsFree by remember { mutableStateOf(current.visitsForFreeHaircut.toString()) }
    var ptsVisit by remember { mutableStateOf(current.pointsPerVisit.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Salon Settings", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = ownerPhone, onValueChange = { ownerPhone = it }, label = { Text("Owner Phone (Raj Thakur)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp Number (+977...)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Salon Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = visitsFree, onValueChange = { visitsFree = it.filter(Char::isDigit) }, label = { Text("Visits for Free Haircut") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ptsVisit, onValueChange = { ptsVisit = it.filter(Char::isDigit) }, label = { Text("Points per Visit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    current.copy(
                        ownerPhone = ownerPhone,
                        whatsappNumber = whatsapp,
                        address = address,
                        visitsForFreeHaircut = visitsFree.toLongOrNull() ?: 8L,
                        pointsPerVisit = ptsVisit.toLongOrNull() ?: 50L
                    )
                )
            }) { Text("Save", color = WarmGoldBright, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}

@Composable
private fun AddServiceDialog(onDismiss: () -> Unit, onSave: (SalonService) -> Unit) {
    var nameEn by remember { mutableStateOf("") }
    var nameNe by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("800") }
    var duration by remember { mutableStateOf("45") }
    var category by remember { mutableStateOf(ServiceCategory.HAIR.key) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Add Salon Service", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Service Name (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nameNe, onValueChange = { nameNe = it }, label = { Text("Service Name (Nepali)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (NPR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit) }, label = { Text("Duration (Minutes)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceCategory.entries.forEach { c ->
                        FilterChip(selected = category == c.key, onClick = { category = c.key }, label = { Text(c.labelEn) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nameEn.isNotBlank()) {
                    onSave(
                        SalonService(
                            nameEn = nameEn,
                            nameNe = nameNe.ifBlank { nameEn },
                            category = category,
                            priceNpr = price.toLongOrNull() ?: 500L,
                            durationMinutes = duration.toLongOrNull() ?: 45L,
                            active = true
                        )
                    )
                }
            }) { Text("Save", color = WarmGoldBright, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}

@Composable
private fun LoyaltyAdjustDialog(target: UserProfile, onDismiss: () -> Unit, onSave: (Long, String, String) -> Unit) {
    var delta by remember { mutableStateOf("50") }
    var eventType by remember { mutableStateOf("admin_adjust") }
    var note by remember { mutableStateOf("Bonus loyalty reward") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Adjust Points: ${target.fullName}", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current: ${target.loyaltyPoints} pts (${target.vipTier})", style = MaterialTheme.typography.bodySmall, color = WarmGoldBright)
                OutlinedTextField(value = delta, onValueChange = { delta = it }, label = { Text("Points Delta (e.g. 100 or -50)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("admin_adjust" to "Adjust", "free_haircut" to "Free Cut", "birthday_bonus" to "Birthday").forEach { (k, lbl) ->
                        FilterChip(selected = eventType == k, onClick = { eventType = k }, label = { Text(lbl) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = delta.toLongOrNull() ?: 0L
                if (parsed != 0L && note.isNotBlank()) onSave(parsed, eventType, note)
            }) { Text("Apply", color = WarmGoldBright, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}

@Composable
private fun RoleAssignDialog(target: UserProfile, staff: List<StaffMember>, onDismiss: () -> Unit, onSave: (UserRole, String) -> Unit) {
    var selectedRole by remember { mutableStateOf(target.roleEnum) }
    var selectedStaffId by remember { mutableStateOf(target.staffId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Assign Role: ${target.fullName}", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UserRole.entries.forEach { role ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedRole = role
                                selectedStaffId = staff.firstOrNull { it.roleKey == role.key }?.id.orEmpty()
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(role.labelEn, color = if (selectedRole == role) WarmGoldBright else IvoryText)
                        if (selectedRole == role) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedRole, selectedStaffId) }) {
                Text("Save Role", color = WarmGoldBright, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}

@Composable
private fun CreateVoucherDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Long, String, String, Long, String, Boolean) -> Unit
) {
    var code by remember { mutableStateOf("GOLD20") }
    var titleEn by remember { mutableStateOf("Monthly Glow Offer") }
    var titleNe by remember { mutableStateOf("मासिक ग्लो अफर") }
    var desc by remember { mutableStateOf("Enjoy 20% off signature hair and beauty services.") }
    var pct by remember { mutableStateOf("20") }
    var maxQty by remember { mutableStateOf("50") }
    var start by remember { mutableStateOf(todayDateKey()) }
    var exp by remember { mutableStateOf("2027-01-31") }
    var broadcast by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Create Offer & Broadcast", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Code") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pct, onValueChange = { pct = it.filter(Char::isDigit) }, label = { Text("Discount %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = maxQty, onValueChange = { maxQty = it.filter(Char::isDigit) }, label = { Text("Max Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Expiry (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notify all customers", style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    Switch(checked = broadcast, onCheckedChange = { broadcast = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (code.isNotBlank() && titleEn.isNotBlank()) {
                    onCreate(code, titleEn, titleNe, desc, pct.toLongOrNull() ?: 10L, start, exp, maxQty.toLongOrNull() ?: 50L, "monthly", broadcast)
                }
            }) { Text("Publish", color = WarmGoldBright, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}
