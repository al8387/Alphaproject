package com.example.alphaproject;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public final class ReminderActivity extends AppCompatActivity {
    private TextView status;
    private Button playedButton;
    private Button stopButton;
    private Button exactButton;
    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> render());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_reminder);
        ScreenMenu.bind(this, ReminderActivity.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reminder_root), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int pad = Math.round(16 * getResources().getDisplayMetrics().density);
            view.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad);
            return insets;
        });

        status = findViewById(R.id.reminder_status);
        playedButton = findViewById(R.id.reminder_played);
        stopButton = findViewById(R.id.reminder_stop);
        exactButton = findViewById(R.id.reminder_exact);
        exactButton.setOnClickListener(view -> openExactAlarmSettings());
        findViewById(R.id.reminder_choose_time).setOnClickListener(view -> chooseTime());
        playedButton.setOnClickListener(view -> {
            long now = System.currentTimeMillis();
            DailyReminder.setPlayedAt(this, DailyReminder.playedToday(this, now) ? 0 : now);
            render();
        });
        stopButton.setOnClickListener(view -> {
            DailyReminder.disable(this);
            render();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void chooseTime() {
        Calendar defaultTime = Calendar.getInstance();
        defaultTime.add(Calendar.MINUTE, 1);
        int hour = DailyReminder.enabled(this) ? DailyReminder.hour(this)
                : defaultTime.get(Calendar.HOUR_OF_DAY);
        int minute = DailyReminder.enabled(this) ? DailyReminder.minute(this)
                : defaultTime.get(Calendar.MINUTE);
        new TimePickerDialog(this, (picker, chosenHour, chosenMinute) -> {
            DailyReminder.enable(this, chosenHour, chosenMinute);
            if (Build.VERSION.SDK_INT >= 33 && !DailyReminder.hasPermission(this)) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
            render();
        }, hour, minute, DateFormat.is24HourFormat(this)).show();
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31 && !DailyReminder.exactAvailable(this)) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName()));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException ignored) {
                Toast.makeText(this, R.string.reminder_exact_unavailable, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void render() {
        long now = System.currentTimeMillis();
        boolean played = DailyReminder.playedToday(this, now);
        playedButton.setText(played ? R.string.reminder_reset_played : R.string.reminder_mark_played);
        boolean enabled = DailyReminder.enabled(this);
        stopButton.setEnabled(enabled);
        boolean exact = DailyReminder.exactAvailable(this);
        exactButton.setVisibility(enabled && !exact ? View.VISIBLE : View.GONE);
        if (!enabled) {
            status.setText(R.string.reminder_off);
        } else if (!DailyReminder.notificationsEnabled(this)) {
            status.setText(R.string.reminder_notifications_off);
        } else {
            TimeZone zone = TimeZone.getDefault();
            long next = DailyReminder.nextTime(now, DailyReminder.hour(this),
                    DailyReminder.minute(this), zone);
            String when = getString(DailyReminder.sameDay(now, next, zone)
                    ? R.string.reminder_today : R.string.reminder_tomorrow);
            String displayTime = DateFormat.getTimeFormat(this).format(new Date(next));
            status.setText(getString(exact ? R.string.reminder_enabled
                    : R.string.reminder_enabled_approx, when, displayTime));
            if (played) status.append("\n" + getString(R.string.reminder_skips_today));
        }
    }
}
