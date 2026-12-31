package com.example.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

data class ReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = 7,
    val minute: Int = 0,
    val days: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val message: String = "Đến giờ tập luyện để nạp năng lượng mỗi ngày!"
)

object WorkoutReminderScheduler {
    private const val PREFS_NAME = "nhiptap_reminder_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_DAYS = "days"
    private const val KEY_MESSAGE = "message"

    const val CHANNEL_ID = "nhiptap_daily_reminder"
    private const val REQUEST_CODE_ALARM = 1042
    private const val NOTIFICATION_ID_DAILY = 2042
    private const val NOTIFICATION_ID_TEST = 2043

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun saveAndSchedule(context: Context, config: ReminderConfig) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putInt(KEY_HOUR, config.hour.coerceIn(0, 23))
            .putInt(KEY_MINUTE, config.minute.coerceIn(0, 59))
            .putString(KEY_DAYS, config.days.filter { it in 1..7 }.distinct().sorted().joinToString(","))
            .putString(KEY_MESSAGE, config.message.take(140))
            .apply()

        if (config.enabled && config.days.isNotEmpty()) {
            scheduleNextAlarm(appContext, config)
        } else {
            cancelAlarm(appContext)
        }
    }

    fun loadLocalConfig(context: Context): ReminderConfig {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawDays = prefs.getString(KEY_DAYS, "1,2,3,4,5,6,7").orEmpty()
        val parsedDays = rawDays.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
        return ReminderConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            hour = prefs.getInt(KEY_HOUR, 7).coerceIn(0, 23),
            minute = prefs.getInt(KEY_MINUTE, 0).coerceIn(0, 59),
            days = parsedDays,
            message = prefs.getString(
                KEY_MESSAGE,
                "Đến giờ tập luyện để nạp năng lượng mỗi ngày!"
            ).orEmpty()
        )
    }

    fun scheduleNextAlarm(context: Context, config: ReminderConfig) {
        val appContext = context.applicationContext
        if (!config.enabled || config.days.isEmpty()) {
            cancelAlarm(appContext)
            return
        }
        val triggerAtMillis = computeNextTriggerMillis(config) ?: return
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(appContext)
        alarmManager.cancel(pendingIntent)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelAlarm(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(appContext))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        message: String,
        isTest: Boolean = false
    ): Boolean {
        val appContext = context.applicationContext
        createNotificationChannel(appContext)
        if (!hasNotificationPermission(appContext)) return false

        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            if (isTest) 3001 else 3000,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isTest) {
            appContext.getString(R.string.notification_test_title)
        } else {
            appContext.getString(R.string.notification_daily_title)
        }
        val body = message.ifBlank { appContext.getString(R.string.reminder_default_message) }

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bolt)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(appContext)
                .notify(if (isTest) NOTIFICATION_ID_TEST else NOTIFICATION_ID_DAILY, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WorkoutReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun computeNextTriggerMillis(
        config: ReminderConfig,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (config.days.isEmpty()) return null
        val allowedIsoDays = config.days.toSet()

        for (dayOffset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, config.hour.coerceIn(0, 23))
                set(Calendar.MINUTE, config.minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val isoDay = calendarDayToIsoDay(candidate.get(Calendar.DAY_OF_WEEK))
            if (isoDay in allowedIsoDays && candidate.timeInMillis > nowMillis + 1_000L) {
                return candidate.timeInMillis
            }
        }
        return null
    }

    private fun calendarDayToIsoDay(calendarDay: Int): Int = when (calendarDay) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
}

class WorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val config = WorkoutReminderScheduler.loadLocalConfig(context)
        if (config.enabled) {
            WorkoutReminderScheduler.showReminderNotification(
                context = context,
                message = config.message,
                isTest = false
            )
            WorkoutReminderScheduler.scheduleNextAlarm(context, config)
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val config = WorkoutReminderScheduler.loadLocalConfig(context)
            if (config.enabled) {
                WorkoutReminderScheduler.scheduleNextAlarm(context, config)
            }
        }
    }
}
