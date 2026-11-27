package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.local.NoorDatabase
import com.example.data.local.NoorPreferencesDataStore
import com.example.data.model.DailyPrayerTimes
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

private val authenticShortReminders = listOf(
    "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
    "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
    "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
    "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
    "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
    "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
    "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
    "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ"
)

class NoorReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_MARK_DHIKR_READ -> {
                val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
                NoorNotificationHelper.cancelNotification(context, notifId)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = NoorDatabase.getInstance(context)
                        val firstTasbih = db.tasbihDao().observeAllItems().first().firstOrNull()
                        if (firstTasbih != null) {
                            val app = context.applicationContext as? com.example.NoorApplication
                            if (app != null) {
                                app.repository.recordTasbihTap(firstTasbih)
                            } else {
                                db.tasbihDao().update(
                                    firstTasbih.copy(
                                        todayCount = firstTasbih.todayCount + 1,
                                        totalCount = firstTasbih.totalCount + 1
                                    )
                                )
                            }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
                return
            }

            ACTION_DISMISS_PRAYER_ALARM -> {
                val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 2055)
                NoorNotificationHelper.cancelNotification(context, notifId)
                return
            }
        }

        val type = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_DHIKR
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = NoorPreferencesDataStore(context).settingsFlow.first()
                if (!settings.notificationsEnabled) return@launch

                val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val inQuiet = type != TYPE_PRAYER &&
                    settings.quietHoursEnabled &&
                    isInQuietHours(currentHour, settings.quietStartHour, settings.quietEndHour)

                when (type) {
                    TYPE_DHIKR -> {
                        if (!inQuiet) {
                            val phrase = authenticShortReminders.random()
                            NoorNotificationHelper.showNotification(
                                context = context,
                                channelId = NoorNotificationHelper.CHANNEL_DHIKR,
                                notificationId = 1001,
                                title = "منبه الذكر • رواء القرآن",
                                body = phrase
                            )
                        }
                        NoorReminderScheduler.scheduleNextDhikrAlarm(
                            context = context,
                            intervalMinutes = settings.dhikrIntervalMinutes
                        )
                    }

                    TYPE_MORNING -> {
                        if (!inQuiet && settings.morningEveningAdhkarAlert) {
                            NoorNotificationHelper.showNotification(
                                context = context,
                                channelId = NoorNotificationHelper.CHANNEL_DHIKR,
                                notificationId = 1002,
                                title = "أذكار الصباح • رواء القرآن",
                                body = "حافظ على حصنك اليومي بقراءة أذكار الصباح المباركة."
                            )
                        }
                        if (settings.morningEveningAdhkarAlert) {
                            NoorReminderScheduler.scheduleDailyAt(
                                context,
                                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager,
                                1002,
                                TYPE_MORNING,
                                6,
                                30
                            )
                        }
                    }

                    TYPE_EVENING -> {
                        if (!inQuiet && settings.morningEveningAdhkarAlert) {
                            NoorNotificationHelper.showNotification(
                                context = context,
                                channelId = NoorNotificationHelper.CHANNEL_DHIKR,
                                notificationId = 1003,
                                title = "أذكار المساء • رواء القرآن",
                                body = "وقت أذكار المساء، طمئن قلبك بذكر الله."
                            )
                        }
                        if (settings.morningEveningAdhkarAlert) {
                            NoorReminderScheduler.scheduleDailyAt(
                                context,
                                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager,
                                1003,
                                TYPE_EVENING,
                                16,
                                45
                            )
                        }
                    }

                    TYPE_WIRD -> {
                        if (!inQuiet && settings.dailyWirdAlertEnabled) {
                            NoorNotificationHelper.showNotification(
                                context = context,
                                channelId = NoorNotificationHelper.CHANNEL_DHIKR,
                                notificationId = 1004,
                                title = "وردك اليومي من رواء القرآن",
                                body = "لا تنسَ وردك اليومي (${settings.dailyQuranPagesGoal} صفحات) لتواصل رحلة الختمة."
                            )
                        }
                        if (settings.dailyWirdAlertEnabled) {
                            NoorReminderScheduler.scheduleDailyAt(
                                context,
                                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager,
                                1004,
                                TYPE_WIRD,
                                20,
                                30
                            )
                        }
                    }

                    TYPE_PRAYER -> if (settings.prayerAlertsEnabled) {
                        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
                        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
                        NoorNotificationHelper.showNotification(
                            context = context,
                            channelId = NoorNotificationHelper.CHANNEL_PRAYER,
                            notificationId = 2000 + (prayerName.hashCode() and 0xFF),
                            title = "منبه الصلاة • حان وقت صلاة $prayerName",
                            body = "حيّ على الصلاة ($prayerTime) • رواء القرآن يذكّرك بموعد الصلاة."
                        )
                        val times = PrayerTimeCalculator.calculate(
                            latitude = settings.latitude,
                            longitude = settings.longitude,
                            timezoneId = settings.timezoneId,
                            methodId = settings.calculationMethodId,
                            cityLabel = settings.customCityName
                        )
                        NoorReminderScheduler.schedulePrayerAlarms(context, true, times)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun isInQuietHours(hour: Int, start: Int, end: Int): Boolean {
        return if (start <= end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }

    companion object {
        const val ACTION_MARK_DHIKR_READ = "com.example.action.MARK_DHIKR_READ"
        const val ACTION_DISMISS_PRAYER_ALARM = "com.example.action.DISMISS_PRAYER_ALARM"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val TYPE_DHIKR = "dhikr"
        const val TYPE_MORNING = "morning"
        const val TYPE_EVENING = "evening"
        const val TYPE_WIRD = "wird"
        const val TYPE_PRAYER = "prayer"
    }
}

class NoorBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = NoorPreferencesDataStore(context).settingsFlow.first()
                NoorReminderScheduler.scheduleSmartReminders(
                    context = context,
                    enabled = settings.notificationsEnabled,
                    intervalMinutes = settings.dhikrIntervalMinutes,
                    morningEveningEnabled = settings.morningEveningAdhkarAlert,
                    wirdEnabled = settings.dailyWirdAlertEnabled
                )
                val times = PrayerTimeCalculator.calculate(
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timezoneId = settings.timezoneId,
                    methodId = settings.calculationMethodId,
                    cityLabel = settings.customCityName
                )
                NoorReminderScheduler.schedulePrayerAlarms(
                    context = context,
                    enabled = settings.notificationsEnabled && settings.prayerAlertsEnabled,
                    prayerTimes = times
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object NoorReminderScheduler {

    fun hasExactAlarmPermission(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleSmartReminders(
        context: Context,
        enabled: Boolean,
        intervalMinutes: Int,
        morningEveningEnabled: Boolean,
        wirdEnabled: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        cancelAlarm(context, alarmManager, 1001, NoorReminderReceiver.TYPE_DHIKR)
        cancelAlarm(context, alarmManager, 1002, NoorReminderReceiver.TYPE_MORNING)
        cancelAlarm(context, alarmManager, 1003, NoorReminderReceiver.TYPE_EVENING)
        cancelAlarm(context, alarmManager, 1004, NoorReminderReceiver.TYPE_WIRD)

        if (!enabled) return

        scheduleNextDhikrAlarm(context, intervalMinutes)

        if (morningEveningEnabled) {
            scheduleDailyAt(context, alarmManager, 1002, NoorReminderReceiver.TYPE_MORNING, 6, 30)
            scheduleDailyAt(context, alarmManager, 1003, NoorReminderReceiver.TYPE_EVENING, 16, 45)
        }

        if (wirdEnabled) {
            scheduleDailyAt(context, alarmManager, 1004, NoorReminderReceiver.TYPE_WIRD, 20, 30)
        }
    }

    fun scheduleNextDhikrAlarm(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intervalMs = intervalMinutes.coerceAtLeast(15) * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMs
        val dhikrPi = buildPendingIntent(context, 1001, NoorReminderReceiver.TYPE_DHIKR)
        scheduleExactOrIdle(alarmManager, triggerAt, dhikrPi)
    }

    fun schedulePrayerAlarms(
        context: Context,
        enabled: Boolean,
        prayerTimes: DailyPrayerTimes
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prayers = listOf(
            2101 to ("الفجر" to prayerTimes.fajr),
            2102 to ("الظهر" to prayerTimes.dhuhr),
            2103 to ("العصر" to prayerTimes.asr),
            2104 to ("المغرب" to prayerTimes.maghrib),
            2105 to ("العشاء" to prayerTimes.isha)
        )
        prayers.forEach { (reqCode, pair) ->
            val (name, timeStr) = pair
            val intent = Intent(context, NoorReminderReceiver::class.java).apply {
                putExtra(NoorReminderReceiver.EXTRA_TYPE, NoorReminderReceiver.TYPE_PRAYER)
                putExtra(NoorReminderReceiver.EXTRA_PRAYER_NAME, name)
                putExtra(NoorReminderReceiver.EXTRA_PRAYER_TIME, timeStr)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
            if (enabled) {
                val parts = timeStr.split(":")
                val hour = parts.getOrNull(0)?.toIntOrNull() ?: return@forEach
                val minute = parts.getOrNull(1)?.toIntOrNull() ?: return@forEach
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                schedulePrayerClockOrIdle(context, alarmManager, cal.timeInMillis, pi)
            }
        }
    }

    fun scheduleDailyAt(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        type: String,
        hour: Int,
        minute: Int
    ) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val pi = buildPendingIntent(context, requestCode, type)
        scheduleExactOrIdle(alarmManager, cal.timeInMillis, pi)
    }

    private fun scheduleExactOrIdle(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun schedulePrayerClockOrIdle(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            val showIntent = PendingIntent.getActivity(
                context,
                2999,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(context: Context, requestCode: Int, type: String): PendingIntent {
        val intent = Intent(context, NoorReminderReceiver::class.java).apply {
            putExtra(NoorReminderReceiver.EXTRA_TYPE, type)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int, type: String) {
        alarmManager.cancel(buildPendingIntent(context, requestCode, type))
    }

    fun getRandomDhikrReminder(): String = authenticShortReminders.random()
}
