package com.funning.clockwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class LunarDateTest {

    private fun lunar(year: Int, month: Int, day: Int) = LunarDate.format(LocalDate.of(year, month, day))

    @Test
    fun ordinaryDay() {
        assertEquals("十月廿四", lunar(2026, 12, 2))
    }

    @Test
    fun yearBoundary() {
        assertEquals("腊月廿九", lunar(2027, 2, 5))
        assertEquals("正月初一", lunar(2026, 2, 17))
    }

    /** 朔日贴近零点的两年，系统自带的 ChineseCalendar 在这里会差一天。 */
    @Test
    fun newMoonCloseToMidnight() {
        assertEquals("正月初一", lunar(2027, 2, 6))
        assertEquals("腊月三十", lunar(2030, 2, 2))
        assertEquals("正月初一", lunar(2030, 2, 3))
    }

    @Test
    fun leapMonth() {
        assertEquals("六月三十", lunar(2025, 7, 24))
        assertEquals("闰六月初一", lunar(2025, 7, 25))
        assertEquals("闰六月廿九", lunar(2025, 8, 22))
        assertEquals("七月初一", lunar(2025, 8, 23))
    }

    @Test
    fun leapEleventhMonth() {
        assertEquals("冬月三十", lunar(2033, 12, 21))
        assertEquals("闰冬月初一", lunar(2033, 12, 22))
        assertEquals("闰冬月廿九", lunar(2034, 1, 19))
        assertEquals("腊月初一", lunar(2034, 1, 20))
    }

    @Test
    fun tableRange() {
        assertNull(lunar(1901, 2, 18))
        assertEquals("正月初一", lunar(1901, 2, 19))
        assertEquals("腊月廿九", lunar(2101, 1, 28))
        assertNull(lunar(2101, 1, 29))
    }
}
