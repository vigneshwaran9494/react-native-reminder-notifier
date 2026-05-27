package com.remindernotifier

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager

internal object ReminderLauncher {
  const val EXTRA_TITLE = "com.remindernotifier.extra.TITLE"
  const val EXTRA_DESCRIPTION = "com.remindernotifier.extra.DESCRIPTION"
  const val EXTRA_SOUND_NAME = "com.remindernotifier.extra.SOUND_NAME"
  const val EXTRA_LOOP_SOUND = "com.remindernotifier.extra.LOOP_SOUND"
  const val EXTRA_SNOOZE_TIME = "com.remindernotifier.extra.SNOOZE_TIME"
  const val EXTRA_REMINDER_ID = "com.remindernotifier.extra.REMINDER_ID"

  private const val CHANNEL_ID = "reminder_notifier_full_screen"
  private const val CHANNEL_NAME = "Reminder alerts"
  private const val NOTIFICATION_ID = 9494

  fun show(
    context: Context,
    title: String,
    description: String,
    soundName: String?,
    loopSound: Boolean,
    snoozeTime: Int,
    reminderId: String = "reminder-notifier-now-${System.currentTimeMillis()}"
  ) {
    val appContext = context.applicationContext
    wakeDevice(appContext)

    val activityIntent =
      buildActivityIntent(appContext, title, description, soundName, loopSound, snoozeTime, reminderId)
    val fullScreenIntent = PendingIntent.getActivity(
      appContext,
      System.currentTimeMillis().toInt(),
      activityIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notificationManager =
      appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        CHANNEL_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        setDescription("Full-screen reminder alerts")
        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        setSound(null, null)
        enableVibration(true)
      }
      notificationManager.createNotificationChannel(channel)
    }

    val builder =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Notification.Builder(appContext, CHANNEL_ID)
      } else {
        @Suppress("DEPRECATION")
        Notification.Builder(appContext)
      }

    val notification = builder
      .setSmallIcon(appContext.applicationInfo.icon)
      .setContentTitle(title)
      .setContentText(description)
      .setCategory(Notification.CATEGORY_ALARM)
      .setPriority(Notification.PRIORITY_MAX)
      .setVisibility(Notification.VISIBILITY_PUBLIC)
      .setOngoing(true)
      .setAutoCancel(true)
      .setFullScreenIntent(fullScreenIntent, true)
      .setContentIntent(fullScreenIntent)
      .build()

    notificationManager.notify(NOTIFICATION_ID, notification)

    try {
      appContext.startActivity(activityIntent)
    } catch (_: Throwable) {
      fullScreenIntent.send()
    }
  }

  fun buildActivityIntent(
    context: Context,
    title: String,
    description: String,
    soundName: String?,
    loopSound: Boolean,
    snoozeTime: Int,
    reminderId: String
  ): Intent {
    return Intent(context, ReminderAlertActivity::class.java).apply {
      addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_CLEAR_TOP or
          Intent.FLAG_ACTIVITY_SINGLE_TOP
      )
      putExtra(EXTRA_TITLE, title)
      putExtra(EXTRA_DESCRIPTION, description)
      putExtra(EXTRA_SOUND_NAME, soundName)
      putExtra(EXTRA_LOOP_SOUND, loopSound)
      putExtra(EXTRA_SNOOZE_TIME, snoozeTime)
      putExtra(EXTRA_REMINDER_ID, reminderId)
    }
  }

  fun clearNotification(context: Context) {
    val notificationManager =
      context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.cancel(NOTIFICATION_ID)
  }

  private fun wakeDevice(context: Context) {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    @Suppress("DEPRECATION")
    val wakeLock = powerManager.newWakeLock(
      PowerManager.FULL_WAKE_LOCK or
        PowerManager.ACQUIRE_CAUSES_WAKEUP or
        PowerManager.ON_AFTER_RELEASE,
      "ReminderNotifier:FullScreenReminder"
    )
    wakeLock.acquire(10_000L)
  }
}
