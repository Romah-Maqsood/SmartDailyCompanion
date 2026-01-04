package com.example.smartdailycompanion;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Check if notifications are enabled
        SharedPreferences prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean notificationsEnabled = prefs.getBoolean("notifications", true);

        if (notificationsEnabled && context != null) {
            String title = intent.getStringExtra("title");
            String message = intent.getStringExtra("message");
            int id = intent.getIntExtra("id", 1001);
            int iconResId = intent.getIntExtra("icon", android.R.drawable.ic_dialog_info); // Default icon

            if (title != null && message != null) {
                NotificationHelper.showNotification(context, title, message, id, iconResId);
            }
        }
    }
}