package com.example.data

object SalonSeedData {

    val defaultStaff: List<Pair<String, StaffMember>> = listOf(
        "raj_thakur" to StaffMember(
            name = "Raj Thakur",
            roleTitleEn = "Salon Administrator / Owner",
            roleTitleNe = "प्रशासक / सञ्चालक",
            roleKey = UserRole.ADMIN.key,
            specialty = "Signature Styling & Salon Leadership",
            workDays = "Sun – Sat",
            workHours = "08:30 AM – 08:00 PM",
            bookable = true,
            rating = 5.0,
            completedCount = 0L
        ),
        "thomas_bhantawa" to StaffMember(
            name = "Thomas Bhantawa",
            roleTitleEn = "Assistant Hairstylist",
            roleTitleNe = "सहायक हेयरस्टाइलिस्ट",
            roleKey = UserRole.STYLIST.key,
            specialty = "Precision Cuts, Fades & Hair Coloring",
            workDays = "Sun – Fri",
            workHours = "09:00 AM – 07:00 PM",
            bookable = true,
            rating = 4.9,
            completedCount = 0L
        ),
        "sara_lamichhane" to StaffMember(
            name = "Sara Lamichhane",
            roleTitleEn = "Assistant Beautician",
            roleTitleNe = "सहायक ब्युटिसियन",
            roleKey = UserRole.BEAUTICIAN.key,
            specialty = "Facials, Bridal Makeup, Threading & Skin Care",
            workDays = "Sun – Fri",
            workHours = "09:30 AM – 07:00 PM",
            bookable = true,
            rating = 4.9,
            completedCount = 0L
        ),
        "surya_gurung" to StaffMember(
            name = "Surya Gurung",
            roleTitleEn = "Manager",
            roleTitleNe = "प्रबन्धक",
            roleKey = UserRole.MANAGER.key,
            specialty = "Daily Operations, Guest Care & Quality Control",
            workDays = "Sun – Sat",
            workHours = "08:30 AM – 08:00 PM",
            bookable = false,
            rating = 5.0,
            completedCount = 0L
        ),
        "anish_subedi" to StaffMember(
            name = "Anish Subedi",
            roleTitleEn = "CEO",
            roleTitleNe = "प्रमुख कार्यकारी अधिकृत (सीईओ)",
            roleKey = UserRole.CEO.key,
            specialty = "Executive Strategy & Brand Excellence",
            workDays = "Mon – Fri",
            workHours = "10:00 AM – 06:00 PM",
            bookable = false,
            rating = 5.0,
            completedCount = 0L
        )
    )

    val defaultServices: List<Pair<String, SalonService>> = listOf(
        "svc_exec_cut" to SalonService(
            nameEn = "Executive Haircut & Wash",
            nameNe = "कार्यकारी हेयरकट र वास",
            category = ServiceCategory.HAIR.key,
            priceNpr = 600L,
            durationMinutes = 45L,
            descriptionEn = "Tailored unisex cut, clarifying shampoo, scalp massage, and styling finish.",
            descriptionNe = "तपाईंको अनुहार अनुसार आधुनिक हेयरकट, स्याम्पु, हेड मसाज र स्टाइलिङ।"
        ),
        "svc_signature_beard" to SalonService(
            nameEn = "Royal Beard Sculpt & Hot Towel",
            nameNe = "रोयल दाह्री ट्रिम र हट टावेल",
            category = ServiceCategory.BEARD.key,
            priceNpr = 400L,
            durationMinutes = 30L,
            descriptionEn = "Precision razor detailing, steam towel therapy, and nourishing beard oil.",
            descriptionNe = "रेजर सेपिङ, हट टावेल थेरापी र बियर्ड आयल केयर।"
        ),
        "svc_gold_facial" to SalonService(
            nameEn = "24K Gold Radiance Facial",
            nameNe = "२४ क्यारेट गोल्ड फेसियल",
            category = ServiceCategory.SKIN.key,
            priceNpr = 2500L,
            durationMinutes = 75L,
            descriptionEn = "Deep pore detox, exfoliation, gold collagen mask, and luminous glow serum.",
            descriptionNe = "गहिरो क्लिन्जिङ, गोल्ड कोलाजेन मास्क र चम्किलो छालाको लागि ग्लो सिरम।"
        ),
        "svc_keratin" to SalonService(
            nameEn = "Luxury Keratin Hair Spa",
            nameNe = "लक्जरी केराटिन हेयर स्पा",
            category = ServiceCategory.SPA.key,
            priceNpr = 3500L,
            durationMinutes = 90L,
            descriptionEn = "Restorative keratin infusion for silky, frizz-free strength and shine.",
            descriptionNe = "कपाललाई चम्किलो, मुलायम र बलियो बनाउने विशेष केराटिन उपचार।"
        ),
        "svc_bridal_glam" to SalonService(
            nameEn = "Signature Bridal / Party Glam",
            nameNe = "ब्राइडल तथा पार्टी मेकअप",
            category = ServiceCategory.BRIDAL.key,
            priceNpr = 4500L,
            durationMinutes = 120L,
            descriptionEn = "HD luxury makeup, draping consultation, and long-wear editorial hairstyling.",
            descriptionNe = "एचडी लक्जरी मेकअप, हेयरस्टाइल र विशेष अवसरको लागि तयार।"
        ),
        "svc_gel_mani" to SalonService(
            nameEn = "Luxury Gel Manicure & Care",
            nameNe = "लक्जरी जेल मेनिक्योर",
            category = ServiceCategory.NAILS.key,
            priceNpr = 1200L,
            durationMinutes = 50L,
            descriptionEn = "Cuticle care, shaping, buff, massage, and high-gloss gel lacquer.",
            descriptionNe = "नङ सेपिङ, क्युटिकल केयर, मसाज र जेल पोलिस।"
        ),
        "svc_hair_color" to SalonService(
            nameEn = "Global Hair Color & Gloss",
            nameNe = "ग्लोबल हेयर कलर र ग्लस",
            category = ServiceCategory.HAIR.key,
            priceNpr = 2800L,
            durationMinutes = 90L,
            descriptionEn = "Ammonia-free bespoke color treatment with protective gloss sealing.",
            descriptionNe = "अमोनिया-फ्री प्रीमियम हेयर कलर र सुरक्षात्मक ग्लस।"
        )
    )
}
