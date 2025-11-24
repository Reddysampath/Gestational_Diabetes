package com.example.gestational_diabetes;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class NotificationReceiver extends BroadcastReceiver {
    public static final String NOTIFICATION_TITLE = "notification_title";
    public static final String NOTIFICATION_CONTENT = "notification_content";
    private static final String CHANNEL_ID = "glucose_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Create notification
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Glucose Reminders",
                    NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle(intent.getStringExtra(NOTIFICATION_TITLE))
                .setContentText(intent.getStringExtra(NOTIFICATION_CONTENT))
                .setSmallIcon(R.drawable.img_8) // Your notification icon
                .setAutoCancel(true)
                .build();

        notificationManager.notify(intent.getIntExtra("request_code", 0), notification);

        // Handle auto-off if needed
        if (intent.getBooleanExtra("auto_off", false)) {
            int requestCode = intent.getIntExtra("request_code", -1);
            if (requestCode != -1) {
                SharedPreferences prefs = context.getSharedPreferences(
                        SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                switch (requestCode) {
                    case SettingsActivity.ALARM_1H_REQUEST_CODE:
                        editor.putBoolean(SettingsActivity.ALARM_1H_STATE, false);
                        break;
                    case SettingsActivity.ALARM_2H_REQUEST_CODE:
                        editor.putBoolean(SettingsActivity.ALARM_2H_STATE, false);
                        break;
                    case SettingsActivity.ALARM_SNACKS_REQUEST_CODE:
                        editor.putBoolean(SettingsActivity.ALARM_SNACKS_STATE, false);
                        break;
                    case SettingsActivity.ALARM_FASTING_REQUEST_CODE:
                        editor.putBoolean(SettingsActivity.ALARM_FASTING_STATE, false);
                        break;
                    case SettingsActivity.ALARM_AFTER_FASTING_REQUEST_CODE:
                        editor.putBoolean(SettingsActivity.ALARM_AFTER_FASTING_STATE, false);
                        break;
                }
                editor.apply();
            }
        }
    }
}