#import "ReminderNotifier.h"
#import <UserNotifications/UserNotifications.h>

@implementation ReminderNotifier

- (void)scheduleReminder:(NSString *)reminderId
                   title:(NSString *)title
             description:(NSString *)description
         triggerAtMillis:(double)triggerAtMillis
               soundName:(NSString *)soundName
               loopSound:(BOOL)loopSound
              snoozeTime:(double)snoozeTime
                 resolve:(RCTPromiseResolveBlock)resolve
                  reject:(RCTPromiseRejectBlock)reject
{
  UNUserNotificationCenter *center = [UNUserNotificationCenter currentNotificationCenter];
  [center requestAuthorizationWithOptions:(UNAuthorizationOptionAlert | UNAuthorizationOptionSound)
                        completionHandler:^(BOOL granted, NSError * _Nullable error) {
    if (error != nil) {
      reject(@"reminder_notifier_permission_failed", error.localizedDescription, error);
      return;
    }

    if (!granted) {
      reject(@"reminder_notifier_permission_denied", @"Notification permission was denied.", nil);
      return;
    }

    UNMutableNotificationContent *content = [UNMutableNotificationContent new];
    content.title = title;
    content.body = description;
    content.sound = [self notificationSound:soundName];

    NSTimeInterval seconds = MAX((triggerAtMillis / 1000.0) - [[NSDate date] timeIntervalSince1970], 1);
    UNTimeIntervalNotificationTrigger *trigger =
      [UNTimeIntervalNotificationTrigger triggerWithTimeInterval:seconds repeats:NO];
    UNNotificationRequest *request =
      [UNNotificationRequest requestWithIdentifier:reminderId content:content trigger:trigger];

    [center addNotificationRequest:request
             withCompletionHandler:^(NSError * _Nullable scheduleError) {
      if (scheduleError != nil) {
        reject(@"reminder_notifier_schedule_failed", scheduleError.localizedDescription, scheduleError);
        return;
      }

      resolve(nil);
    }];
  }];
}

- (void)showReminderNow:(NSString *)title
            description:(NSString *)description
              soundName:(NSString *)soundName
              loopSound:(BOOL)loopSound
             snoozeTime:(double)snoozeTime
                resolve:(RCTPromiseResolveBlock)resolve
                 reject:(RCTPromiseRejectBlock)reject
{
  NSString *identifier = [NSString stringWithFormat:@"reminder-notifier-now-%@", NSUUID.UUID.UUIDString];
  [self scheduleReminder:identifier
                   title:title
             description:description
         triggerAtMillis:([[NSDate date] timeIntervalSince1970] * 1000.0) + 1000.0
               soundName:soundName
               loopSound:loopSound
              snoozeTime:snoozeTime
                 resolve:resolve
                  reject:reject];
}

- (void)cancelReminder:(NSString *)reminderId
               resolve:(RCTPromiseResolveBlock)resolve
                reject:(__unused RCTPromiseRejectBlock)reject
{
  UNUserNotificationCenter *center = [UNUserNotificationCenter currentNotificationCenter];
  [center removePendingNotificationRequestsWithIdentifiers:@[reminderId]];
  resolve(nil);
}

- (NSNumber *)canScheduleExactAlarms
{
  return @YES;
}

- (NSNumber *)canUseFullScreenIntent
{
  return @NO;
}

- (void)openExactAlarmSettings
{
}

- (void)openFullScreenIntentSettings
{
}

- (UNNotificationSound *)notificationSound:(NSString *)soundName
{
  if (soundName != nil && soundName.length > 0) {
    return [UNNotificationSound soundNamed:soundName];
  }

  return [UNNotificationSound defaultSound];
}

- (std::shared_ptr<facebook::react::TurboModule>)getTurboModule:
    (const facebook::react::ObjCTurboModule::InitParams &)params
{
    return std::make_shared<facebook::react::NativeReminderNotifierSpecJSI>(params);
}

+ (NSString *)moduleName
{
  return @"ReminderNotifier";
}

@end
