package com.funning.clockwidget

import java.time.LocalDate

/**
 * 公历 → 农历月日，例如“十月廿四”“闰六月初一”。查表实现，覆盖农历 1901–2100 年。
 *
 * 没有用系统自带的 android.icu.util.ChineseCalendar：它靠天文公式估算朔日，
 * 朔日贴近零点时会差一天，例如把 2027-02-06（春节）算成腊月三十，之后整个正月都错。
 */
object LunarDate {

    private val MONTHS = arrayOf("正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊")
    private val DAY_PREFIXES = arrayOf("初", "十", "廿")
    private val DIGITS = arrayOf("一", "二", "三", "四", "五", "六", "七", "八", "九")

    /** 表里第一年（农历 1901 年）正月初一对应的公历日期。 */
    private val FIRST_DAY: Long = LocalDate.of(1901, 2, 19).toEpochDay()

    /**
     * 每个元素是一个农历年，从 1901 年起：
     * - 低 4 位：闰哪个月，0 表示没有闰月；
     * - 0x8000 >> (m - 1)：第 m 月是大月（30 天），否则小月（29 天）；
     * - 0x10000：闰月是大月。
     */
    private val YEARS = intArrayOf(
        0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2, 0x04ae0, // 1901-1910
        0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977, 0x04970, // 1911-1920
        0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970, 0x06566, // 1921-1930
        0x0d4a0, 0x0ea50, 0x16a95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950, 0x0d4a0, // 1931-1940
        0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557, 0x06ca0, // 1941-1950
        0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0, 0x0aea6, // 1951-1960
        0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0, 0x096d0, // 1961-1970
        0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6, 0x095b0, // 1971-1980
        0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570, 0x04af5, // 1981-1990
        0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x05ac0, 0x0ab60, 0x096d5, 0x092e0, 0x0c960, // 1991-2000
        0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5, 0x0a950, // 2001-2010
        0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930, 0x07954, // 2011-2020
        0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530, 0x05aa0, // 2021-2030
        0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45, 0x0b5a0, // 2031-2040
        0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0, 0x14b63, // 2041-2050
        0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0, 0x092e0, // 2051-2060
        0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4, 0x052d0, // 2061-2070
        0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0, 0x0b273, // 2071-2080
        0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160, 0x0e968, // 2081-2090
        0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252, 0x0d520, // 2091-2100
    )

    /** 农历的月和日；[isLeapMonth] 为 true 表示这个月是闰月。 */
    class Day(val month: Int, val day: Int, val isLeapMonth: Boolean)

    /** 指定公历日期的农历文字；超出表的范围（1901-02-19 至 2101-01-28）时返回 null。 */
    fun format(date: LocalDate): String? = of(date)?.let(::name)

    /** 指定公历日期的农历月日；超出表的范围时返回 null。 */
    fun of(date: LocalDate): Day? {
        var remaining = date.toEpochDay() - FIRST_DAY
        if (remaining < 0) return null

        for (year in YEARS) {
            val leapMonth = year and 0xF
            for (month in 1..12) {
                val days = if (year and (0x8000 shr (month - 1)) != 0) 30 else 29
                if (remaining < days) return Day(month, remaining.toInt() + 1, isLeapMonth = false)
                remaining -= days

                if (month == leapMonth) {
                    val leapDays = if (year and 0x10000 != 0) 30 else 29
                    if (remaining < leapDays) return Day(month, remaining.toInt() + 1, isLeapMonth = true)
                    remaining -= leapDays
                }
            }
        }
        return null
    }

    private fun name(lunar: Day): String {
        val dayName = when (lunar.day) {
            10 -> "初十"
            20 -> "二十"
            30 -> "三十"
            else -> DAY_PREFIXES[lunar.day / 10] + DIGITS[lunar.day % 10 - 1]
        }
        return (if (lunar.isLeapMonth) "闰" else "") + MONTHS[lunar.month - 1] + "月" + dayName
    }
}
