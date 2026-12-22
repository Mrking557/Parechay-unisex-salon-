package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.data.AccountStatus
import com.example.data.BOOTSTRAP_ADMIN_EMAIL
import com.example.data.SalonConfig
import com.example.data.UserProfile
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.WarmGoldBright
import com.example.ui.theme.WarmStone
import com.example.ui.theme.WhatsAppGreen
import com.example.util.SalonText
import com.example.util.openWhatsApp

@Composable
fun AuthScreen(
    isNepali: Boolean,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val text = SalonText(isNepali)
    var authError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Full-bleed luxury salon interior hero backdrop
        Image(
            painter = painterResource(id = R.drawable.img_salon_hero_1797957319545),
            contentDescription = "Polite Unisex Salon luxury interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.55f),
                        0.32f to ObsidianVoid.copy(alpha = 0.85f),
                        0.56f to ObsidianVoid,
                        1f to ObsidianVoid
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, GoldBorderSubtle)
                ) {
                    Text(
                        text = "NPR • ASIA/KATHMANDU",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGoldBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(top = 120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF0D0B07)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_salon_1797957316533),
                        contentDescription = "Polite Unisex Salon crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = text.brandName,
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmGoldBright,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = text.tagline.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmStone,
                    letterSpacing = 2.4.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                GoldDivider(modifier = Modifier.padding(horizontal = 32.dp))
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = text.welcomeTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = text.welcomeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmStone,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))

                LuxuryCard(highlighted = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isNepali) "सुरक्षित क्लाउड साइन-इन" else "Verified Cloud Sign-In",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGoldBright
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        GoogleSignInButton(
                            label = text.signInGoogle,
                            onAuthSuccess = {
                                authError = null
                                onAuthSuccess()
                            },
                            onAuthError = { msg -> authError = msg }
                        )
                        if (!authError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonDanger,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isNepali) {
                                "नयाँ ग्राहक दर्ता प्रशासक राज ठाकुरको स्वीकृति पछि सक्रिय हुन्छ।"
                            } else {
                                "New customer accounts are reviewed and approved by Owner Raj Thakur before booking."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmStone,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Real-time cloud sync • Online Booking • VIP Loyalty Card",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmStone.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RegistrationScreen(
    defaultName: String,
    email: String,
    photoUrl: String,
    isNepali: Boolean,
    isBusy: Boolean,
    onToggleLanguage: () -> Unit,
    onSubmit: (fullName: String, phone: String, birthDate: String) -> Unit,
    onSignOut: () -> Unit
) {
    val text = SalonText(isNepali)
    val isAdminEmail = email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    var fullName by remember(defaultName) {
        mutableStateOf(if (isAdminEmail && defaultName.isBlank()) "Raj Thakur" else defaultName)
    }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = GoldBorderSubtle,
        focusedLabelColor = WarmGoldBright,
        unfocusedLabelColor = WarmStone,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        cursorColor = ChampagneGold
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text.brandName, style = MaterialTheme.typography.labelMedium, color = WarmGoldBright)
            LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
        }
        Spacer(modifier = Modifier.height(28.dp))
        Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
            StatusBadge(
                label = if (isAdminEmail) "Owner Setup" else "Customer Registration",
                tone = if (isAdminEmail) "approved" else "pending"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isAdminEmail) "Initialize Owner Account" else text.registerTitle,
                style = MaterialTheme.typography.displayMedium,
                color = IvoryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isAdminEmail) {
                    "Signed in as verified owner $email. Complete your official contact profile to open the central Admin Dashboard."
                } else text.registerSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmStone
            )
            Spacer(modifier = Modifier.height(24.dp))

            LuxuryCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; localError = null },
                        label = { Text(text.fullName) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ChampagneGold) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' }; localError = null },
                        label = { Text(text.mobileNumber) },
                        placeholder = { Text("98XXXXXXXX", color = WarmStone.copy(alpha = 0.5f)) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = ChampagneGold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                    )
                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it },
                        label = { Text(text.birthdayOptional) },
                        placeholder = { Text("1998-05-14", color = WarmStone.copy(alpha = 0.5f)) },
                        leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null, tint = ChampagneGold) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_dob_input")
                    )
                    if (!localError.isNullOrBlank()) {
                        Text(text = localError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CrimsonDanger)
                    }
                    GoldPrimaryButton(
                        text = if (isAdminEmail) "Launch Admin Dashboard" else text.submitApproval,
                        enabled = !isBusy,
                        onClick = {
                            if (fullName.trim().length < 2) {
                                localError = "Please enter your full name."
                            } else if (phone.trim().length < 7) {
                                localError = "Please enter a valid Nepal mobile number."
                            } else {
                                onSubmit(fullName.trim(), phone.trim(), birthDate.trim())
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("reg_submit_button")
                    )
                    if (isBusy) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            GoldOutlinedButton(
                text = text.signOut,
                onClick = onSignOut,
                icon = Icons.AutoMirrored.Rounded.Logout,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ApprovalGateScreen(
    profile: UserProfile,
    config: SalonConfig,
    isNepali: Boolean,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit
) {
    val text = SalonText(isNepali)
    val context = LocalContext.current
    val isPending = profile.statusEnum == AccountStatus.PENDING
    val isSuspended = profile.statusEnum == AccountStatus.SUSPENDED
    val accent = if (isPending) AmberPending else CrimsonDanger
    val icon = if (isPending) Icons.Rounded.HourglassTop else Icons.Rounded.Block
    val title = when (profile.statusEnum) {
        AccountStatus.PENDING -> text.pendingTitle
        AccountStatus.SUSPENDED -> text.suspendedTitle
        else -> text.rejectedTitle
    }
    val desc = when (profile.statusEnum) {
        AccountStatus.PENDING -> text.pendingBody
        AccountStatus.SUSPENDED -> if (isNepali) {
            "तपाईंको खाता अस्थायी रूपमा रोकिएको छ। कृपया सैलुन प्रशासकसँग सम्पर्क गर्नुहोस्।"
        } else {
            "Your salon account is temporarily suspended. Please contact administrator Raj Thakur for assistance."
        }
        else -> if (isNepali) {
            "तपाईंको दर्ता अस्वीकृत भएको छ। थप जानकारीको लागि सैलुनमा सम्पर्क गर्नुहोस्।"
        } else {
            "Your registration request was declined. Please reach out to the salon administrator."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text.brandName, style = MaterialTheme.typography.labelMedium, color = WarmGoldBright)
            LanguageToggleChip(label = text.languageLabel, onToggle = onToggleLanguage)
        }

        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            StatusBadge(label = profile.status, tone = profile.status)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.displayMedium, color = IvoryText, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = WarmStone, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))

            LuxuryCard(highlighted = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text.fullName, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        Text(profile.fullName, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text.mobileNumber, style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        Text(profile.phone, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Member ID", style = MaterialTheme.typography.bodySmall, color = WarmStone)
                        Text(profile.membershipId, style = MaterialTheme.typography.titleSmall, color = WarmGoldBright)
                    }
                    if (isPending) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "This screen automatically unlocks once approved.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGoldBright
                            )
                        }
                    }
                }
            }

            if (config.whatsappNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = WhatsAppGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlinedButton(
                        text = text.whatsappSupport,
                        icon = Icons.Rounded.Chat,
                        onClick = {
                            openWhatsApp(
                                context,
                                config.whatsappNumber,
                                "Namaste Raj Thakur, I just registered on Polite Unisex Salon (${profile.fullName}, ${profile.phone}) and would like account approval."
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        GoldOutlinedButton(
            text = text.signOut,
            icon = Icons.AutoMirrored.Rounded.Logout,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp)
        )
    }
}
