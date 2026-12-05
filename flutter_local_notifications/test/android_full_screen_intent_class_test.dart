// todoit fork: kept in its own file so it carries over to new upstream versions
import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  AndroidFlutterLocalNotificationsPlugin.registerWith();
  TestWidgetsFlutterBinding.ensureInitialized();

  const MethodChannel channel = MethodChannel(
    'dexterous.com/flutter/local_notifications',
  );
  final List<MethodCall> log = <MethodCall>[];
  late FlutterLocalNotificationsPlugin plugin;

  setUp(() async {
    debugDefaultTargetPlatformOverride = TargetPlatform.android;
    plugin = FlutterLocalNotificationsPlugin();
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (MethodCall methodCall) async {
          log.add(methodCall);
          return methodCall.method == 'initialize' ? true : null;
        });
    await plugin.initialize(
      settings: const InitializationSettings(
        android: AndroidInitializationSettings('app_icon'),
      ),
    );
  });

  tearDown(() {
    log.clear();
    debugDefaultTargetPlatformOverride = null;
  });

  Future<Map<Object?, Object?>> shownSpecifics(
    AndroidNotificationDetails details,
  ) async {
    await plugin.show(
      id: 1,
      title: 'title',
      body: 'body',
      notificationDetails: NotificationDetails(android: details),
    );
    final Map<Object?, Object?> arguments =
        log.last.arguments as Map<Object?, Object?>;
    return arguments['platformSpecifics']! as Map<Object?, Object?>;
  }

  test('fullScreenIntentClass is sent with the notification', () async {
    final Map<Object?, Object?> specifics = await shownSpecifics(
      const AndroidNotificationDetails(
        'channelId',
        'channelName',
        fullScreenIntent: true,
        fullScreenIntentClass: 'com.example.app.AlarmActivity',
      ),
    );

    expect(specifics['fullScreenIntent'], isTrue);
    expect(specifics['fullScreenIntentClass'], 'com.example.app.AlarmActivity');
  });

  test('without fullScreenIntentClass the message has no such key', () async {
    final Map<Object?, Object?> specifics = await shownSpecifics(
      const AndroidNotificationDetails(
        'channelId',
        'channelName',
        fullScreenIntent: true,
      ),
    );

    expect(specifics['fullScreenIntent'], isTrue);
    expect(specifics.containsKey('fullScreenIntentClass'), isFalse);
  });
}
