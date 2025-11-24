package com.example.gestational_diabetes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class PatientHomePage extends AppCompatActivity {

    private Button btnBloodGlucose, btnWeightGain, btnExercise, btnFetalKick;
    private Button btnTherapy, btnDoctorReport, btnDetails;
    private ImageButton homeButton, profileButton, settingsButton;
    private TextView tvPatientId; // Display patient ID
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patienthomepage);

        SharedPreferences prefs = getSharedPreferences(PatientLoginActivity.PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(PatientLoginActivity.KEY_IS_LOGGED_IN, false);
        username = prefs.getString(PatientLoginActivity.KEY_USERNAME, null);

        if (!isLoggedIn || username == null) {
            PatientLoginActivity.logout(this);
            return;
        }

        initializeViews();
        setupButtonListeners();
        setupNavigationListeners();
        fetchAndDisplayPatientId(username); // 👈 Fetch and show patient_id
    }

    private void initializeViews() {
        btnBloodGlucose = findViewById(R.id.btnBloodGlucose);
        btnWeightGain = findViewById(R.id.btnWeightGain);
        btnExercise = findViewById(R.id.btnExercise);
        btnFetalKick = findViewById(R.id.btnFetalKick);
        btnTherapy = findViewById(R.id.btnTherapy);
        btnDoctorReport = findViewById(R.id.btnDoctorReport);
        btnDetails = findViewById(R.id.btnDetails);

        homeButton = findViewById(R.id.home_button);
        profileButton = findViewById(R.id.profile_button);
        settingsButton = findViewById(R.id.settings_button);

        tvPatientId = findViewById(R.id.tvPatientId); // 👈 Initialize patient ID TextView
    }

    private void setupNavigationListeners() {
        homeButton.setOnClickListener(v -> {
            startActivityWithUsername(PatientHomePage.class);
            highlightSelectedNavButton(homeButton);
        });

        profileButton.setOnClickListener(v -> {
            Intent profileIntent = new Intent(PatientHomePage.this, PatientProfileActivity.class);
            profileIntent.putExtra("USERNAME", username);
            startActivity(profileIntent);
            highlightSelectedNavButton(profileButton);
        });

        settingsButton.setOnClickListener(v -> {
            startActivityWithUsername(SettingsActivity.class);
            highlightSelectedNavButton(settingsButton);
        });
    }

    private void highlightSelectedNavButton(ImageButton selectedButton) {
        homeButton.setSelected(false);
        profileButton.setSelected(false);
        settingsButton.setSelected(false);
        selectedButton.setSelected(true);
    }

    private void setupButtonListeners() {
        btnBloodGlucose.setOnClickListener(v -> startActivityWithUsername(BloodglucoseEntry.class));
        btnWeightGain.setOnClickListener(v -> startActivityWithUsername(WeightGainActivity.class));
        btnExercise.setOnClickListener(v -> startActivityWithUsername(VideoPlayerActivity.class));
        btnFetalKick.setOnClickListener(v -> startActivityWithUsername(FetalKickActivity.class));
        btnTherapy.setOnClickListener(v -> startActivityWithUsername(TherapyActivity.class));
        btnDoctorReport.setOnClickListener(v -> startActivityWithUsername(DoctorReportActivity.class));
        btnDetails.setOnClickListener(v -> startActivityWithUsername(PatientDetailEnterActivity.class));
    }

    private void startActivityWithUsername(Class<?> cls) {
        Intent intent = new Intent(this, cls);
        intent.putExtra("Username", username);
        startActivity(intent);
    }

    private void fetchAndDisplayPatientId(String username) {
        String url = "http://192.168.110.171/gestational_diabetes/get_id.php";

        try {
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonRequest,
                    response -> {
                        try {
                            if (response.getBoolean("success")) {
                                String patientId = response.getString("patient_id");
                                tvPatientId.setText("Patient ID: " + patientId);
                            } else {
                                Toast.makeText(PatientHomePage.this, response.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    },
                    error -> {
                        error.printStackTrace();
                        Toast.makeText(PatientHomePage.this, "Error fetching Patient ID", Toast.LENGTH_SHORT).show();
                    }
            );

            Volley.newRequestQueue(this).add(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences(PatientLoginActivity.PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(PatientLoginActivity.KEY_IS_LOGGED_IN, false);
        if (!isLoggedIn) {
            PatientLoginActivity.logout(this);
        } else {
            highlightSelectedNavButton(homeButton);
        }
    }
}
