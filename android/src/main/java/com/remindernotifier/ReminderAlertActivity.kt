package com.remindernotifier

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ReminderAlertActivity : Activity() {
  private var mediaPlayer: MediaPlayer? = null
  private var vibrator: Vibrator? = null
  private var reminderId: String = ""
  private var title: String = ""
  private var description: String = ""
  private var soundName: String? = null
  private var loopSound: Boolean = true
  private var snoozeTime: Int = 10

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureWindow()

    reminderId = intent.getStringExtra(ReminderLauncher.EXTRA_REMINDER_ID)
      ?: "reminder-notifier-${System.currentTimeMillis()}"
    title = intent.getStringExtra(ReminderLauncher.EXTRA_TITLE).orEmpty()
    description = intent.getStringExtra(ReminderLauncher.EXTRA_DESCRIPTION).orEmpty()
    soundName = intent.getStringExtra(ReminderLauncher.EXTRA_SOUND_NAME)
    loopSound = intent.getBooleanExtra(ReminderLauncher.EXTRA_LOOP_SOUND, true)
    snoozeTime = intent.getIntExtra(ReminderLauncher.EXTRA_SNOOZE_TIME, 10).coerceAtLeast(1)

    setContentView(buildContentView(title, description))
    playSound(soundName, loopSound)
    vibrate()
  }

  override fun onDestroy() {
    stopSound()
    stopVibration()
    ReminderLauncher.clearNotification(this)
    super.onDestroy()
  }

  private fun configureWindow() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
      window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
      )
    }
  }

  private fun buildContentView(title: String, description: String): LinearLayout {
    val density = resources.displayMetrics.density
    val screenPadding = (26 * density).toInt()
    val cardPadding = (28 * density).toInt()

    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
      setPadding(screenPadding, screenPadding, screenPadding, screenPadding)
      setBackgroundColor(Color.rgb(3, 10, 24))
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    val card = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER_HORIZONTAL
      setPadding(cardPadding, cardPadding, cardPadding, cardPadding)
      background = rounded(Color.rgb(30, 41, 59), 28f * density)
    }

    val contentGroup = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
    }

    val iconView = TextView(this).apply {
      text = "\u23F0"
      textSize = 54f
      gravity = Gravity.CENTER
      includeFontPadding = false
    }

    val titleView = TextView(this).apply {
      text = title.ifBlank { "Reminder" }
      textSize = 28f
      setTextColor(Color.WHITE)
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
    }

    val descriptionView = TextView(this).apply {
      text = description
      textSize = 18f
      setTextColor(Color.rgb(148, 163, 184))
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
      setLineSpacing(4f * density, 1f)
      setPadding(0, 0, 0, 0)
    }

    val buttonRow = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.BOTTOM
    }

    val snoozeButton = Button(this).apply {
      text = "Snooze"
      textSize = 16f
      setTextColor(Color.WHITE)
      typeface = Typeface.DEFAULT_BOLD
      background = rounded(Color.rgb(71, 85, 105), 14f * density)
      setOnClickListener { snoozeAndClose() }
      minHeight = (58 * density).toInt()
      stateListAnimator = null
    }

    val okButton = Button(this).apply {
      text = "OK"
      textSize = 16f
      setTextColor(Color.WHITE)
      typeface = Typeface.DEFAULT_BOLD
      background = rounded(Color.rgb(185, 28, 28), 14f * density)
      setOnClickListener { finish() }
      minHeight = (58 * density).toInt()
      stateListAnimator = null
    }

    contentGroup.addView(
      iconView,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        bottomMargin = (22 * density).toInt()
      }
    )
    contentGroup.addView(
      titleView,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        bottomMargin = (52 * density).toInt()
      }
    )
    contentGroup.addView(
      descriptionView,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    )
    card.addView(
      contentGroup,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        0,
        1f
      )
    )
    buttonRow.addView(
      snoozeButton,
      LinearLayout.LayoutParams(
        0,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        1f
      ).apply {
        marginEnd = (16 * density).toInt()
      }
    )
    buttonRow.addView(
      okButton,
      LinearLayout.LayoutParams(
        0,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        1f
      )
    )
    card.addView(
      buttonRow,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        topMargin = (28 * density).toInt()
      }
    )
    root.addView(
      card,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    )

    return root
  }

  private fun rounded(color: Int, radius: Float): GradientDrawable {
    return GradientDrawable().apply {
      shape = GradientDrawable.RECTANGLE
      setColor(color)
      cornerRadius = radius
    }
  }

  private fun snoozeAndClose() {
    val triggerAt = System.currentTimeMillis() + (snoozeTime * 1000L)
    val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(this, ReminderAlarmReceiver::class.java).apply {
      action = ReminderAlarmReceiver.ACTION_SHOW_REMINDER
      putExtra(ReminderLauncher.EXTRA_TITLE, title)
      putExtra(ReminderLauncher.EXTRA_DESCRIPTION, description)
      putExtra(ReminderLauncher.EXTRA_SOUND_NAME, soundName)
      putExtra(ReminderLauncher.EXTRA_LOOP_SOUND, loopSound)
      putExtra(ReminderLauncher.EXTRA_SNOOZE_TIME, snoozeTime)
      putExtra(ReminderLauncher.EXTRA_REMINDER_ID, reminderId)
    }
    val pendingIntent = PendingIntent.getBroadcast(
      this,
      reminderId.hashCode(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: SecurityException) {
      alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    finish()
  }

  private fun playSound(soundName: String?, loopSound: Boolean) {
    try {
      val player = MediaPlayer()
      player.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )

      val rawSoundId = soundName
        ?.takeIf { it.isNotBlank() }
        ?.let { resources.getIdentifier(it, "raw", packageName) }
        ?: 0

      if (rawSoundId != 0) {
        resources.openRawResourceFd(rawSoundId)?.use { fd ->
          player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
        }
      } else {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
          ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        player.setDataSource(this, uri)
      }

      player.isLooping = loopSound
      player.prepare()
      player.start()
      mediaPlayer = player
    } catch (_: Throwable) {
      stopSound()
    }
  }

  private fun stopSound() {
    mediaPlayer?.run {
      if (isPlaying) {
        stop()
      }
      release()
    }
    mediaPlayer = null
  }

  private fun vibrate() {
    vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator?.vibrate(
        VibrationEffect.createWaveform(longArrayOf(0, 700, 350, 700), 0)
      )
    } else {
      @Suppress("DEPRECATION")
      vibrator?.vibrate(longArrayOf(0, 700, 350, 700), 0)
    }
  }

  private fun stopVibration() {
    vibrator?.cancel()
    vibrator = null
  }
}
