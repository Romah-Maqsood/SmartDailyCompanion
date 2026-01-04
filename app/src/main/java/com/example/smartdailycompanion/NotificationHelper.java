package com.example.smartdailycompanion;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import java.util.Calendar;

public class NotificationHelper {

    private static final String CHANNEL_ID = "daily_companion_channel";
    private static final String CHANNEL_NAME = "Daily Companion Notifications";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Reminders for your daily tasks");

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public static void scheduleDailyReminders(Context context, boolean enable) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (enable) {
            // Schedule morning reminder at 9 AM
            scheduleNotification(context, alarmManager, 9, 0, 1001,
                    "Good Morning!", "Start your day with positive thoughts!", android.R.drawable.ic_dialog_info);

            // Schedule water reminder at 12 PM
            scheduleNotification(context, alarmManager, 12, 0, 1002,
                    "Stay Hydrated!", "Time to drink some water!", android.R.drawable.ic_dialog_info);

            // Schedule task reminder at 6 PM
            scheduleNotification(context, alarmManager, 18, 0, 1003,
                    "Task Reminder", "Review your tasks for today!", android.R.drawable.ic_menu_agenda);

            // Show toast on main thread
            if (context != null) {
                Toast.makeText(context, "Daily reminders scheduled!", Toast.LENGTH_SHORT).show();
            }
        } else {
            cancelAllNotifications(context, alarmManager);
            if (context != null) {
                Toast.makeText(context, "All notifications cancelled!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static void scheduleNotification(Context context, AlarmManager alarmManager,
                                             int hour, int minute, int requestCode,
                                             String title, String message, int iconResId) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("id", requestCode);
        intent.putExtra("icon", iconResId);

        PendingIntent pendingIntent = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
            );
        } else {
            pendingIntent = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT
            );
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If time has passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (alarmManager != null && pendingIntent != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                );
            }
        }
    }

    private static void cancelAllNotifications(Context context, AlarmManager alarmManager) {
        for (int id : new int[]{1001, 1002, 1003}) {
            Intent intent = new Intent(context, NotificationReceiver.class);
            PendingIntent pendingIntent = null;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                pendingIntent = PendingIntent.getBroadcast(
                        context, id, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
                );
            } else {
                pendingIntent = PendingIntent.getBroadcast(
                        context, id, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                );
            }

            if (alarmManager != null && pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
            }
        }
    }

    public static void showNotification(Context context, String title, String message, int id, int iconResId) {
        // Check if context is not null
        if (context == null) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(iconResId)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(id, builder.build());
        }
    }
}