package com.example.data.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePrefs
import java.util.Calendar

/**
 * Schedules battery-friendly daily reminder checks using AlarmManager.setInexactRepeating
 * (zero extra Gradle dependencies, no SCHEDULE_EXACT_ALARM permission required).
 */
object ReminderScheduler {
    private const val PREFS_NAME = "scooter_companion_prefs"
    private const val KEY_REMINDERS_ENABLED = "daily_reminders_enabled"
    const val ACTION_CHECK_REMINDERS = "com.example.ACTION_CHECK_REMINDERS"
    private const val CHANNEL_ID = "scooter_care_reminders"
    private const val NOTIFICATION_ID = 4201
    private const val ALARM_REQUEST_CODE = 4202

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_REMINDERS_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_REMINDERS_ENABLED, enabled)
            .apply()
        if (enabled) scheduleDaily(context) else cancel(context)
    }

    fun scheduleDaily(context: Context) {
        if (!isEnabled(context)) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = reminderPendingIntent(context)
        val firstTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTrigger,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(reminderPendingIntent(context))
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_CHECK_REMINDERS
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun postNotificationIfNeeded(context: Context, digest: ReminderDigest) {
        if (!digest.hasAlerts) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val lang = LanguagePrefs.load(context)
        ensureChannel(context, lang)

        val title = when (lang) {
            AppLanguage.EN -> "Scooter care reminder"
            AppLanguage.FR -> "Rappel d'entretien scooter"
            AppLanguage.AR -> "تذكير صيانة السكوتر"
        }

        val lines = buildList {
            digest.expiringInsurance.firstOrNull()?.let { (provider, days) ->
                add(
                    when (lang) {
                        AppLanguage.EN -> if (days < 0) "$provider insurance expired" else "$provider insurance expires in $days d"
                        AppLanguage.FR -> if (days < 0) "Assurance $provider expirée" else "Assurance $provider : $days j restants"
                        AppLanguage.AR -> if (days < 0) "انتهى تأمين $provider" else "تأمين $provider ينتهي خلال $days يوم"
                    }
                )
            }
            digest.expiringDocuments.firstOrNull()?.let { (title, days) ->
                add(
                    when (lang) {
                        AppLanguage.EN -> if (days < 0) "$title expired" else "$title expires in $days d"
                        AppLanguage.FR -> if (days < 0) "$title : expiré" else "$title : $days j restants"
                        AppLanguage.AR -> if (days < 0) "$title: منتهي الصلاحية" else "$title: متبقي $days يوم"
                    }
                )
            }
            if (digest.overdueMaintenance.isNotEmpty()) {
                val preview = digest.overdueMaintenance.take(2).joinToString(", ")
                add(
                    when (lang) {
                        AppLanguage.EN -> "Service due: $preview"
                        AppLanguage.FR -> "Entretien dû : $preview"
                        AppLanguage.AR -> "صيانة مستحقة: $preview"
                    }
                )
            }
        }
        val body = lines.joinToString(" • ")

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_scooter)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureChannel(context: Context, lang: AppLanguage) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val name = when (lang) {
            AppLanguage.EN -> "Maintenance & Insurance Reminders"
            AppLanguage.FR -> "Rappels d'entretien et d'assurance"
            AppLanguage.AR -> "تذكيرات الصيانة والتأمين"
        }
        val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_DEFAULT)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.createNotificationChannel(channel)
    }
}
