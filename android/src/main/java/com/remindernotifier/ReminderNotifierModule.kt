package com.remindernotifier

import com.facebook.react.bridge.ReactApplicationContext

class ReminderNotifierModule(reactContext: ReactApplicationContext) :
  NativeReminderNotifierSpec(reactContext) {

  override fun multiply(a: Double, b: Double): Double {
    return a * b
  }

  companion object {
    const val NAME = NativeReminderNotifierSpec.NAME
  }
}
