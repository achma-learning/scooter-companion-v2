package com.example.data.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.local.ScooterProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles daily reminder alarms and reschedules them after device reboot.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            if (ReminderScheduler.isEnabled(context)) {
                ReminderScheduler.scheduleDaily(context)
            }
            return
        }
        if (action != ReminderScheduler.ACTION_CHECK_REMINDERS) return
        if (!ReminderScheduler.isEnabled(context)) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context.applicationContext)
                val profile = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
                val tasks = db.maintenanceDao().getAllOnce()
                val policies = db.insuranceDao().getAllOnce()
                val digest = ReminderEvaluator.evaluate(
                    profile = profile,
                    tasks = tasks,
                    policies = policies,
                    services = db.serviceRecordDao().getAllOnce(),
                    documents = db.documentDao().getAllOnce()
                )
                ReminderScheduler.postNotificationIfNeeded(context.applicationContext, digest)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
