package com.example.gestational_diabetes;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class SettingsActivity extends AppCompatActivity {

    // Constants (unchanged)
    public static final int ALARM_1H_REQUEST_CODE = 1001;
    public static final int ALARM_2H_REQUEST_CODE = 1002;
    public static final int ALARM_SNACKS_REQUEST_CODE = 1003;
    public static final int ALARM_FASTING_REQUEST_CODE = 1004;
    public static final int ALARM_AFTER_FASTING_REQUEST_CODE = 1005;

    public static final String PREFS_NAME = "GlucosePrefs";
    public static final String AFTER_FASTING_KEY = "after_fasting";
    public static final String ONE_HOUR_KEY = "one_hour";
    public static final String TWO_HOURS_KEY = "two_hours";
    public static final String BEFORE_MEAL_KEY = "before_meal";
    public static final String MINIMUM_KEY = "minimum";
    public static final String ALARM_1H_STATE = "alarm_1h_state";
    public static final String ALARM_2H_STATE = "alarm_2h_state";
    public static final String ALARM_SNACKS_STATE = "alarm_snacks_state";
    public static final String ALARM_FASTING_STATE = "alarm_fasting_state";
    public static final String ALARM_AFTER_FASTING_STATE = "alarm_after_fasting_state";

    // UI elements (unchanged)
    private EditText etAfterFasting;
    private EditText etOneHourAfterMeal;
    private EditText etTwoHoursAfterMeal;
    private EditText etBeforeMeal;
    private EditText etMinimumGlucose;
    private Switch switchAlarm1;
    private Switch switchAlarm2;
    private Switch switchAlarm3;
    private Switch switchAlarm4;
    private Switch switchAlarm5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize UI (unchanged)
        switchAlarm1 = findViewById(R.id.switchAlarm1);
        switchAlarm2 = findViewById(R.id.switchAlarm2);
        switchAlarm3 = findViewById(R.id.switchAlarm3);
        switchAlarm4 = findViewById(R.id.switchAlarm4);
        switchAlarm5 = findViewById(R.id.switchAlarm5);
        etAfterFasting = findViewById(R.id.etAfterFasting);
        etOneHourAfterMeal = findViewById(R.id.etOneHourAfterMeal);
        etTwoHoursAfterMeal = findViewById(R.id.etTwoHoursAfterMeal);
        etBeforeMeal = findViewById(R.id.etBeforeMeal);
        etMinimumGlucose = findViewById(R.id.etMinimumGlucose);

        // Load settings (unchanged)
        loadSettings();

        // Set listeners with auto-off functionality
        switchAlarm1.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSwitchState(ALARM_1H_STATE, isChecked);
            if (isChecked) {
                scheduleNotification(60, "1 Hour Reminder",
                        "Time to check your glucose levels after meal!", ALARM_1H_REQUEST_CODE);
                Toast.makeText(this, "1 Hour Reminder: ON", Toast.LENGTH_SHORT).show();
            } else {
                cancelNotification(ALARM_1H_REQUEST_CODE);
                Toast.makeText(this, "1 Hour Reminder: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        switchAlarm2.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSwitchState(ALARM_2H_STATE, isChecked);
            if (isChecked) {
                scheduleNotification(120, "2 Hour Reminder",
                        "Time to check your glucose levels after meal!", ALARM_2H_REQUEST_CODE);
                Toast.makeText(this, "2 Hour Reminder: ON", Toast.LENGTH_SHORT).show();
            } else {
                cancelNotification(ALARM_2H_REQUEST_CODE);
                Toast.makeText(this, "2 Hour Reminder: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        switchAlarm3.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSwitchState(ALARM_SNACKS_STATE, isChecked);
            if (isChecked) {
                scheduleNotification(15, "Snack Reminder",
                        "Time to check your glucose levels after snack!", ALARM_SNACKS_REQUEST_CODE);
                Toast.makeText(this, "Snack Reminder: ON", Toast.LENGTH_SHORT).show();
            } else {
                cancelNotification(ALARM_SNACKS_REQUEST_CODE);
                Toast.makeText(this, "Snack Reminder: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        switchAlarm4.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSwitchState(ALARM_FASTING_STATE, isChecked);
            if (isChecked) {
                scheduleDailyFastingReminder(8, 0, "Fasting Reminder",
                        "Time to check your fasting glucose levels!", ALARM_FASTING_REQUEST_CODE);
                Toast.makeText(this, "Daily Fasting Reminder: ON", Toast.LENGTH_SHORT).show();
            } else {
                cancelNotification(ALARM_FASTING_REQUEST_CODE);
                Toast.makeText(this, "Daily Fasting Reminder: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        switchAlarm5.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSwitchState(ALARM_AFTER_FASTING_STATE, isChecked);
            if (isChecked) {
                scheduleNotification(30, "Post-Fasting Reminder",
                        "Time to check your glucose levels after fasting!", ALARM_AFTER_FASTING_REQUEST_CODE);
                Toast.makeText(this, "After Fasting Reminder: ON", Toast.LENGTH_SHORT).show();
            } else {
                cancelNotification(ALARM_AFTER_FASTING_REQUEST_CODE);
                Toast.makeText(this, "After Fasting Reminder: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        // Navigation buttons (unchanged)
        ImageButton homeButton = findViewById(R.id.home_button);
        ImageButton settingsButton = findViewById(R.id.settings_button);
        ImageButton profileButton = findViewById(R.id.profile_button);

        homeButton.setOnClickListener(v -> {
            saveSettings();
            startActivity(new Intent(SettingsActivity.this, PatientHomePage.class));
            finish();
        });

        settingsButton.setOnClickListener(v ->
                Toast.makeText(this, "You're already in Settings", Toast.LENGTH_SHORT).show());

        profileButton.setOnClickListener(v -> {
            saveSettings();
            startActivity(new Intent(SettingsActivity.this, PatientProfileActivity.class));
        });
    }
    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        etAfterFasting.setText(prefs.getString(AFTER_FASTING_KEY, ""));
        etOneHourAfterMeal.setText(prefs.getString(ONE_HOUR_KEY, ""));
        etTwoHoursAfterMeal.setText(prefs.getString(TWO_HOURS_KEY, ""));
        etBeforeMeal.setText(prefs.getString(BEFORE_MEAL_KEY, ""));
        etMinimumGlucose.setText(prefs.getString(MINIMUM_KEY, ""));

        switchAlarm1.setChecked(prefs.getBoolean(ALARM_1H_STATE, false));
        switchAlarm2.setChecked(prefs.getBoolean(ALARM_2H_STATE, false));
        switchAlarm3.setChecked(prefs.getBoolean(ALARM_SNACKS_STATE, false));
        switchAlarm4.setChecked(prefs.getBoolean(ALARM_FASTING_STATE, false));
        switchAlarm5.setChecked(prefs.getBoolean(ALARM_AFTER_FASTING_STATE, false));
    }

    private void saveSettings() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(AFTER_FASTING_KEY, etAfterFasting.getText().toString());
        editor.putString(ONE_HOUR_KEY, etOneHourAfterMeal.getText().toString());
        editor.putString(TWO_HOURS_KEY, etTwoHoursAfterMeal.getText().toString());
        editor.putString(BEFORE_MEAL_KEY, etBeforeMeal.getText().toString());
        editor.putString(MINIMUM_KEY, etMinimumGlucose.getText().toString());

        editor.putBoolean(ALARM_1H_STATE, switchAlarm1.isChecked());
        editor.putBoolean(ALARM_2H_STATE, switchAlarm2.isChecked());
        editor.putBoolean(ALARM_SNACKS_STATE, switchAlarm3.isChecked());
        editor.putBoolean(ALARM_FASTING_STATE, switchAlarm4.isChecked());
        editor.putBoolean(ALARM_AFTER_FASTING_STATE, switchAlarm5.isChecked());

        editor.apply();
    }

    private void saveSwitchState(String key, boolean state) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putBoolean(key, state)
                .apply();
    }
    // Rest of your existing methods (loadSettings, saveSettings, saveSwitchState) remain unchanged

    private void scheduleNotification(int delayMinutes, String title, String content, int requestCode) {
        // Check for permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
                Toast.makeText(this, "Please grant exact alarm permission", Toast.LENGTH_LONG).show();
                return;
            }
        }

        Intent notificationIntent = new Intent(this, NotificationReceiver.class);
        notificationIntent.putExtra(NotificationReceiver.NOTIFICATION_TITLE, title);
        notificationIntent.putExtra(NotificationReceiver.NOTIFICATION_CONTENT, content);
        notificationIntent.putExtra("request_code", requestCode);
        notificationIntent.putExtra("auto_off", true); // Add auto-off flag

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        long triggerTime = System.currentTimeMillis() + (delayMinutes * 60 * 1000);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    private void scheduleDailyFastingReminder(int hourOfDay, int minute, String title, String content, int requestCode) {
        Intent notificationIntent = new Intent(this, NotificationReceiver.class);
        notificationIntent.putExtra(NotificationReceiver.NOTIFICATION_TITLE, title);
        notificationIntent.putExtra(NotificationReceiver.NOTIFICATION_CONTENT, content);
        notificationIntent.putExtra("request_code", requestCode);
        notificationIntent.putExtra("auto_off", true); // Add auto-off flag

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent);
    }

    private void cancelNotification(int requestCode) {
        Intent notificationIntent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                requestCode,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveSettings();
    }
}