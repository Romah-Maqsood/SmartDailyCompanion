package com.example.smartdailycompanion;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WaterTrackerActivity extends AppCompatActivity {

    private TextView waterCountTextView, dateTextView;
    private Button addGlassButton, resetButton;
    private SharedPreferences sharedPreferences;
    private int waterCount = 0;
    private String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_water_tracker);

        sharedPreferences = getSharedPreferences("WaterPrefs", MODE_PRIVATE);
        currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        initializeViews();
        loadWaterCount();
        setupClickListeners();
    }

    private void initializeViews() {
        waterCountTextView = findViewById(R.id.water_count_textview);
        dateTextView = findViewById(R.id.date_textview);
        addGlassButton = findViewById(R.id.add_glass_button);
        resetButton = findViewById(R.id.reset_button);

        dateTextView.setText("Today: " + currentDate);
    }

    private void loadWaterCount() {
        String savedDate = sharedPreferences.getString("last_date", "");
        if (currentDate.equals(savedDate)) {
            waterCount = sharedPreferences.getInt("water_count", 0);
        } else {
            waterCount = 0;
            sharedPreferences.edit()
                    .putString("last_date", currentDate)
                    .putInt("water_count", 0)
                    .apply();
        }
        updateWaterDisplay();
    }

    private void setupClickListeners() {
        addGlassButton.setOnClickListener(v -> {
            waterCount++;
            sharedPreferences.edit()
                    .putInt("water_count", waterCount)
                    .putString("last_date", currentDate)
                    .apply();
            updateWaterDisplay();

            if (waterCount >= 8) {
                Toast.makeText(this, "Great! You've reached your daily goal! 🎉", Toast.LENGTH_SHORT).show();
            }
        });

        resetButton.setOnClickListener(v -> {
            waterCount = 0;
            sharedPreferences.edit()
                    .putInt("water_count", 0)
                    .apply();
            updateWaterDisplay();
            Toast.makeText(this, "Counter reset", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateWaterDisplay() {
        waterCountTextView.setText(waterCount + " glasses");

        // Update goal progress
        int goal = 8; // 8 glasses per day
        if (waterCount >= goal) {
            waterCountTextView.setText("🎉 " + waterCount + " glasses - Goal Achieved!");
        }
    }
}