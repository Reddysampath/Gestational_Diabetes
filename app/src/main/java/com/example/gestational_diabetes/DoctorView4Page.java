package com.example.gestational_diabetes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DoctorView4Page extends AppCompatActivity {

    private String patientId;
    private String username;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "DoctorPrefs";
    private static final String KEY_USERNAME = "doctor_username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctorview4page);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Get patient ID from intent
        patientId = getIntent().getStringExtra("PATIENT_ID");

        // Get username from SharedPreferences
        username = sharedPreferences.getString(KEY_USERNAME, null);

        if (patientId == null) {
            Toast.makeText(this, "No patient selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (username == null) {
            Toast.makeText(this, "Doctor username not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
    }

    private void initializeViews() {
        // Main function buttons
        Button btnBloodGlucose = findViewById(R.id.btn_blood_glucose);
        Button btnWeightGain = findViewById(R.id.btn_weight_gain);
        Button btnFetalKick = findViewById(R.id.btn_fetal_kick);
        Button btnAddReport = findViewById(R.id.btn_add_report);

        // Bottom navigation buttons
        ImageButton homeButton = findViewById(R.id.home_button);
        ImageButton addPatientButton = findViewById(R.id.add_patient_button);
        ImageButton profileButton = findViewById(R.id.profile_button);

        // Set click listeners for main buttons
        btnBloodGlucose.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, BloodGlucoseHistory.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnWeightGain.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, WeightGainHistory.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnFetalKick.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, FetalKickHistory.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnAddReport.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, PatientReportActivity.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        // Set click listeners for bottom navigation
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, DoctorHomePage.class);
            intent.putExtra("PATIENT_ID", patientId);
            startActivity(intent);
            finish();
        });

        addPatientButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, CreatePatientProfileActivity.class);
            startActivity(intent);
            finish();
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorView4Page.this, DoctorProfileActivity.class);
            startActivity(intent);
            finish();
        });
    }
}