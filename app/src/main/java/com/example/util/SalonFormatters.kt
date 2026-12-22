package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val KATHMANDU_TZ: TimeZone = TimeZone.getTimeZone("Asia/Kathmandu")

fun formatNpr(amount: Long): String {
    val negative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val formatted = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        "$groupedRest,$lastThree"
    }
    return if (negative) "-NPR $formatted" else "NPR $formatted"
}

fun todayDateKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = KATHMANDU_TZ
    return sdf.format(Date())
}

fun currentMonthKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    sdf.timeZone = KATHMANDU_TZ
    return sdf.format(Date())
}

fun currentKathmanduTimeLabel(): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.US)
    sdf.timeZone = KATHMANDU_TZ
    return sdf.format(Date())
}

fun nextDays(count: Int = 14): List<Pair<String, String>> {
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = KATHMANDU_TZ }
    val labelFmt = SimpleDateFormat("EEE\ndd MMM", Locale.US).apply { timeZone = KATHMANDU_TZ }
    val cal = Calendar.getInstance(KATHMANDU_TZ)
    return (0 until count).map { offset ->
        if (offset > 0) cal.add(Calendar.DAY_OF_YEAR, 1)
        keyFmt.format(cal.time) to labelFmt.format(cal.time)
    }
}

val SALON_TIME_SLOTS: List<String> = listOf(
    "09:00", "09:45", "10:30", "11:15", "12:00",
    "13:00", "13:45", "14:30", "15:15", "16:00",
    "16:45", "17:30", "18:15", "19:00"
)

fun buildSlotLockKey(staffId: String, dateKey: String, timeSlot: String): String {
    return "${staffId}_${dateKey}_${timeSlot}".replace(":", "-").replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
}

fun formatTime12h(timeSlot24: String): String {
    val inFmt = SimpleDateFormat("HH:mm", Locale.US)
    val outFmt = SimpleDateFormat("hh:mm a", Locale.US)
    return try {
        val d = inFmt.parse(timeSlot24)
        if (d != null) outFmt.format(d) else timeSlot24
    } catch (_: Exception) {
        timeSlot24
    }
}

fun openWhatsApp(context: Context, phoneDigits: String, message: String) {
    val cleaned = phoneDigits.filter { it.isDigit() }
    val target = if (cleaned.startsWith("977")) cleaned else if (cleaned.length == 10) "977$cleaned" else cleaned
    val url = "https://wa.me/$target?text=${Uri.encode(message)}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

fun shareTextReport(context: Context, title: String, content: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, title))
    }
}

fun generateMembershipId(uid: String): String {
    val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
    val suffix = if (clean.length >= 6) clean.take(6) else clean.padEnd(6, '8')
    return "PUS-$suffix"
}

data class SalonText(val isNepali: Boolean) {
    private fun pick(en: String, ne: String): String = if (isNepali) ne else en

