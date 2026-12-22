package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppNotification
import com.example.data.LoyaltyEvent
import com.example.data.SalonConfig
import com.example.data.UserProfile
import com.example.data.Voucher
import com.example.ui.components.DigitalLoyaltyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.KpiTile
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.util.SalonText
import com.example.util.openWhatsApp

@Composable
fun LoyaltyScreen(
    profile: UserProfile,
    config: SalonConfig,
    events: List<LoyaltyEvent>,
    isNepali: Boolean
) {
    val text = SalonText(isNepali)
    val visitsToNext = (config.visitsForFreeHaircut - (profile.totalVisits % config.visitsForFreeHaircut.coerceAtLeast(1L)))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text.digitalMemberCard, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Text(
                text = if (isNepali) "हरेक भ्रमणमा पोइन्ट्स कमाउनुहोस् र पुरस्कार जित्नुहोस्" else "Earn points on every visit and unlock VIP rewards",
                style = MaterialTheme.typography.bodySmall,
                color = WarmStone
            )
        }
        item {
            DigitalLoyaltyCard(
                profile = profile,
                visitsForFreeHaircut = config.visitsForFreeHaircut,
                isNepali = isNepali
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = text.loyaltyPoints,
                    value = "${profile.loyaltyPoints}",
                    icon = Icons.Rounded.Stars,
                    modifier = Modifier.weight(1f),
                    subtitle = "+${config.pointsPerVisit}/visit"
                )
                KpiTile(
                    label = text.totalVisits,
                    value = "${profile.totalVisits}",
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    subtitle = "$visitsToNext to free cut"
                )
            }
        }
        item {
            LuxuryCard(highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Cake, contentDescription = null, tint = ChampagneGold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isNepali) "जन्मदिन विशेष पुरस्कार" else "Birthday VIP Reward",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = if (profile.birthDate.isNotBlank()) {
                                "Birthday registered (${profile.birthDate}) • Bonus ${config.birthdayBonusPoints} pts"
                            } else {
                                "Add your birth date in Profile to receive ${config.birthdayBonusPoints} bonus points."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmStone
                        )
                    }
                }
            }
        }
        item {
            SectionHeader(title = if (isNepali) "लोयल्टी इतिहास" else "Points & Rewards History")
        }
        if (events.isEmpty()) {
            item {
                LuxuryEmptyState(
                    icon = Icons.Rounded.Stars,
                    title = "No loyalty activity yet",
                    subtitle = "Points are added automatically after each completed salon visit."
                )
            }
        } else {
            items(events, key = { it.id }) { ev ->
                LuxuryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.description, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text(ev.eventType.replace("_", " ").uppercase(), style = MaterialTheme.typography.labelSmall, color = WarmStone)
                        }
                        Text(
                            text = if (ev.pointsDelta >= 0) "+${ev.pointsDelta} PTS" else "${ev.pointsDelta} PTS",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (ev.pointsDelta >= 0) EmeraldSuccess else CrimsonDanger
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OffersScreen(
    vouchers: List<Voucher>,
    isNepali: Boolean
) {
    val text = SalonText(isNepali)
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text.activeOffers, style = MaterialTheme.typography.displayMedium, color = IvoryText)
            Text(
                text = if (isNepali) "बुकिङको बेला कोड प्रयोग गरी छुट पाउनुहोस्" else "Apply any active code during online booking to save",
                style = MaterialTheme.typography.bodySmall,
                color = WarmStone
            )
        }
        val activeList = vouchers.filter { it.active }
        if (activeList.isEmpty()) {
            item {
                LuxuryEmptyState(
                    icon = Icons.Rounded.LocalOffer,
                    title = "No active promotions right now",
                    subtitle = "Check back soon for monthly salon offers and VIP birthday vouchers."
                )
            }
        } else {
            items(activeList, key = { it.id }) { v ->
                LuxuryCard(highlighted = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldContainer,
                                border = BorderStroke(1.dp, ChampagneGold)
                            ) {
                                Text(
                                    text = "${v.discountPercent}% OFF",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmGoldBright,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            StatusBadge(label = v.offerType, tone = "active")
                        }
                        Text(
                            text = if (isNepali) v.titleNe.ifBlank { v.titleEn } else v.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText
                        )
                        if (v.description.isNotBlank()) {
                            Text(v.description, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Valid until ${v.expiryDate}", style = MaterialTheme.typography.labelSmall, color = WarmStone)
                                Text("${v.redeemedCount}/${v.maxQuantity} used", style = MaterialTheme.typography.labelSmall, color = WarmGoldBright)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, GoldBorderSubtle),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(v.code))
                                        copiedCode = v.code
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(v.code, style = MaterialTheme.typography.labelLarge, color = WarmGoldBright, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        if (copiedCode == v.code) {
                            Text("Copied code ${v.code}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    isNepali: Boolean,
    onBack: () -> Unit,
    onMarkRead: (AppNotification) -> Unit
) {
    val text = SalonText(isNepali)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
            }
            Text(text.notifications, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    LuxuryEmptyState(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "All caught up",
                        subtitle = "Booking updates, approval alerts, and salon offers appear here."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { n ->
                    LuxuryCard(
                        highlighted = !n.read,
                        modifier = Modifier.clickable { onMarkRead(n) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = IvoryText, modifier = Modifier.weight(1f))
                                StatusBadge(label = n.notifType.replace("_", " "), tone = if (n.read) "completed" else "pending")
                            }
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    config: SalonConfig,
    isNepali: Boolean,
    isBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onSaveProfile: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val text = SalonText(isNepali)
    val context = LocalContext.current
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var birthDate by remember(profile.birthDate) { mutableStateOf(profile.birthDate) }
    var localPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localPhotoUri = uri.toString()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text.profile, style = MaterialTheme.typography.displayMedium, color = IvoryText)
                LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
            }
        }

        item {
            LuxuryCard(highlighted = true) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(92.dp)) {
                        val model = localPhotoUri ?: profile.photoUrl.takeIf { it.isNotBlank() }
                        if (model != null) {
                            AsyncImage(
                                model = model,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(GoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(44.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Choose photo", tint = ObsidianVoid, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(profile.fullName, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusBadge(
                        label = if (isNepali) profile.roleEnum.labelNe else profile.roleEnum.labelEn,
                        tone = "active"
                    )
                    if (localPhotoUri != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Preview updated on this device.",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGoldBright
                        )
                    }
                }
            }
        }

        item {
            LuxuryCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    )
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(text.fullName) },
                        colors = colors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' } },
                        label = { Text(text.mobileNumber) },
                        colors = colors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it },
                        label = { Text(text.birthdayOptional) },
                        colors = colors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldPrimaryButton(
                        text = if (isNepali) "प्रोफाइल सुरक्षित गर्नुहोस्" else "Save Profile",
                        enabled = !isBusy && fullName.trim().length >= 2 && phone.trim().length >= 7,
                        onClick = { onSaveProfile(fullName, phone, birthDate) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (config.whatsappNumber.isNotBlank()) {
            item {
                GoldOutlinedButton(
                    text = text.whatsappSupport,
                    icon = Icons.Rounded.Chat,
                    onClick = {
                        openWhatsApp(context, config.whatsappNumber, "Namaste Polite Unisex Salon, this is ${profile.fullName}.")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            GoldOutlinedButton(
                text = text.signOut,
                icon = Icons.AutoMirrored.Rounded.Logout,
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
            )
        }
    }
}
