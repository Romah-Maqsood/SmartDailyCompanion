package com.example.smartdailycompanion;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends BaseActivity {

    private SwitchMaterial darkModeSwitch, notificationSwitch;
    private Button testNotificationButton;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        initializeViews();
        loadPreferences();
        setupSwitchListeners();
        setupButtonListeners();

        NotificationHelper.createNotificationChannel(this);
        setupBottomNavigation();
    }

    @Override
    protected int getNavigationMenuItemId() {
        return R.id.navigation_profile;
    }

    private void initializeViews() {
        darkModeSwitch = findViewById(R.id.dark_mode_switch);
        notificationSwitch = findViewById(R.id.notification_switch);
        testNotificationButton = findViewById(R.id.test_notification_button);
    }

    private void loadPreferences() {
        boolean isDarkMode = sharedPreferences.getBoolean("dark_mode", false);
        boolean notificationsEnabled = sharedPreferences.getBoolean("notifications", true);

        darkModeSwitch.setChecked(isDarkMode);
        notificationSwitch.setChecked(notificationsEnabled);
    }

    private void setupSwitchListeners() {
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            recreate(); // Recreate the activity to apply the theme change immediately
        });

        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
            NotificationHelper.scheduleDailyReminders(this, isChecked);
            Toast.makeText(this, isChecked ? "Notifications Enabled" : "Notifications Disabled", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupButtonListeners() {
        testNotificationButton.setOnClickListener(v -> {
            NotificationHelper.showNotification(this,
                    "Test Notification",
                    "Your notifications are working perfectly! Check status bar.",
                    999,
                    R.drawable.ic_notifications);
            Toast.makeText(this, "Test notification sent!", Toast.LENGTH_LONG).show();
        });
    }
}