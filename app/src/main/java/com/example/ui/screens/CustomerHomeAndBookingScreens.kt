package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Appointment
import com.example.data.AppointmentStatus
import com.example.data.SalonConfig
import com.example.data.SalonService
import com.example.data.SlotLock
import com.example.data.StaffMember
import com.example.data.UserProfile
import com.example.data.Voucher
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.util.SALON_TIME_SLOTS
import com.example.util.SalonText
import com.example.util.buildSlotLockKey
import com.example.util.formatNpr
import com.example.util.formatTime12h
import com.example.util.nextDays
import com.example.util.openWhatsApp

@Composable
fun CustomerHomeScreen(
    profile: UserProfile,
    config: SalonConfig,
    services: List<SalonService>,
    staff: List<StaffMember>,
    appointments: List<Appointment>,
    vouchers: List<Voucher>,
    unreadCount: Int,
    isNepali: Boolean,
    onToggleLanguage: () -> Unit,
    onNavigateBook: () -> Unit,
    onNavigateLoyalty: () -> Unit,
    onNavigateOffers: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onCancelAppointment: (Appointment) -> Unit,
    onSubmitFeedback: (String, Int, String) -> Unit
) {
    val text = SalonText(isNepali)
    val context = LocalContext.current
    var ratingTarget by remember { mutableStateOf<Appointment?>(null) }

    val upcoming = appointments.firstOrNull {
        it.statusEnum in setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED, AppointmentStatus.RESCHEDULED)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isNepali) "नमस्ते, ${profile.fullName.substringBefore(" ")}" else "Namaste, ${profile.fullName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.membershipId} • ${if (isNepali) profile.tierEnum.labelNe else profile.tierEnum.labelEn} VIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGoldBright
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box {
                        IconButton(
                            onClick = onNavigateNotifications,
                            modifier = Modifier.testTag("notifications_button")
                        ) {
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

        // Luxury Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onNavigateBook)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_salon_hero_1797957319545),
                    contentDescription = "Polite Unisex Salon Lounge",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.88f),
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.2f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = text.brandName,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGoldBright,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = text.tagline,
                            style = MaterialTheme.typography.headlineLarge,
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = config.openHours,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmStone
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = text.bookAppointment,
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = onNavigateBook,
                            modifier = Modifier.testTag("home_book_button")
                        )
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LuxuryCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onNavigateLoyalty),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column {
                        Text(text.loyaltyPoints, style = MaterialTheme.typography.labelSmall, color = WarmStone)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${profile.loyaltyPoints} PTS", style = MaterialTheme.typography.headlineMedium, color = WarmGoldBright)
                    }
                }
                LuxuryCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onNavigateOffers),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column {
                        Text(text.offers, style = MaterialTheme.typography.labelSmall, color = WarmStone)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${vouchers.count { it.active }} Active", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    }
                }
            }
        }

        // Next Upcoming Appointment
        if (upcoming != null) {
            item {
                SectionHeader(title = if (isNepali) "आगामी अपोइन्टमेन्ट" else "Next Appointment")
                LuxuryCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(upcoming.serviceName, style = MaterialTheme.typography.titleLarge, color = IvoryText, modifier = Modifier.weight(1f))
                            StatusBadge(label = if (isNepali) upcoming.statusEnum.labelNe else upcoming.statusEnum.labelEn, tone = upcoming.status)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(upcoming.staffName, style = MaterialTheme.typography.bodyMedium, color = WarmStone)
                            Spacer(modifier = Modifier.width(14.dp))
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${upcoming.dateKey} • ${formatTime12h(upcoming.timeSlot)}", style = MaterialTheme.typography.bodyMedium, color = WarmStone)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(formatNpr(upcoming.finalPriceNpr), style = MaterialTheme.typography.titleMedium, color = WarmGoldBright)
                            TextButton(onClick = { onCancelAppointment(upcoming) }) {
                                Text(text.cancel, color = CrimsonDanger)
                            }
                        }
                    }
                }
            }
        }

        // Curated Signature Categories
        item {
            SectionHeader(title = text.featuredServices, actionText = text.book, onAction = onNavigateBook)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateBook)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_service_hair_1797957318755),
                        contentDescription = "Hair and grooming",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))))
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text(if (isNepali) "कपाल र दाह्री" else "Hair & Beard", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Text("From NPR 400", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateBook)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_service_beauty_1797957318482),
                        contentDescription = "Beauty and skin spa",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))))
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text(if (isNepali) "स्किन र स्पा" else "Skin & Beauty", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Text("From NPR 1,200", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                    }
                }
            }
        }

        // Team Showcase
        if (staff.isNotEmpty()) {
            item {
                SectionHeader(title = text.ourTeam)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(staff, key = { it.id }) { member ->
                        LuxuryCard(
                            modifier = Modifier.width(200.dp),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(GoldContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            member.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WarmGoldBright
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.name, style = MaterialTheme.typography.titleSmall, color = IvoryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            if (isNepali) member.roleTitleNe else member.roleTitleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmGoldBright,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(member.specialty, style = MaterialTheme.typography.bodySmall, color = WarmStone, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // WhatsApp Support Card
        item {
            if (config.whatsappNumber.isNotBlank()) {
                GoldOutlinedButton(
                    text = text.whatsappSupport,
                    icon = Icons.Rounded.Chat,
                    onClick = {
                        openWhatsApp(context, config.whatsappNumber, "Namaste Polite Unisex Salon, I would like help with a booking.")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("whatsapp_support_button")
                )
            }
        }

        // Recent Appointment History
        item {
            SectionHeader(title = text.myAppointments)
        }
        if (appointments.isEmpty()) {
            item {
                LuxuryEmptyState(
                    icon = Icons.Rounded.ContentCut,
                    title = if (isNepali) "अपोइन्टमेन्ट छैन" else "No Appointments Yet",
                    subtitle = if (isNepali) "तपाईंको पहिलो लक्जरी सेवा बुक गर्नुहोस्।" else "Book your first appointment with our specialists."
                )
            }
        } else {
            items(appointments.take(6), key = { it.id }) { appt ->
                LuxuryCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(appt.serviceName, style = MaterialTheme.typography.titleMedium, color = IvoryText, modifier = Modifier.weight(1f))
                            StatusBadge(label = if (isNepali) appt.statusEnum.labelNe else appt.statusEnum.labelEn, tone = appt.status)
                        }
                        Text("${appt.staffName} • ${appt.dateKey} at ${formatTime12h(appt.timeSlot)}", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(formatNpr(appt.finalPriceNpr), style = MaterialTheme.typography.titleSmall, color = WarmGoldBright)
                            when {
                                appt.statusEnum == AppointmentStatus.COMPLETED && appt.rating == 0L -> {
                                    TextButton(onClick = { ratingTarget = appt }) {
                                        Text(if (isNepali) "रेटिङ दिनुहोस्" else "Rate Visit", color = ChampagneGold)
                                    }
                                }
                                appt.rating > 0L -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                        Text(" ${appt.rating}/5", style = MaterialTheme.typography.labelMedium, color = WarmGoldBright)
                                    }
                                }
                                appt.statusEnum in setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED, AppointmentStatus.RESCHEDULED) -> {
                                    TextButton(onClick = { onCancelAppointment(appt) }) {
                                        Text(text.cancel, color = CrimsonDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (ratingTarget != null) {
        FeedbackDialog(
            appointment = ratingTarget!!,
            onDismiss = { ratingTarget = null },
            onSubmit = { stars, comment ->
                onSubmitFeedback(ratingTarget!!.id, stars, comment)
                ratingTarget = null
            }
        )
    }
}

@Composable
private fun FeedbackDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Rate ${appointment.serviceName}", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    (1..5).forEach { i ->
                        IconButton(onClick = { stars = i }) {
                            Icon(
                                imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$i stars",
                                tint = ChampagneGold,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your feedback (optional)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(stars, comment) }) {
                Text("Submit", color = WarmGoldBright, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = WarmStone) }
        }
    )
}

@Composable
fun BookingScreen(
    profile: UserProfile,
    services: List<SalonService>,
    staff: List<StaffMember>,
    vouchers: List<Voucher>,
    selectedDateKey: String,
    slotLocks: List<SlotLock>,
    isBusy: Boolean,
    isNepali: Boolean,
    onDateSelected: (String) -> Unit,
    onConfirmBooking: (SalonService, StaffMember, String, String, Voucher?, String) -> Unit
) {
    val text = SalonText(isNepali)
    val activeServices = remember(services) { services.filter { it.active } }
    val bookableStaff = remember(staff) { staff.filter { it.bookable } }
    val days = remember { nextDays(14) }

    var selectedService by remember(activeServices) { mutableStateOf(activeServices.firstOrNull()) }
    var selectedStaff by remember(bookableStaff) { mutableStateOf(bookableStaff.firstOrNull()) }
    var selectedSlot by remember(selectedDateKey, selectedStaff) { mutableStateOf<String?>(null) }
    var selectedVoucher by remember { mutableStateOf<Voucher?>(null) }
    var notes by remember { mutableStateOf("") }

    val lockedKeys = remember(slotLocks) { slotLocks.map { it.id }.toSet() }
    val basePrice = selectedService?.priceNpr ?: 0L
    val discount = if (selectedVoucher != null) (basePrice * selectedVoucher!!.discountPercent) / 100L else 0L
    val finalPrice = (basePrice - discount).coerceAtLeast(0L)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text.bookAppointment, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Text(
                text = if (isNepali) "तत्काल स्लट उपलब्धता • डबल-बुकिङ सुरक्षा" else "Live slot availability • Zero double-booking",
                style = MaterialTheme.typography.bodySmall,
                color = WarmGoldBright
            )
        }

        // Step 1: Service
        item {
            SectionHeader(title = text.selectService)
        }
        if (activeServices.isEmpty()) {
            item {
                LuxuryEmptyState(
                    icon = Icons.Rounded.ContentCut,
                    title = "Service menu coming soon",
                    subtitle = "Administrator will initialize salon services shortly."
                )
            }
        } else {
            items(activeServices, key = { it.id }) { svc ->
                val isSelected = selectedService?.id == svc.id
                LuxuryCard(
                    highlighted = isSelected,
                    modifier = Modifier.clickable { selectedService = svc }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isNepali) svc.nameNe.ifBlank { svc.nameEn } else svc.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) WarmGoldBright else IvoryText
                            )
                            Text(
                                text = "${svc.durationMinutes} min • ${svc.descriptionEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmStone,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatNpr(svc.priceNpr), style = MaterialTheme.typography.titleMedium, color = WarmGoldBright)
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Staff
        item {
            SectionHeader(title = text.selectStaff)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                bookableStaff.forEach { member ->
                    val chosen = selectedStaff?.id == member.id
                    FilterChip(
                        selected = chosen,
                        onClick = { selectedStaff = member; selectedSlot = null },
                        label = { Text(member.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianVoid,
                            containerColor = CharcoalSurface,
                            labelColor = IvoryText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = chosen,
                            borderColor = GoldBorderSubtle,
                            selectedBorderColor = ChampagneGold
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        // Step 3: Date
        item {
            SectionHeader(title = text.selectDate)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days) { (dateKey, label) ->
                    val chosen = dateKey == selectedDateKey
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) ChampagneGold else CharcoalSurface,
                        border = BorderStroke(1.dp, if (chosen) ChampagneGold else GoldBorderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .width(74.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onDateSelected(dateKey); selectedSlot = null }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (chosen) ObsidianVoid else IvoryText
                            )
                        }
                    }
                }
            }
        }

        // Step 4: Time Slot
        item {
            SectionHeader(title = text.selectTime)
            val rows = SALON_TIME_SLOTS.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowSlots ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowSlots.forEach { slot ->
                            val lockKey = selectedStaff?.let { buildSlotLockKey(it.id, selectedDateKey, slot) }.orEmpty()
                            val isTaken = lockKey.isNotBlank() && lockKey in lockedKeys
                            val isChosen = selectedSlot == slot
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isTaken -> ObsidianElevated.copy(alpha = 0.5f)
                                    isChosen -> ChampagneGold
                                    else -> CharcoalSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isTaken -> Color.Transparent
                                        isChosen -> ChampagneGold
                                        else -> GoldBorderSubtle
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isTaken) { selectedSlot = slot }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isTaken) "Booked" else formatTime12h(slot),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isTaken -> WarmStone.copy(alpha = 0.4f)
                                            isChosen -> ObsidianVoid
                                            else -> IvoryText
                                        }
                                    )
                                }
                            }
                        }
                        repeat(3 - rowSlots.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Optional Voucher Picker
        val eligibleVouchers = vouchers.filter { it.active && it.redeemedCount < it.maxQuantity }
        if (eligibleVouchers.isNotEmpty()) {
            item {
                SectionHeader(title = if (isNepali) "भौचर लागू गर्नुहोस् (ऐच्छिक)" else "Apply Voucher (Optional)")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    eligibleVouchers.forEach { v ->
                        val chosen = selectedVoucher?.id == v.id
                        FilterChip(
                            selected = chosen,
                            onClick = { selectedVoucher = if (chosen) null else v },
                            leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("${v.code} (-${v.discountPercent}%)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = WarmGoldBright
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        // Step 5: Notes & Summary
        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (isNepali) "विशेष नोट (ऐच्छिक)" else "Styling Notes (Optional)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChampagneGold,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            LuxuryCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text.estimatedTotal, style = MaterialTheme.typography.titleMedium, color = WarmStone)
                        Text(formatNpr(finalPrice), style = MaterialTheme.typography.headlineMedium, color = WarmGoldBright)
                    }
                    if (discount > 0L) {
                        Text("Voucher savings: -${formatNpr(discount)}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    GoldPrimaryButton(
                        text = text.confirmBooking,
                        enabled = !isBusy && selectedService != null && selectedStaff != null && selectedSlot != null,
                        onClick = {
                            onConfirmBooking(
                                selectedService!!,
                                selectedStaff!!,
                                selectedDateKey,
                                selectedSlot!!,
                                selectedVoucher,
                                notes
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("confirm_booking_button")
                    )
                }
            }
        }
    }
}