    val brandName get() = "POLITE UNISEX SALON"
    val tagline get() = pick("Your Style, Our Priority", "तपाईंको स्टाइल, हाम्रो प्राथमिकता")
    val signInGoogle get() = pick("Sign in with Google", "गुगलबाट साइन इन गर्नुहोस्")
    val welcomeTitle get() = pick("Refined Luxury Care", "उत्कृष्ट लक्जरी सैलुन सेवा")
    val welcomeSubtitle get() = pick(
        "Book appointments effortlessly, unlock VIP loyalty rewards, and experience Kathmandu's smart salon.",
        "सजिलै अपोइन्टमेन्ट बुक गर्नुहोस्, भीआईपी लोयल्टी पुरस्कार पाउनुहोस् र स्मार्ट सैलुन अनुभव गर्नुहोस्।"
    )
    val registerTitle get() = pick("Complete Registration", "दर्ता पूरा गर्नुहोस्")
    val registerSubtitle get() = pick(
        "Your request is sent directly to the salon administrator for secure approval before booking.",
        "बुकिङ खुल्नुअघि तपाईंको अनुरोध सुरक्षित स्वीकृतिको लागि सैलुन प्रशासककहाँ पठाइन्छ।"
    )
    val fullName get() = pick("Full Name", "पूरा नाम")
    val mobileNumber get() = pick("Mobile Number (+977)", "मोबाइल नम्बर (+977)")
    val birthdayOptional get() = pick("Date of Birth (Optional, YYYY-MM-DD)", "जन्म मिति (ऐच्छिक, YYYY-MM-DD)")
    val submitApproval get() = pick("Submit for Admin Approval", "स्वीकृतिको लागि पठाउनुहोस्")
    val pendingTitle get() = pick("Approval Pending", "स्वीकृति पर्खाइमा")
    val pendingBody get() = pick(
        "Thank you for registering with Polite Unisex Salon. Administrator Raj Thakur has been notified and will approve your account shortly.",
        "पोलाइट युनिसेक्स सैलुनमा दर्ता गर्नुभएकोमा धन्यवाद। प्रशासक राज ठाकुरलाई सूचना पठाइएको छ र चाँडै स्वीकृति हुनेछ।"
    )
    val suspendedTitle get() = pick("Account Restricted", "खाता रोकिएको छ")
    val rejectedTitle get() = pick("Registration Declined", "दर्ता अस्वीकृत")
    val home get() = pick("Home", "गृह")
    val book get() = pick("Book", "बुक")
    val loyalty get() = pick("Loyalty", "लोयल्टी")
    val offers get() = pick("Offers", "अफर")
    val profile get() = pick("Profile", "प्रोफाइल")
    val dashboard get() = pick("Dashboard", "ड्यासबोर्ड")
    val approvals get() = pick("Customers", "ग्राहक")
    val bookings get() = pick("Bookings", "बुकिङ")
    val finance get() = pick("Finance", "आम्दानी/खर्च")
    val team get() = pick("Team", "टोली")
    val schedule get() = pick("Schedule", "तालिका")
    val signOut get() = pick("Sign Out", "साइन आउट")
    val whatsappSupport get() = pick("WhatsApp Support", "ह्वाट्सएप सम्पर्क")
    val bookAppointment get() = pick("Book Appointment", "अपोइन्टमेन्ट बुक गर्नुहोस्")
    val selectService get() = pick("1. Select Service", "१. सेवा छान्नुहोस्")
    val selectStaff get() = pick("2. Choose Specialist", "२. विशेषज्ञ छान्नुहोस्")
    val selectDate get() = pick("3. Select Date", "३. मिति छान्नुहोस्")
    val selectTime get() = pick("4. Select Time Slot", "४. समय छान्नुहोस्")
    val confirmBooking get() = pick("Confirm Booking", "बुकिङ निश्चित गर्नुहोस्")
    val estimatedTotal get() = pick("Estimated Total", "अनुमानित जम्मा")
    val digitalMemberCard get() = pick("Digital Membership Card", "डिजिटल सदस्यता कार्ड")
    val loyaltyPoints get() = pick("Loyalty Points", "लोयल्टी पोइन्ट्स")
    val totalVisits get() = pick("Total Visits", "जम्मा भ्रमण")
    val freeHaircutProgress get() = pick("Free Haircut Progress", "निःशुल्क हेयरकट प्रगति")
    val notifications get() = pick("Notifications", "सूचनाहरू")
    val myAppointments get() = pick("My Appointments", "मेरो अपोइन्टमेन्ट")
    val cancel get() = pick("Cancel", "रद्द गर्नुहोस्")
    val approve get() = pick("Approve", "स्वीकृत")
    val reject get() = pick("Reject", "अस्वीकृत")
    val suspend get() = pick("Suspend", "निलम्बन")
    val reactivate get() = pick("Reactivate", "पुनः सक्रिय")
    val remove get() = pick("Remove", "हटाउनुहोस्")
    val markComplete get() = pick("Complete", "सम्पन्न")
    val confirm get() = pick("Confirm", "निश्चित")
    val languageLabel get() = pick("नेपाली", "English")
    val ourTeam get() = pick("Signature Specialists", "हाम्रा विशेषज्ञ टोली")
    val featuredServices get() = pick("Curated Services", "विशेष सेवाहरू")
    val activeOffers get() = pick("Monthly Offers & Vouchers", "मासिक अफर र भौचर")
    val exportReport get() = pick("Export Report", "रिपोर्ट सेयर")
    val addTransaction get() = pick("Record Entry", "लेखा थप्नुहोस्")
    val recordAttendance get() = pick("Staff Attendance", "कर्मचारी हाजिरी")
    val saveSettings get() = pick("Save Settings", "सेटिङ सुरक्षित")
    val seedSalonData get() = pick("Initialize Team & Services", "टोली र सेवा लोड गर्नुहोस्")
}
