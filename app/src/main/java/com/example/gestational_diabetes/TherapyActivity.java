package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class TherapyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_therapy);

        // Initialize the back button and set its click listener to navigate to PatientHomePage
        ImageButton backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(TherapyActivity.this, PatientHomePage.class);
            startActivity(intent);
            finish();
        });

        // Initialize buttons for therapy options
        Button btnPharmacotherapy = findViewById(R.id.btn_pharmacotherapy);
        Button btnNutrition = findViewById(R.id.btn_nutrition);

        // Set click listeners for therapy options
        btnPharmacotherapy.setOnClickListener(v ->
                startActivity(new Intent(TherapyActivity.this, Pharmacotherapy.class))
        );

        btnNutrition.setOnClickListener(v ->
                startActivity(new Intent(TherapyActivity.this, MedicalTherapy.class))
        );

        // Handle bottom navigation clicks
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(TherapyActivity.this, PatientHomePage.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(TherapyActivity.this, PatientProfileActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(TherapyActivity.this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }
}
