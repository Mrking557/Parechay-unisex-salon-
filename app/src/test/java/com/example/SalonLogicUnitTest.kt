package com.example

import com.example.data.AccountStatus
import com.example.data.AppointmentStatus
import com.example.data.UserRole
import com.example.data.VipTier
import com.example.util.buildSlotLockKey
import com.example.util.formatNpr
import com.example.util.formatTime12h
import com.example.util.generateMembershipId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SalonLogicUnitTest {

    @Test
    fun formatNpr_formatsCurrencyCorrectly() {
        assertEquals("NPR 600", formatNpr(600L))
        assertEquals("NPR 2,500", formatNpr(2500L))
        assertEquals("NPR 1,25,000", formatNpr(125000L))
    }

    @Test
    fun buildSlotLockKey_sanitizesColonsAndSpaces() {
        val key = buildSlotLockKey("thomas bhantawa", "2026-12-25", "10:30")
        assertEquals("thomas_bhantawa_2026-12-25_10-30", key)
        assertTrue(key.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
    }

    @Test
    fun generateMembershipId_producesSixCharSuffix() {
        assertEquals("PUS-ABCDEF", generateMembershipId("abc-def-123"))
        assertEquals("PUS-AB8888", generateMembershipId("ab"))
    }

    @Test
    fun vipTier_mapsPointsThresholdsCorrectly() {
        assertEquals(VipTier.BRONZE, VipTier.forPoints(0L))
        assertEquals(VipTier.BRONZE, VipTier.forPoints(249L))
        assertEquals(VipTier.SILVER, VipTier.forPoints(250L))
        assertEquals(VipTier.GOLD, VipTier.forPoints(600L))
        assertEquals(VipTier.PLATINUM, VipTier.forPoints(1200L))
    }

    @Test
    fun roleAndStatusEnums_fallbackSafely() {
        assertEquals(UserRole.CUSTOMER, UserRole.fromKey("unknown_role"))
        assertEquals(UserRole.ADMIN, UserRole.fromKey("admin"))
        assertEquals(AccountStatus.PENDING, AccountStatus.fromKey(null))
        assertEquals(AppointmentStatus.CONFIRMED, AppointmentStatus.fromKey("confirmed"))
    }

    @Test
    fun formatTime12h_convertsAfternoonSlots() {
        val label = formatTime12h("14:30")
        assertTrue(label.contains("02:30"))
        assertFalse(label.isBlank())
    }
}
