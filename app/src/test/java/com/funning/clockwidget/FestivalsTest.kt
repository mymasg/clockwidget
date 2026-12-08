package com.funning.clockwidget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FestivalsTest {

    private fun festivals(year: Int, month: Int, day: Int) = Festivals.of(LocalDate.of(year, month, day))

    @Test
    fun ordinaryDayHasNone() {
        assertEquals(emptyList<String>(), festivals(2026, 12, 2))
    }

    @Test
    fun lunarFestivals() {
        assertEquals(listOf("腊八节"), festivals(2026, 1, 26))
        assertEquals(listOf("小年"), festivals(2026, 2, 10))
        assertEquals(listOf("春节"), festivals(2026, 2, 17))
        assertEquals(listOf("元宵节"), festivals(2026, 3, 3))
        assertEquals(listOf("端午节"), festivals(2026, 6, 19))
        assertEquals(listOf("七夕"), festivals(2026, 8, 19))
        assertEquals(listOf("中秋节"), festivals(2026, 9, 25))
        assertEquals(listOf("重阳节"), festivals(2026, 10, 18))
    }

    /** 腊月有 29 天和 30 天两种，除夕都是最后一天。 */
    @Test
    fun newYearsEve() {
        assertEquals(listOf("除夕"), festivals(2027, 2, 5))
        assertEquals(listOf("除夕"), festivals(2030, 2, 2))
        assertEquals(emptyList<String>(), festivals(2030, 2, 1))
    }

    /** 2023 年闰二月：二月初二是龙抬头，闰二月初二不是。 */
    @Test
    fun leapMonthDoesNotRepeatFestival() {
        assertEquals(listOf("龙抬头"), festivals(2023, 2, 21))
        assertEquals(emptyList<String>(), festivals(2023, 3, 23))
    }

    @Test
    fun solarFestivals() {
        assertEquals(listOf("元旦"), festivals(2027, 1, 1))
        assertEquals(listOf("劳动节"), festivals(2026, 5, 1))
        assertEquals(listOf("圣诞节"), festivals(2026, 12, 25))
    }

    /** 母亲节是五月第二个星期日，父亲节是六月第三个星期日。 */
    @Test
    fun floatingSundays() {
        assertEquals(emptyList<String>(), festivals(2026, 5, 3))
        assertEquals(listOf("母亲节"), festivals(2026, 5, 10))
        assertEquals(emptyList<String>(), festivals(2026, 6, 14))
        assertEquals(listOf("父亲节"), festivals(2026, 6, 21))
    }

    @Test
    fun lunarAndSolarOnTheSameDay() {
        assertEquals(listOf("中秋节", "国庆节"), festivals(2020, 10, 1))
    }
}
