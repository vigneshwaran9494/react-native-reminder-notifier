# react-native-reminder-notifier

reminder notification

## Installation


```sh
npm install react-native-reminder-notifier
```


## Usage


```tsx
import {
  scheduleReminder,
  showReminderNow,
  canScheduleExactAlarms,
  canUseFullScreenIntent,
  openExactAlarmSettings,
  openFullScreenIntentSettings,
} from 'react-native-reminder-notifier';

await scheduleReminder({
  id: 'wake-up-call',
  title: 'Wake up call',
  description: 'Time to check your reminder.',
  date: Date.now(),
  soundName: null,
  loopSound: true,
  snoozeTime: 10,
});

await showReminderNow('Wake up call', 'This is a native full-screen alert.');
```

## Android behavior

Android uses an exact `AlarmManager` alarm plus a native full-screen activity, so the alert can appear from the background or after the app process has been killed. The alert displays the title and description in the center, plays an alarm sound, vibrates, and dismisses with an OK button.

The library manifest declares the required Android permissions and components. On Android 13+, request `POST_NOTIFICATIONS` from your app before scheduling. On Android 12+, users may need to allow exact alarms. On Android 14+, users may need to allow full-screen intents.

Use these helpers to guide users to the right settings:

```ts
if (!canScheduleExactAlarms()) {
  openExactAlarmSettings();
}

if (!canUseFullScreenIntent()) {
  openFullScreenIntentSettings();
}
```

For a custom Android sound, add the file to your app at `android/app/src/main/res/raw/<soundName>.<ext>` and pass `soundName: '<soundName>'`.

## iOS behavior

iOS does not allow third-party apps to wake from a killed state into a custom full-screen UI. The iOS implementation schedules a normal local notification with the same title, description, and optional notification sound.


## Contributing

- [Development workflow](CONTRIBUTING.md#development-workflow)
- [Sending a pull request](CONTRIBUTING.md#sending-a-pull-request)
- [Code of conduct](CODE_OF_CONDUCT.md)

## License

MIT

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
