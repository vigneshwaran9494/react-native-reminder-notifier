import { StatusBar } from 'expo-status-bar';
import { useState } from 'react';
import {
  Alert,
  Button,
  PermissionsAndroid,
  Platform,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import {
  canScheduleExactAlarms,
  canUseFullScreenIntent,
  openExactAlarmSettings,
  openFullScreenIntentSettings,
  scheduleReminder,
  showReminderNow,
} from 'react-native-reminder-notifier';

function getReminderPermissions() {
  if (Platform.OS !== 'android') {
    return {
      exactAlarm: true,
      fullScreenIntent: false,
    };
  }

  return {
    exactAlarm: canScheduleExactAlarms(),
    fullScreenIntent: canUseFullScreenIntent(),
  };
}

export default function App() {
  const [status, setStatus] = useState('Ready');
  const permissions = getReminderPermissions();

  async function requestNotificationPermission() {
    if (Platform.OS === 'android' && Platform.Version >= 33) {
      await PermissionsAndroid.request(
        PermissionsAndroid.PERMISSIONS.POST_NOTIFICATIONS
      );
    }
  }

  async function handleShowNow() {
    try {
      await requestNotificationPermission();
      await showReminderNow(
        'Good Morning!',
        'Report Checking\n\nTime to check your reminder.',
        null,
        true,
        10
      );
      setStatus('Showing full-screen alert');
    } catch (error) {
      Alert.alert('Reminder failed', String(error));
    }
  }

  async function handleSchedule() {
    try {
      await requestNotificationPermission();
      await scheduleReminder({
        id: 'expo-example-wake-up-call',
        title: 'Good Morning!',
        description: 'Report Checking\n\nThis scheduled alert should fire now.',
        date: Date.now() + 10_000,
        soundName: 'funny_alarm',
        loopSound: true,
        snoozeTime: 10,
      });
      setStatus('Scheduled for 10 seconds from now');
    } catch (error) {
      Alert.alert('Schedule failed', String(error));
    }
  }

  return (
    <View style={styles.container}>
      <StatusBar style="dark" />
      <Text style={styles.title}>Reminder Notifier</Text>
      <Text style={styles.description}>
        Expo test app for the local full-screen reminder library.
      </Text>

      <View style={styles.panel}>
        <Text style={styles.status}>
          Exact alarms: {String(permissions.exactAlarm)}
        </Text>
        <Text style={styles.status}>
          Full-screen intent: {String(permissions.fullScreenIntent)}
        </Text>
        <Text style={styles.status}>Status: {status}</Text>
      </View>

      <View style={styles.actions}>
        <Button title="Show Now" onPress={handleShowNow} />
        <Button title="Schedule In 10s" onPress={handleSchedule} />
        {Platform.OS === 'android' && !permissions.exactAlarm ? (
          <Button
            title="Open Exact Alarm Settings"
            onPress={openExactAlarmSettings}
          />
        ) : null}
        {Platform.OS === 'android' && !permissions.fullScreenIntent ? (
          <Button
            title="Open Full Screen Settings"
            onPress={openFullScreenIntentSettings}
          />
        ) : null}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    padding: 24,
    backgroundColor: '#F8FAFC',
  },
  title: {
    color: '#0F172A',
    fontSize: 30,
    fontWeight: '700',
    marginBottom: 12,
    textAlign: 'center',
  },
  description: {
    color: '#475569',
    fontSize: 16,
    lineHeight: 24,
    marginBottom: 24,
    textAlign: 'center',
  },
  panel: {
    backgroundColor: '#FFFFFF',
    borderColor: '#CBD5E1',
    borderRadius: 8,
    borderWidth: 1,
    marginBottom: 24,
    padding: 16,
  },
  status: {
    color: '#334155',
    fontSize: 15,
    marginBottom: 8,
  },
  actions: {
    gap: 12,
  },
});
