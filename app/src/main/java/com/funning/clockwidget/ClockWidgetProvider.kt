package com.funning.clockwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import android.widget.RemoteViews
import java.time.LocalDate
import java.util.Calendar

/**
 * 时间小组件。
 *
 * 时间和公历日期用 TextClock 显示：它由桌面进程自己刷新，不依赖本应用的后台，
 * 所以应用被系统清理后依然准确。
 *
 * 农历 TextClock 算不了，只能由本应用算好后推给桌面，一天只需要换一次。刷新时机：
 * 1. 系统零点发出的“日期已变”广播；
 * 2. 本应用自己约的零点闹钟。vivo 实测会在应用退到后台约 20 秒后把它清掉，
 *    所以在 vivo 上不能指望它，留着是给不清闹钟的系统用；
 * 3. 系统每 30 分钟一次的周期更新（兜底，见 clock_widget_info.xml）；
 * 4. 用户修改系统时间或时区。
 */
class ClockWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_LUNAR,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> refreshAll(context)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = buildViews(context)
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, views)
        }
        scheduleMidnightRefresh(context)
    }

    /** 最后一个组件被移除后，不再需要零点闹钟。 */
    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(refreshIntent(context))
    }

    private fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            onUpdate(context, manager, ids)
        }
    }

    private fun buildViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_clock)
        views.setTextViewText(R.id.lunar_date, lunarLine(context))
        views.setOnClickPendingIntent(R.id.widget_root, clickIntent(context))
        return views
    }

    /** 点击组件：优先打开系统闹钟，没有闹钟应用时退回到本应用主界面。 */
    private fun clickIntent(context: Context): PendingIntent {
        val alarms = Intent(AlarmClock.ACTION_SHOW_ALARMS)
        val target = if (alarms.resolveActivity(context.packageManager) != null) {
            alarms
        } else {
            Intent(context, MainActivity::class.java)
        }
        target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(
            context,
            0,
            target,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /**
     * 约一个下一个零点的闹钟。用不唤醒设备的 RTC：熄屏时不必为换农历把手机叫醒，
     * 过点的闹钟会在下次亮屏时立刻补发。
     */
    private fun scheduleMidnightRefresh(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val nextMidnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val pending = refreshIntent(context)

        val exactAllowed =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        if (exactAllowed) {
            alarms.setExact(AlarmManager.RTC, nextMidnight, pending)
        } else {
            // 没拿到精确闹钟权限时退而求其次：零点后 10 分钟内触发（系统允许的最小窗口）。
            alarms.setWindow(AlarmManager.RTC, nextMidnight, FALLBACK_WINDOW_MILLIS, pending)
        }
    }

    private fun refreshIntent(context: Context): PendingIntent {
        val intent = Intent(context, ClockWidgetProvider::class.java).setAction(ACTION_REFRESH_LUNAR)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val ACTION_REFRESH_LUNAR = "com.funning.clockwidget.action.REFRESH_LUNAR"
        const val FALLBACK_WINDOW_MILLIS = 10 * 60 * 1000L
    }
}

/**
 * 组件第三行的文字，例如“农历十月廿四”；当天是节日或节气时接在后面，如“农历冬月十四 冬至”。
 * 系统日期超出农历表的范围时留空。
 */
internal fun lunarLine(context: Context): String {
    val today = LocalDate.now()
    val lunar = LunarDate.format(today) ?: return ""
    val parts = mutableListOf(context.getString(R.string.widget_lunar_format, lunar))
    parts += Festivals.of(today)
    SolarTerms.of(today)?.let { parts += it }
    return parts.joinToString(" ")
}
