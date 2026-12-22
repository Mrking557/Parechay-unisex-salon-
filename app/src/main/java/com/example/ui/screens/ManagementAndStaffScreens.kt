package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Appointment
import com.example.data.AppointmentStatus
import com.example.data.AttendanceRecord
import com.example.data.FinanceTransaction
import com.example.data.StaffMember
import com.example.data.UserProfile
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KpiTile
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.util.SalonText
import com.example.util.currentKathmanduTimeLabel
import com.example.util.currentMonthKey
import com.example.util.formatNpr
import com.example.util.formatTime12h
import com.example.util.shareTextReport
import com.example.util.todayDateKey

@Composable
fun FinanceAndAnalyticsScreen(
    actor: UserProfile,
    transactions: List<FinanceTransaction>,
    appointments: List<Appointment>,
    staff: List<StaffMember>,
    isNepali: Boolean,
    onAddTransaction: (String, String, String, Long, String, String) -> Unit
) {
    val text = SalonText(isNepali)
    val context = LocalContext.current
    val today = remember { todayDateKey() }
    val month = remember { currentMonthKey() }
    var showAddDialog by remember { mutableStateOf(false) }

    val dailyIncome = transactions.filter { it.entryType == "income" && it.dateKey == today }.sumOf { it.amountNpr }
    val monthlyIncome = transactions.filter { it.entryType == "income" && it.monthKey == month }.sumOf { it.amountNpr }
    val monthlyExpense = transactions.filter { it.entryType == "expense" && it.monthKey == month }.sumOf { it.amountNpr }
    val netProfit = monthlyIncome - monthlyExpense

    val staffSales = remember(transactions) {
        transactions.filter { it.entryType == "income" && it.staffName.isNotBlank() }
            .groupBy { it.staffName }
            .mapValues { (_, list) -> list.sumOf { it.amountNpr } }
            .toList()
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (actor.roleEnum.key == "ceo") "CEO Business Overview" else text.finance,
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryText
                    )
                    Text("Month $month • NPR Ledger", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                }
                GoldOutlinedButton(
                    text = text.exportReport,
                    icon = Icons.Rounded.Share,
                    onClick = {
                        val csv = buildString {
                            appendLine("POLITE UNISEX SALON - REPORT ($month)")
                            appendLine("Monthly Income: ${formatNpr(monthlyIncome)}")
                            appendLine("Monthly Expense: ${formatNpr(monthlyExpense)}")
                            appendLine("Net Profit/Loss: ${formatNpr(netProfit)}")
                            appendLine("Total Appointments: ${appointments.size}")
                            appendLine()
                            appendLine("Date,Type,Title,Amount NPR,Method,Staff")
                            transactions.forEach {
                                appendLine("${it.dateKey},${it.entryType},\"${it.title}\",${it.amountNpr},${it.paymentMethod},${it.staffName}")
                            }
                        }
                        shareTextReport(context, "Polite Unisex Salon Report ($month)", csv)
                    },
                    modifier = Modifier.testTag("export_report_button")
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(label = "Monthly Income", value = formatNpr(monthlyIncome), icon = Icons.Rounded.Payments, accent = EmeraldSuccess, modifier = Modifier.weight(1f), subtitle = "Today: ${formatNpr(dailyIncome)}")
                KpiTile(label = "Monthly Expense", value = formatNpr(monthlyExpense), icon = Icons.Rounded.Assessment, accent = CrimsonDanger, modifier = Modifier.weight(1f))
            }
        }

        item {
            LuxuryCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Net Profit / Loss ($month)", style = MaterialTheme.typography.labelSmall, color = WarmStone)
                            Text(
                                text = formatNpr(netProfit),
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (netProfit >= 0) EmeraldSuccess else CrimsonDanger
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(28.dp))
                    }
                    // Native Compose Canvas comparison bar chart
                    val maxVal = maxOf(monthlyIncome, monthlyExpense, 1L).toFloat()
                    Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                        val barH = 26.dp.toPx()
                        val gap = 16.dp.toPx()
                        val incW = (monthlyIncome.toFloat() / maxVal) * size.width
                        val expW = (monthlyExpense.toFloat() / maxVal) * size.width
                        drawRoundRect(color = EmeraldSuccess.copy(alpha = 0.18f), topLeft = Offset(0f, 8f), size = Size(size.width, barH), cornerRadius = CornerRadius(14f, 14f))
                        drawRoundRect(color = EmeraldSuccess, topLeft = Offset(0f, 8f), size = Size(incW.coerceAtLeast(10f), barH), cornerRadius = CornerRadius(14f, 14f))
                        drawRoundRect(color = CrimsonDanger.copy(alpha = 0.18f), topLeft = Offset(0f, 8f + barH + gap), size = Size(size.width, barH), cornerRadius = CornerRadius(14f, 14f))
                        drawRoundRect(color = CrimsonDanger, topLeft = Offset(0f, 8f + barH + gap), size = Size(expW.coerceAtLeast(10f), barH), cornerRadius = CornerRadius(14f, 14f))
                    }
                }
            }
        }

        item {
            GoldPrimaryButton(
                text = text.addTransaction,
                icon = Icons.Rounded.Add,
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("add_transaction_button")
            )
        }

        if (staffSales.isNotEmpty()) {
            item {
                SectionHeader(title = "Staff-wise Sales")
                LuxuryCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        staffSales.forEach { (name, total) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(name, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                Text(formatNpr(total), style = MaterialTheme.typography.titleSmall, color = WarmGoldBright)
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "Recent Ledger Entries (${transactions.size})") }
        if (transactions.isEmpty()) {
            item {
                LuxuryEmptyState(icon = Icons.Rounded.Payments, title = "No transactions yet", subtitle = "Completed appointments and manual entries appear here.")
            }
        } else {
            items(transactions.take(40), key = { it.id }) { tx ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text("${tx.dateKey} • ${tx.paymentMethod.uppercase()} • ${tx.category}", style = MaterialTheme.typography.labelSmall, color = WarmStone)
                        }
                        Text(
                            text = "${if (tx.entryType == "income") "+" else "-"}${formatNpr(tx.amountNpr)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (tx.entryType == "income") EmeraldSuccess else CrimsonDanger
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            staff = staff,
            onDismiss = { showAddDialog = false },
            onSave = { type, cat, title, amt, method, staffName ->
                onAddTransaction(type, cat, title, amt, method, staffName)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AttendanceAndTeamScreen(
    staff: List<StaffMember>,
    attendance: List<AttendanceRecord>,
    isManagement: Boolean,
    isNepali: Boolean,
    onMarkAttendance: (StaffMember, String, String, String) -> Unit
) {
    val text = SalonText(isNepali)
    val today = remember { todayDateKey() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text.recordAttendance, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Text("Today: $today (Asia/Kathmandu)", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
        }
        if (staff.isEmpty()) {
            item { LuxuryEmptyState(icon = Icons.Rounded.Badge, title = "No team loaded yet", subtitle = "Admin can initialize the 5 core staff members.") }
        } else {
            items(staff, key = { it.id }) { member ->
                val record = attendance.firstOrNull { it.staffId == member.id && it.dateKey == today }
                LuxuryCard(highlighted = record != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text("${member.roleTitleEn} • ${member.workHours}", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                            }
                            if (record != null) StatusBadge(label = record.status.replace("_", " "), tone = record.status)
                        }
                        if (isManagement) {
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("present" to "Present", "half_day" to "Half Day", "leave" to "Leave", "absent" to "Absent").forEach { (st, lbl) ->
                                    FilterChip(
                                        selected = record?.status == st,
                                        onClick = { onMarkAttendance(member, today, st, currentKathmanduTimeLabel()) },
                                        label = { Text(lbl) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChampagneGold, selectedLabelColor = ObsidianVoid),
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffWorkspaceScreen(
    actor: UserProfile,
    staff: List<StaffMember>,
    appointments: List<Appointment>,
    isNepali: Boolean,
    onUpdateAppointmentStatus: (Appointment, AppointmentStatus) -> Unit
) {
    val myStaff = remember(staff, actor) {
        staff.firstOrNull { it.id == actor.staffId || it.name.equals(actor.fullName, ignoreCase = true) }
    }
    val assigned = remember(appointments, myStaff, actor) {
        if (myStaff != null) appointments.filter { it.staffId == myStaff.id }
        else appointments.filter { it.staffName.equals(actor.fullName, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(actor.fullName, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Text(if (isNepali) actor.roleEnum.labelNe else actor.roleEnum.labelEn, style = MaterialTheme.typography.labelMedium, color = WarmGoldBright)
        }
        if (myStaff != null) {
            item {
                LuxuryCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Work Schedule", style = MaterialTheme.typography.titleMedium, color = WarmGoldBright)
                        Text("${myStaff.workDays} • ${myStaff.workHours}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                        Text(myStaff.specialty, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Assigned Appointments (${assigned.size})")
        }
        if (assigned.isEmpty()) {
            item {
                LuxuryEmptyState(icon = Icons.Rounded.WorkHistory, title = "No assigned bookings", subtitle = "Customer bookings assigned to you appear here in real time.")
            }
        } else {
            items(assigned, key = { it.id }) { appt ->
                LuxuryCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(appt.serviceName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text("${appt.customerName} • ${appt.dateKey} at ${formatTime12h(appt.timeSlot)}", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                            }
                            StatusBadge(label = appt.status, tone = appt.status)
                        }
                        if (appt.notes.isNotBlank()) {
                            Text("Note: ${appt.notes}", style = MaterialTheme.typography.bodySmall, color = WarmGoldBright)
                        }
                        if (appt.statusEnum in setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)) {
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onUpdateAppointmentStatus(appt, AppointmentStatus.COMPLETED) }) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                    Text(" Complete", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTransactionDialog(
    staff: List<StaffMember>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, String, String) -> Unit
) {
    var entryType by remember { mutableStateOf("income") }
    var category by remember { mutableStateOf("Salon Service") }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("cash") }
    var selectedStaff by remember { mutableStateOf(staff.firstOrNull()?.name.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = { Text("Record Income / Expense", color = IvoryText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("income" to "Income", "expense" to "Expense").forEach { (k, lbl) ->
                        FilterChip(selected = entryType == k, onClick = { entryType = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title / Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Amount (NPR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("cash", "esewa", "khalti", "fonepay", "card").forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.uppercase()) })
                    }
                }
                if (entryType == "income" && staff.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        staff.forEach { s ->
                            FilterChip(selected = selectedStaff == s.name, onClick = { selectedStaff = s.name }, label = { Text(s.name.substringBefore(" ")) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amount.toLongOrNull() ?: 0L
                if (title.isNotBlank() && amt > 0L) {
                    onSave(entryType, category, title, amt, method, if (entryType == "income") selectedStaff else "")
                }
            }) { Text("Save", color = WarmGoldBright, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = WarmStone) } }
    )
}
