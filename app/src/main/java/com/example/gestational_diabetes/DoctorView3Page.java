package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class DoctorView3Page extends AppCompatActivity {

    // Constants - Updated to match PatientReportActivity
    private static final String SAVE_URL = "http://192.168.110.171/gestational_diabetes/save_doctor_view.php";
    private static final String PATIENT_ID_KEY = "PATIENT_ID"; // Changed to match PatientReportActivity

    // UI Elements
    private CheckBox cbLowRisk, cbModerateRisk, cbHighRisk;
    private Button btnDone;
    private TextView tvPatientId;
    private ImageButton homeButton, searchButtonNav, profileButton;

    // Variables
    private String patientId;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctorview3page);

        // Get intent data - updated to match PatientReportActivity's keys
        Intent intent = getIntent();
        patientId = intent.getStringExtra(PATIENT_ID_KEY); // Now matches sender's key
        username = intent.getStringExtra("USERNAME");

        // Debug log to verify received data
        Log.d("DoctorView3Page", "Received patient ID: " + patientId);
        Log.d("DoctorView3Page", "Received username: " + username);

        // Initialize UI Elements
        initializeViews();

        // Verify patient ID was received
        if (patientId == null || patientId.isEmpty()) {
            Toast.makeText(this, "Patient ID not found", Toast.LENGTH_SHORT).show();
            Log.e("DoctorView3Page", "No patient ID received");
            finish();
            return;
        }

        // Set patient ID in the TextView
        tvPatientId.setText("Patient ID: " + patientId);

        // Setup UI components
        setupCheckboxes();
        setupNavigationButtons();
        setupDoneButton();
    }

    private void initializeViews() {
        tvPatientId = findViewById(R.id.tvPatientId);
        cbLowRisk = findViewById(R.id.cbLowRisk);
        cbModerateRisk = findViewById(R.id.cbModerateRisk);
        cbHighRisk = findViewById(R.id.cbHighRisk);
        btnDone = findViewById(R.id.btnDone);
        homeButton = findViewById(R.id.home_button);
        searchButtonNav = findViewById(R.id.search_button_nav);
        profileButton = findViewById(R.id.profile_button);
    }

    private void setupCheckboxes() {
        cbLowRisk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbModerateRisk.setChecked(false);
                cbHighRisk.setChecked(false);
            }
        });

        cbModerateRisk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbLowRisk.setChecked(false);
                cbHighRisk.setChecked(false);
            }
        });

        cbHighRisk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbLowRisk.setChecked(false);
                cbModerateRisk.setChecked(false);
            }
        });
    }

    private void setupNavigationButtons() {
        // Home button
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorHomePage.class);
            intent.putExtra(PATIENT_ID_KEY, patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });

        // Search/Add Patient button
        searchButtonNav.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreatePatientProfileActivity.class);
        });

        // Profile button
        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorProfileActivity.class);
        });
    }

    private void setupDoneButton() {
        btnDone.setOnClickListener(v -> {
            String riskLevel = getSelectedRiskLevel();

            if (riskLevel.equals("No Risk Selected")) {
                Toast.makeText(this, "Please select a risk level", Toast.LENGTH_SHORT).show();
                return;
            }

            saveDataToDatabase(patientId, riskLevel);
        });
    }

    private String getSelectedRiskLevel() {
        if (cbLowRisk.isChecked()) return "Low Risk";
        if (cbModerateRisk.isChecked()) return "Moderate Risk";
        if (cbHighRisk.isChecked()) return "High Risk";
        return "No Risk Selected";
    }

    private void saveDataToDatabase(String patientId, String riskLevel) {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, SAVE_URL,
                response -> handleSaveResponse(response),
                error -> handleSaveError(error)) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("patient_id", patientId);
                params.put("risk_level", riskLevel);
                return params;
            }
        };
        queue.add(request);
    }

    private void handleSaveResponse(String response) {
        try {
            JSONObject jsonResponse = new JSONObject(response);
            if (jsonResponse.getBoolean("success")) {
                Toast.makeText(this, "Risk level saved successfully", Toast.LENGTH_SHORT).show();
                navigateToDoctorView4Page();
            } else {
                String error = jsonResponse.optString("error", "Unknown error occurred");
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e("DoctorView3Page", "JSON parsing error", e);
            Toast.makeText(this, "Error processing response", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSaveError(VolleyError error) {
        Log.e("DoctorView3Page", "Volley error", error);
        Toast.makeText(this, "Network error occurred", Toast.LENGTH_SHORT).show();
    }

    private void navigateToDoctorView4Page() {
        Intent intent = new Intent(this, DoctorView4Page.class);
        intent.putExtra(PATIENT_ID_KEY, patientId);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        finish();
    }
}