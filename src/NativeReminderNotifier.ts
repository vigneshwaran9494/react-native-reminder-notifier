import { TurboModuleRegistry, type TurboModule } from 'react-native';

export interface Spec extends TurboModule {
  scheduleReminder(
    id: string,
    title: string,
    description: string,
    triggerAtMillis: number,
    soundName: string | null,
    loopSound: boolean
  ): Promise<void>;

  showReminderNow(
    title: string,
    description: string,
    soundName: string | null,
    loopSound: boolean
  ): Promise<void>;

  cancelReminder(id: string): Promise<void>;

  canScheduleExactAlarms(): boolean;

  canUseFullScreenIntent(): boolean;

  openExactAlarmSettings(): void;

  openFullScreenIntentSettings(): void;
}

export default TurboModuleRegistry.getEnforcing<Spec>('ReminderNotifier');
