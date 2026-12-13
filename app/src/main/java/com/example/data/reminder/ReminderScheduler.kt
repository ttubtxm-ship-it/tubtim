package com.example.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.CatAgeUtils
import com.example.data.CatProfile
import com.example.data.HealthEvent
import com.example.data.HealthEventType

object ReminderScheduler {

    fun scheduleEventReminder(context: Context, event: HealthEvent, catName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = 10_000 + event.id
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            val typeLabel = runCatching { HealthEventType.valueOf(event.type).labelThai }
                .getOrDefault("นัดสุขภาพ")
            putExtra(ReminderReceiver.EXTRA_TITLE, "แจ้งเตือน$typeLabel: $catName")
            putExtra(
                ReminderReceiver.EXTRA_MESSAGE,
                "ถึงกำหนด ${event.title} ของ $catName แล้ว${if (event.notes.isNotBlank()) " (${event.notes})" else ""}"
            )
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!event.reminderEnabled || event.isCompleted || event.dueDateEpochMs <= System.currentTimeMillis()) {
            alarmManager.cancel(pendingIntent)
            return
        }

        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                event.dueDateEpochMs,
                pendingIntent
            )
        }
    }

    fun cancelEventReminder(context: Context, eventId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = 10_000 + eventId
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleBirthdayReminder(context: Context, profile: CatProfile) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = 50_000 + profile.id
        val birthDate = profile.birthDateEpochMs
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, "สุขสันต์วันเกิดน้อง${profile.name}!")
            putExtra(
                ReminderReceiver.EXTRA_MESSAGE,
                "วันนี้เป็นวันเกิดของน้อง${profile.name} อย่าลืมมอบขนมอร่อยๆ และตรวจสุขภาพประจำปีนะครับ"
            )
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (birthDate == null) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val triggerAt = CatAgeUtils.nextBirthdayEpochMs(birthDate)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    }
}
