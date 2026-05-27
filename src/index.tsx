import { Platform } from 'react-native';
import ReminderNotifier from './NativeReminderNotifier';

export type ReminderOptions = {
  id: string;
  title: string;
  description: string;
  date: Date | number;
  soundName?: string | null;
  loopSound?: boolean;
  snoozeTime?: number;
};

function toMillis(date: Date | number): number {
  return date instanceof Date ? date.getTime() : date;
}

export async function scheduleReminder({
  id,
  title,
  description,
  date,
  soundName = null,
  loopSound = true,
  snoozeTime = 10,
}: ReminderOptions): Promise<void> {
  const triggerAtMillis = toMillis(date);

  if (!Number.isFinite(triggerAtMillis)) {
    throw new Error(
      'Reminder date must be a valid Date or timestamp in milliseconds.'
    );
  }

  await ReminderNotifier.scheduleReminder(
    id,
    title,
    description,
    triggerAtMillis,
    soundName,
    loopSound,
    snoozeTime
  );
}

export async function showReminderNow(
  title: string,
  description: string,
  soundName: string | null = null,
  loopSound = true,
  snoozeTime = 10
): Promise<void> {
  await ReminderNotifier.showReminderNow(
    title,
    description,
    soundName,
    loopSound,
    snoozeTime
  );
}

export function cancelReminder(id: string): Promise<void> {
  return ReminderNotifier.cancelReminder(id);
}

export function canScheduleExactAlarms(): boolean {
  return Platform.OS === 'android'
    ? ReminderNotifier.canScheduleExactAlarms()
    : true;
}

export function canUseFullScreenIntent(): boolean {
  return Platform.OS === 'android'
    ? ReminderNotifier.canUseFullScreenIntent()
    : false;
}

export function openExactAlarmSettings(): void {
  ReminderNotifier.openExactAlarmSettings();
}

export function openFullScreenIntentSettings(): void {
  ReminderNotifier.openFullScreenIntentSettings();
}
