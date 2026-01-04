package com.example.smartdailycompanion;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends BaseActivity {

    private TextView welcomeTextView;
    private Button logoutButton;
    private FirebaseAuth mAuth;
    private MaterialCardView waterTrackerCard, motivationCard, favoritesCard, addTaskCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();

        initializeViews();
        setupClickListeners();
        displayWelcomeMessage();
        setupBottomNavigation(); // Use the shared navigation logic
    }

    @Override
    protected int getNavigationMenuItemId() {
        return R.id.navigation_home;
    }

    private void initializeViews() {
        welcomeTextView = findViewById(R.id.welcome_textview);
        waterTrackerCard = findViewById(R.id.water_tracker_card);
        motivationCard = findViewById(R.id.motivation_card);
        favoritesCard = findViewById(R.id.favorites_card);
        addTaskCard = findViewById(R.id.add_task_card);
        logoutButton = findViewById(R.id.logout_button);
    }

    private void setupClickListeners() {
        addTaskCard.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AddTaskActivity.class)));

        waterTrackerCard.setOnClickListener(v -> 
            startActivity(new Intent(HomeActivity.this, WaterTrackerActivity.class)));

        motivationCard.setOnClickListener(v -> 
            startActivity(new Intent(HomeActivity.this, MotivationActivity.class)));

        favoritesCard.setOnClickListener(v -> 
            startActivity(new Intent(HomeActivity.this, FavoritesActivity.class)));

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void displayWelcomeMessage() {
        if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().getEmail() != null) {
            String email = mAuth.getCurrentUser().getEmail();
            String username = email.substring(0, email.indexOf("@"));
            welcomeTextView.setText("Hi, " + username);
        } else {
            welcomeTextView.setText("Hi, User!");
        }
    }
}
