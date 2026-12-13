package com.example.alphaproject;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.Calendar;
import java.util.TimeZone;

final class DailyReminder {
    static final String ACTION_DUE = "com.example.alphaproject.REMINDER_DUE";
    static final String EXTRA_DUE_AT = "due_at";
    static final int NOTIFICATION_ID = 4;
    private static final String LEGACY_CHANNEL = "daily_play_reminder";
    private static final String HEADS_UP_CHANNEL = "daily_play_reminder_alerts";

    private DailyReminder() {}

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("daily_play_reminder", Context.MODE_PRIVATE);
    }

    static boolean enabled(Context context) {
        return preferences(context).getBoolean("enabled", false);
    }

    static int hour(Context context) {
        return preferences(context).getInt("hour", 18);
    }

    static int minute(Context context) {
        return preferences(context).getInt("minute", 0);
    }

    static boolean playedToday(Context context, long now) {
        long playedAt = preferences(context).getLong("played_at", 0);
        return playedAt > 0 && sameDay(playedAt, now, TimeZone.getDefault());
    }

    static void setPlayedAt(Context context, long at) {
        preferences(context).edit().putLong("played_at", at).apply();
        if (at != 0) notifications(context).cancel(NOTIFICATION_ID);
    }

    static void enable(Context context, int hour, int minute) {
        preferences(context).edit().putBoolean("enabled", true)
                .putInt("hour", hour).putInt("minute", minute).apply();
        createChannel(context);
        scheduleNext(context);
    }

    static void disable(Context context) {
        preferences(context).edit().putBoolean("enabled", false).apply();
        PendingIntent alarm = pendingAlarm(context, 0, PendingIntent.FLAG_NO_CREATE);
        if (alarm != null) {
            context.getSystemService(AlarmManager.class).cancel(alarm);
            alarm.cancel();
        }
        notifications(context).cancel(NOTIFICATION_ID);
    }

    static void scheduleNext(Context context) {
        if (enabled(context)) {
            scheduleAt(context, nextTime(System.currentTimeMillis(), hour(context), minute(context),
                    TimeZone.getDefault()));
        }
    }

    static void scheduleAt(Context context, long dueAt) {
        AlarmManager manager = context.getSystemService(AlarmManager.class);
        PendingIntent alarm = pendingAlarm(context, dueAt, PendingIntent.FLAG_UPDATE_CURRENT);
        if (exactAvailable(context)) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, alarm);
                return;
            } catch (SecurityException ignored) {
                // Android can revoke exact-alarm access between the check and the call.
            }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, alarm);
    }

    private static PendingIntent pendingAlarm(Context context, long dueAt, int flags) {
        Intent intent = new Intent(context, ReminderReceiver.class)
                .setAction(ACTION_DUE).putExtra(EXTRA_DUE_AT, dueAt);
        return PendingIntent.getBroadcast(context, 4, intent, flags | PendingIntent.FLAG_IMMUTABLE);
    }

    static boolean exactAvailable(Context context) {
        return Build.VERSION.SDK_INT < 31
                || context.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }

    static boolean hasPermission(Context context) {
        return Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean notificationsEnabled(Context context) {
        if (!hasPermission(context) || !notifications(context).areNotificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = notifications(context).getNotificationChannel(channelId(context));
            return channel == null || channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
        }
        return true;
    }

    static void notifyIfNeeded(Context context, long dueAt, long now) {
        if (!enabled(context) || dueAt <= 0 || !sameDay(dueAt, now, TimeZone.getDefault())
                || playedToday(context, now) || !notificationsEnabled(context)) return;
        createChannel(context);
        PendingIntent open = PendingIntent.getActivity(context, 4, new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, channelId(context))
                : new Notification.Builder(context)
                        .setPriority(Notification.PRIORITY_HIGH)
                        .setDefaults(Notification.DEFAULT_SOUND);
        Notification notification = builder.setSmallIcon(R.drawable.ic_play_reminder)
                .setContentTitle(context.getString(R.string.reminder_notification_title))
                .setContentText(context.getString(R.string.reminder_notification_body))
                .setContentIntent(open)
                .setAutoCancel(true).build();
        notifications(context).notify(NOTIFICATION_ID, notification);
    }

    private static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            notifications(context).createNotificationChannel(new NotificationChannel(channelId(context),
                    context.getString(R.string.reminder_title), NotificationManager.IMPORTANCE_HIGH));
        }
    }

    @androidx.annotation.RequiresApi(26)
    private static String channelId(Context context) {
        NotificationChannel older = notifications(context).getNotificationChannel(LEGACY_CHANNEL);
        // An existing channel cannot be promoted. Respect deliberate changes to it.
        if (older != null && (older.getImportance() != NotificationManager.IMPORTANCE_DEFAULT
                || older.getSound() == null
                || (Build.VERSION.SDK_INT >= 29 && older.hasUserSetImportance()))) {
            return LEGACY_CHANNEL;
        }
        return HEADS_UP_CHANNEL;
    }

    private static NotificationManager notifications(Context context) {
        return context.getSystemService(NotificationManager.class);
    }

    static boolean sameDay(long first, long second, TimeZone zone) {
        Calendar a = Calendar.getInstance(zone);
        Calendar b = Calendar.getInstance(zone);
        a.setTimeInMillis(first);
        b.setTimeInMillis(second);
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    static long nextTime(long now, int hour, int minute, TimeZone zone) {
        Calendar time = Calendar.getInstance(zone);
        time.setTimeInMillis(now);
        time.set(Calendar.HOUR_OF_DAY, hour);
        time.set(Calendar.MINUTE, minute);
        time.set(Calendar.SECOND, 0);
        time.set(Calendar.MILLISECOND, 0);
        if (time.getTimeInMillis() <= now) {
            time.add(Calendar.DAY_OF_YEAR, 1);
            time.set(Calendar.HOUR_OF_DAY, hour);
            time.set(Calendar.MINUTE, minute);
        }
        return time.getTimeInMillis();
    }
}
