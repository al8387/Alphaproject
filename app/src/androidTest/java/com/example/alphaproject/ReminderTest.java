package com.example.alphaproject;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.Context;
import android.os.SystemClock;
import android.widget.TimePicker;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class ReminderTest {
    private Context context;
    private boolean wasEnabled;
    private int oldHour;
    private int oldMinute;
    private long oldPlayedAt;

    @Before
    public void rememberPreviousState() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        wasEnabled = DailyReminder.enabled(context);
        oldHour = DailyReminder.hour(context);
        oldMinute = DailyReminder.minute(context);
        oldPlayedAt = DailyReminder.preferences(context).getLong("played_at", 0);
        DailyReminder.disable(context);
        DailyReminder.setPlayedAt(context, 0);
    }

    @After
    public void restorePreviousState() {
        DailyReminder.disable(context);
        DailyReminder.setPlayedAt(context, oldPlayedAt);
        if (wasEnabled) DailyReminder.enable(context, oldHour, oldMinute);
    }

    @Test
    public void opensTimePickerFromMenuAndSavesTime() {
        assumeTrue(DailyReminder.hasPermission(context));
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.screen_menu)).perform(click());
            onView(withText(R.string.reminder_title)).perform(click());
            onView(withId(R.id.reminder_choose_time)).perform(click());
            onView(isAssignableFrom(TimePicker.class)).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).perform(click());
            assertTrue(DailyReminder.enabled(context));

            onView(withId(R.id.reminder_played)).perform(click())
                    .check(matches(withText(R.string.reminder_reset_played)));
            assertTrue(DailyReminder.playedToday(context, System.currentTimeMillis()));
            onView(withId(R.id.reminder_stop)).perform(click());
            assertFalse(DailyReminder.enabled(context));
        }
    }

    @Test
    public void deliversRealNotificationAndSkipsIfAlreadyPlayed() throws InterruptedException {
        assumeTrue(DailyReminder.exactAvailable(context)
                && DailyReminder.notificationsEnabled(context));
        Calendar now = Calendar.getInstance();
        DailyReminder.enable(context, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));
        long dueAt = System.currentTimeMillis() + 1500;
        DailyReminder.scheduleAt(context, dueAt);
        long deadline = SystemClock.uptimeMillis() + 12000;
        while (!hasReminderSince(dueAt) && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(100);
        }
        assertTrue("Expected the scheduled Android notification", hasReminderSince(dueAt));
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        for (android.service.notification.StatusBarNotification notice : manager.getActiveNotifications()) {
            if (notice.getId() == DailyReminder.NOTIFICATION_ID && notice.getPostTime() >= dueAt) {
                assertEquals(context.getString(R.string.reminder_notification_title),
                        notice.getNotification().extras.getCharSequence(android.app.Notification.EXTRA_TITLE));
                assertTrue("Notification must not arrive before the alarm",
                        notice.getPostTime() >= dueAt);
                if (android.os.Build.VERSION.SDK_INT < 26) {
                    assertTrue(notice.getNotification().priority >= android.app.Notification.PRIORITY_HIGH);
                    assertTrue((notice.getNotification().defaults & android.app.Notification.DEFAULT_SOUND) != 0);
                }
            }
        }

        long playedAt = System.currentTimeMillis();
        DailyReminder.setPlayedAt(context, playedAt);
        deadline = SystemClock.uptimeMillis() + 3000;
        while (hasReminder() && SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(50);
        }
        assertFalse("Marking played clears the existing reminder", hasReminder());

        // Verify the receiver actually processes a due event, without depending on
        // Android's throttling of two wake-up alarms a few seconds apart.
        java.util.concurrent.CountDownLatch delivered = new java.util.concurrent.CountDownLatch(1);
        Intent due = new Intent(context, ReminderReceiver.class)
                .setAction(DailyReminder.ACTION_DUE)
                .putExtra(DailyReminder.EXTRA_DUE_AT, playedAt);
        context.sendOrderedBroadcast(due, null, new BroadcastReceiver() {
            @Override
            public void onReceive(Context receiverContext, Intent intent) {
                delivered.countDown();
            }
        }, null, Activity.RESULT_OK, null, null);
        assertTrue("The reminder receiver finished",
                delivered.await(5, java.util.concurrent.TimeUnit.SECONDS));
        SystemClock.sleep(300);
        assertFalse("No reminder is expected after playing today", hasReminder());
    }

    private boolean hasReminder() {
        return hasReminderSince(0);
    }

    private boolean hasReminderSince(long earliest) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        for (android.service.notification.StatusBarNotification notice : manager.getActiveNotifications()) {
            if (notice.getId() == DailyReminder.NOTIFICATION_ID && notice.getPostTime() >= earliest) return true;
        }
        return false;
    }
}
