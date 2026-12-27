package com.example.core

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.PildarDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object TaskReminderScheduler {
    const val CHANNEL_ALARM_ID = "hedi_task_alarm_channel_v2"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val ACTION_TRIGGER_ALARM = "com.example.ACTION_TRIGGER_TASK_ALARM"
    const val ACTION_STOP_ALARM = "com.example.ACTION_STOP_TASK_ALARM"

    fun ensureAlarmChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ALARM_ID) != null) return

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ALARM_ID,
                "زنگ یادآور یادداشت‌ها",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان صوتی و زنگ یادآور برای یادداشت‌ها و کارهای زمان‌بندی‌شده Hedi Bank"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 600L, 350L, 600L, 350L, 800L)
                setSound(alarmSound, audioAttributes)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(
        context: Context,
        taskId: Long,
        title: String,
        triggerAtMillis: Long?
    ) {
        if (taskId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        ensureAlarmChannel(context)

        // Always cancel any existing alarm for this task first
        cancel(context, taskId)

        if (triggerAtMillis == null || triggerAtMillis <= System.currentTimeMillis() + 1_000L) {
            return
        }

        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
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
        } catch (_: SecurityException) {
            // Graceful fallback when exact alarm privilege is denied by user/OS
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, taskId: Long) {
        if (taskId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        // Also clear any currently ringing notification for this task
        NotificationManagerCompat.from(context).cancel(notificationIdFor(taskId))
    }

    fun requestCodeFor(taskId: Long): Int = 20_000 + (taskId % 100_000L).toInt()
    fun notificationIdFor(taskId: Long): Int = 30_000 + (taskId % 100_000L).toInt()
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(TaskReminderScheduler.EXTRA_TASK_ID, -1L)
        val notificationId = if (taskId > 0L) {
            TaskReminderScheduler.notificationIdFor(taskId)
        } else 30_001

        if (intent.action == TaskReminderScheduler.ACTION_STOP_ALARM) {
            NotificationManagerCompat.from(context).cancel(notificationId)
            return
        }

        val title = intent.getStringExtra(TaskReminderScheduler.EXTRA_TASK_TITLE)
            ?.takeIf { it.isNotBlank() } ?: "یادآور یادداشت Hedi Bank"

        TaskReminderScheduler.ensureAlarmChannel(context)
        if (!NotificationHelper.hasNotificationPermission(context)) return

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, TaskReminderReceiver::class.java).apply {
            action = TaskReminderScheduler.ACTION_STOP_ALARM
            putExtra(TaskReminderScheduler.EXTRA_TASK_ID, taskId)
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            notificationId + 1_000,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, TaskReminderScheduler.CHANNEL_ALARM_ID)
            .setSmallIcon(R.drawable.ic_stat_hedi_bank)
            .setColor(NotificationHelper.NOTIFICATION_ACCENT_COLOR)
            .setContentTitle("زنگ یادآور: $title")
            .setContentText("زمان یادداشت تنظیم‌شده شما فرا رسید! برای مشاهده لمس کنید.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("زمان یادداشت «$title» فرا رسید! برای بررسی یا خاموش کردن زنگ اقدام کنید.")
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(alarmSound)
            .setVibrate(longArrayOf(0L, 600L, 350L, 600L, 350L, 800L))
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "خاموش کردن زنگ", stopPending)
            .build()

        // Keep ringing persistently until the user swipes/taps or presses Stop
        notification.flags = notification.flags or Notification.FLAG_INSISTENT

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked after scheduling
        }
    }
}

class TaskAlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val tasks = PildarDatabase.getInstance(context).taskDao().getAllTasksOnce()
                tasks.filter { !it.isCompleted && it.reminderAtMillis != null && it.reminderAtMillis > now }
                    .forEach { task ->
                        TaskReminderScheduler.schedule(
                            context = context,
                            taskId = task.id,
                            title = task.title,
                            triggerAtMillis = task.reminderAtMillis
                        )
                    }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
