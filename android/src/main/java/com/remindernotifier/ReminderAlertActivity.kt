package com.remindernotifier

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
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

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureWindow()

    val title = intent.getStringExtra(ReminderLauncher.EXTRA_TITLE).orEmpty()
    val description = intent.getStringExtra(ReminderLauncher.EXTRA_DESCRIPTION).orEmpty()
    val soundName = intent.getStringExtra(ReminderLauncher.EXTRA_SOUND_NAME)
    val loopSound = intent.getBooleanExtra(ReminderLauncher.EXTRA_LOOP_SOUND, true)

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
    val horizontalPadding = (32 * density).toInt()

    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
      setPadding(horizontalPadding, 0, horizontalPadding, 0)
      setBackgroundColor(Color.WHITE)
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    val titleView = TextView(this).apply {
      text = title.ifBlank { "Reminder" }
      textSize = 30f
      setTextColor(Color.rgb(15, 23, 42))
      typeface = Typeface.DEFAULT_BOLD
      gravity = Gravity.CENTER
    }

    val descriptionView = TextView(this).apply {
      text = description
      textSize = 18f
      setTextColor(Color.rgb(51, 65, 85))
      gravity = Gravity.CENTER
      setPadding(0, (16 * density).toInt(), 0, (40 * density).toInt())
    }

    val okButton = Button(this).apply {
      text = "OK"
      textSize = 18f
      setOnClickListener { finish() }
      minWidth = (180 * density).toInt()
      minHeight = (52 * density).toInt()
    }

    root.addView(
      titleView,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    )
    root.addView(
      descriptionView,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    )
    root.addView(
      okButton,
      LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    )

    return root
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
