package com.remindernotifier

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext

class ReminderNotifierModule(reactContext: ReactApplicationContext) :
  NativeReminderNotifierSpec(reactContext) {

  override fun scheduleReminder(
    id: String,
    title: String,
    description: String,
    triggerAtMillis: Double,
    soundName: String?,
    loopSound: Boolean,
    snoozeTime: Double,
    promise: Promise
  ) {
    try {
      val context = reactApplicationContext
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      val triggerAt = triggerAtMillis.toLong()
      val pendingIntent =
        buildAlarmPendingIntent(context, id, title, description, soundName, loopSound, snoozeTime.toInt())

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }

      promise.resolve(null)
    } catch (securityException: SecurityException) {
      promise.reject("reminder_notifier_exact_alarm_denied", securityException)
    } catch (throwable: Throwable) {
      promise.reject("reminder_notifier_schedule_failed", throwable)
    }
  }

  override fun showReminderNow(
    title: String,
    description: String,
    soundName: String?,
    loopSound: Boolean,
    snoozeTime: Double,
    promise: Promise
  ) {
    try {
      ReminderLauncher.show(
        reactApplicationContext,
        title,
        description,
        soundName,
        loopSound,
        snoozeTime.toInt()
      )
      promise.resolve(null)
    } catch (throwable: Throwable) {
      promise.reject("reminder_notifier_show_failed", throwable)
    }
  }

  override fun cancelReminder(id: String, promise: Promise) {
    try {
      val context = reactApplicationContext
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      alarmManager.cancel(buildAlarmPendingIntent(context, id, "", "", null, true, 10))
      promise.resolve(null)
    } catch (throwable: Throwable) {
      promise.reject("reminder_notifier_cancel_failed", throwable)
    }
  }

  override fun canScheduleExactAlarms(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
      return true
    }

    val alarmManager = reactApplicationContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    return alarmManager.canScheduleExactAlarms()
  }

  override fun canUseFullScreenIntent(): Boolean {
    if (Build.VERSION.SDK_INT < 34) {
      return true
    }

    val notificationManager =
      reactApplicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    return notificationManager.canUseFullScreenIntent()
  }

  override fun openExactAlarmSettings() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      openSettings(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
    } else {
      openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    }
  }

  override fun openFullScreenIntentSettings() {
    if (Build.VERSION.SDK_INT >= 34) {
      val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
        data = Uri.parse("package:${reactApplicationContext.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      reactApplicationContext.startActivity(intent)
    } else {
      openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    }
  }

  private fun openSettings(action: String) {
    val intent = Intent(action).apply {
      data = Uri.parse("package:${reactApplicationContext.packageName}")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    reactApplicationContext.startActivity(intent)
  }

  private fun buildAlarmPendingIntent(
    context: Context,
    id: String,
    title: String,
    description: String,
    soundName: String?,
    loopSound: Boolean,
    snoozeTime: Int
  ): PendingIntent {
    val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
      action = ReminderAlarmReceiver.ACTION_SHOW_REMINDER
      putExtra(ReminderLauncher.EXTRA_TITLE, title)
      putExtra(ReminderLauncher.EXTRA_DESCRIPTION, description)
      putExtra(ReminderLauncher.EXTRA_SOUND_NAME, soundName)
      putExtra(ReminderLauncher.EXTRA_LOOP_SOUND, loopSound)
      putExtra(ReminderLauncher.EXTRA_SNOOZE_TIME, snoozeTime)
      putExtra(ReminderLauncher.EXTRA_REMINDER_ID, id)
    }

    return PendingIntent.getBroadcast(
      context,
      id.hashCode(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  companion object {
    const val NAME = NativeReminderNotifierSpec.NAME
  }
}
