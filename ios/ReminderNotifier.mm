#import "ReminderNotifier.h"

@implementation ReminderNotifier
- (NSNumber *)multiply:(double)a b:(double)b {
    NSNumber *result = @(a * b);

    return result;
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
