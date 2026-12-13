package com.example.alphaproject;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!DailyReminder.enabled(context)) return;
        if (DailyReminder.ACTION_DUE.equals(intent.getAction())) {
            DailyReminder.notifyIfNeeded(context,
                    intent.getLongExtra(DailyReminder.EXTRA_DUE_AT, 0), System.currentTimeMillis());
        }
        DailyReminder.scheduleNext(context);
    }
}
