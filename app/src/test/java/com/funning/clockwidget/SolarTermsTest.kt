package com.funning.clockwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class SolarTermsTest {

    private fun term(year: Int, month: Int, day: Int) = SolarTerms.of(LocalDate.of(year, month, day))

    @Test
    fun termsOfOneYear() {
        assertEquals("立春", term(2026, 2, 4))
        assertEquals("雨水", term(2026, 2, 18))
        assertEquals("清明", term(2026, 4, 5))
        assertEquals("夏至", term(2026, 6, 21))
        assertEquals("大雪", term(2026, 12, 7))
        assertEquals("冬至", term(2026, 12, 22))
    }

    @Test
    fun ordinaryDayHasNone() {
        assertNull(term(2026, 12, 2))
        assertNull(term(2026, 12, 6))
        assertNull(term(2026, 12, 8))
    }

    /** 交节时刻贴近零点的几年，简化的天文公式在这里会差一天。 */
    @Test
    fun termCloseToMidnight() {
        assertEquals("小暑", term(2045, 7, 7))
        assertNull(term(2045, 7, 6))
        assertEquals("惊蛰", term(2047, 3, 6))
        assertEquals("春分", term(2051, 3, 20))
        assertNull(term(2051, 3, 21))
    }

    @Test
    fun tableRange() {
        assertNull(term(1900, 12, 22))
        assertEquals("小寒", term(1901, 1, 6))
        assertEquals("冬至", term(2100, 12, 22))
        assertNull(term(2101, 1, 5))
    }
}
