package com.remindernotifier

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != ACTION_SHOW_REMINDER) {
      return
    }

    ReminderLauncher.show(
      context,
      intent.getStringExtra(ReminderLauncher.EXTRA_TITLE).orEmpty(),
      intent.getStringExtra(ReminderLauncher.EXTRA_DESCRIPTION).orEmpty(),
      intent.getStringExtra(ReminderLauncher.EXTRA_SOUND_NAME),
      intent.getBooleanExtra(ReminderLauncher.EXTRA_LOOP_SOUND, true),
      intent.getIntExtra(ReminderLauncher.EXTRA_SNOOZE_TIME, 10),
      intent.getStringExtra(ReminderLauncher.EXTRA_REMINDER_ID)
        ?: "reminder-notifier-${System.currentTimeMillis()}"
    )
  }

  companion object {
    const val ACTION_SHOW_REMINDER = "com.remindernotifier.action.SHOW_REMINDER"
  }
}
