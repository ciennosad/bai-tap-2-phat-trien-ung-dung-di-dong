package com.example

import com.example.lunar.LunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarCalendarTest {

    @Test
    fun testDec31_2026_is23_11_BinhNgo_KyMao() {
        val lunar = LunarCalendar.convertSolar2Lunar(31, 12, 2026, 7.0)
        assertEquals(23, lunar.day)
        assertEquals(11, lunar.month)
        assertEquals(2026, lunar.year)
        assertFalse(lunar.isLeapMonth)
        assertEquals("Bính Ngọ", lunar.canChiYear)
        assertEquals("Kỷ Mão", lunar.canChiDay)
    }

    @Test
    fun testFeb06_2027_isTet_DinhMui() {
        val lunar = LunarCalendar.convertSolar2Lunar(6, 2, 2027, 7.0)
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertEquals(2027, lunar.year)
        assertFalse(lunar.isLeapMonth)
        assertEquals("Đinh Mùi", lunar.canChiYear)
        assertEquals("Giêng", lunar.monthName)
        assertEquals("Mùng 1 tháng Giêng năm Đinh Mùi", lunar.fullDisplayText)
    }

    @Test
    fun testLeapMonth_2025_SixthMonthLeap() {
        // 25/07/2025 dương lịch là mùng 1 tháng 6 nhuận năm Ất Tỵ
        val lunar = LunarCalendar.convertSolar2Lunar(25, 7, 2025, 7.0)
        assertEquals(1, lunar.day)
        assertEquals(6, lunar.month)
        assertEquals(2025, lunar.year)
        assertTrue(lunar.isLeapMonth)
        assertEquals("Ất Tỵ", lunar.canChiYear)
    }

    @Test
    fun testTet2026_isFeb17() {
        // Mùng 1 Tết Bính Ngọ là 17/02/2026
        val lunar = LunarCalendar.convertSolar2Lunar(17, 2, 2026, 7.0)
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertEquals(2026, lunar.year)
        assertFalse(lunar.isLeapMonth)
        assertEquals("Bính Ngọ", lunar.canChiYear)
    }
}
