// todoit fork: kept in its own file so it carries over to new upstream versions
package com.dexterous.flutterlocalnotifications;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import androidx.test.core.app.ApplicationProvider;
import com.dexterous.flutterlocalnotifications.models.NotificationDetails;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class FullScreenIntentClassTest {
  private static final String ALARM_ACTIVITY = "com.example.app.AlarmActivity";
  private static final int FLAGS =
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

  private Context context;
  private PendingIntent launchPendingIntent;

  @Before
  public void setUp() {
    context = ApplicationProvider.getApplicationContext();
    Intent launchIntent = new Intent("SELECT_NOTIFICATION");
    launchIntent.setClassName(context, "com.example.app.MainActivity");
    launchPendingIntent = PendingIntent.getActivity(context, 7, launchIntent, FLAGS);
  }

  private NotificationDetails details(String fullScreenIntentClass) {
    NotificationDetails notificationDetails = new NotificationDetails();
    notificationDetails.id = 7;
    notificationDetails.payload = "payload";
    notificationDetails.fullScreenIntent = true;
    notificationDetails.fullScreenIntentClass = fullScreenIntentClass;
    return notificationDetails;
  }

  private PendingIntent fullScreen(String fullScreenIntentClass) {
    return FlutterLocalNotificationsPlugin.getFullScreenPendingIntent(
        context, details(fullScreenIntentClass), launchPendingIntent, FLAGS);
  }

  @Test
  public void fromMethodChannelArguments_readsClass() {
    Map<String, Object> platformSpecifics = new HashMap<>();
    // the values the reader needs for any notification
    platformSpecifics.put("style", 0);
    platformSpecifics.put("styleInformation", new HashMap<String, Object>());
    platformSpecifics.put("channelAction", 0);
    platformSpecifics.put("fullScreenIntentClass", ALARM_ACTIVITY);
    Map<String, Object> arguments = new HashMap<>();
    arguments.put("platformSpecifics", platformSpecifics);

    assertEquals(ALARM_ACTIVITY, NotificationDetails.from(arguments).fullScreenIntentClass);
  }

  @Test
  public void withoutClass_usesLaunchActivity() {
    assertSame(launchPendingIntent, fullScreen(null));
    assertSame(launchPendingIntent, fullScreen(""));
  }

  @Test
  public void classNotInManifest_usesLaunchActivity() {
    assertSame(launchPendingIntent, fullScreen(ALARM_ACTIVITY));
  }

  @Test
  public void classInManifest_opensItWithIdAndPayload() {
    ComponentName alarmActivity = new ComponentName(context, ALARM_ACTIVITY);
    shadowOf(context.getPackageManager()).addActivityIfNotPresent(alarmActivity);

    PendingIntent pendingIntent = fullScreen(ALARM_ACTIVITY);

    assertNotSame(launchPendingIntent, pendingIntent);
    assertTrue(shadowOf(pendingIntent).isActivityIntent());
    assertTrue((shadowOf(pendingIntent).getFlags() & PendingIntent.FLAG_IMMUTABLE) != 0);
    Intent intent = shadowOf(pendingIntent).getSavedIntent();
    assertEquals(alarmActivity, intent.getComponent());
    assertNull(intent.getAction());
    assertEquals(7, intent.getIntExtra("notificationId", -1));
    assertEquals("payload", intent.getStringExtra("payload"));
  }
}
