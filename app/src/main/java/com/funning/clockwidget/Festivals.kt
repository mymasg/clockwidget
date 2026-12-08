package com.funning.clockwidget

import java.time.DayOfWeek
import java.time.LocalDate

/** 某个公历日期当天的节日：农历传统节日 + 常见的公历节日。要增删节日，改下面两张表即可。 */
object Festivals {

    /** 农历节日，键是 月 * 100 + 日；闰月不算。除夕的日子不固定，在 [of] 里单独判断。 */
    private val LUNAR = mapOf(
        101 to "春节",
        115 to "元宵节",
        202 to "龙抬头",
        505 to "端午节",
        707 to "七夕",
        715 to "中元节",
        815 to "中秋节",
        909 to "重阳节",
        1208 to "腊八节",
        1223 to "小年",
    )

    /** 日期固定的公历节日，键是 月 * 100 + 日。 */
    private val SOLAR = mapOf(
        101 to "元旦",
        214 to "情人节",
        308 to "妇女节",
        312 to "植树节",
        501 to "劳动节",
        504 to "青年节",
        601 to "儿童节",
        701 to "建党节",
        801 to "建军节",
        910 to "教师节",
        1001 to "国庆节",
        1225 to "圣诞节",
    )

    /** 当天的节日名称，农历节日排在前面；没有节日时返回空列表。 */
    fun of(date: LocalDate): List<String> = listOfNotNull(lunarFestival(date), solarFestival(date))

    private fun lunarFestival(date: LocalDate): String? {
        val lunar = LunarDate.of(date) ?: return null
        if (!lunar.isLeapMonth) {
            LUNAR[lunar.month * 100 + lunar.day]?.let { return it }
        }
        // 除夕是正月初一的前一天，腊月有 29 天和 30 天两种，所以看“明天”而不是看日子。
        val tomorrow = LunarDate.of(date.plusDays(1)) ?: return null
        val isNewYearsEve = tomorrow.month == 1 && tomorrow.day == 1 && !tomorrow.isLeapMonth
        return if (isNewYearsEve) "除夕" else null
    }

    private fun solarFestival(date: LocalDate): String? {
        SOLAR[date.monthValue * 100 + date.dayOfMonth]?.let { return it }
        if (date.dayOfWeek != DayOfWeek.SUNDAY) return null
        // 当月的第几个星期日，从 1 数起。
        val sundayOfMonth = (date.dayOfMonth - 1) / 7 + 1
        return when {
            date.monthValue == 5 && sundayOfMonth == 2 -> "母亲节"
            date.monthValue == 6 && sundayOfMonth == 3 -> "父亲节"
            else -> null
        }
    }
}
