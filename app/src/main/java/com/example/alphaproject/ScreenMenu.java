package com.example.alphaproject;

import android.content.Intent;
import android.view.View;
import android.widget.PopupMenu;

import androidx.appcompat.app.AppCompatActivity;

final class ScreenMenu {
    private ScreenMenu() {}

    static void bind(AppCompatActivity activity, Class<?> currentScreen) {
        View button = activity.findViewById(R.id.screen_menu);
        button.setOnClickListener(view -> {
            PopupMenu popup = new PopupMenu(activity, view);
            popup.getMenuInflater().inflate(R.menu.alpha_screens, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                Class<?> target;
                if (item.getItemId() == R.id.menu_photo) {
                    target = MainActivity.class;
                } else if (item.getItemId() == R.id.menu_chat) {
                    target = OnitamaChatActivity.class;
                } else if (item.getItemId() == R.id.menu_canvas) {
                    target = CanvasAnimationActivity.class;
                } else if (item.getItemId() == R.id.menu_reminder) {
                    target = ReminderActivity.class;
                } else if (item.getItemId() == R.id.menu_sound) {
                    target = SoundEffectActivity.class;
                } else {
                    return false;
                }
                if (target != currentScreen) {
                    Intent intent = new Intent(activity, target)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
                return true;
            });
            popup.show();
        });
    }
}

