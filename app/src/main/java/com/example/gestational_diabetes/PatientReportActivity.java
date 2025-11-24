package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class PatientReportActivity extends AppCompatActivity {

    private EditText patientId, scanName, suggestions;
    private Button submitButton;
    private ImageButton backButton, homeButton, addPatientButton, profileButton;
    private RequestQueue requestQueue;
    private String username;
    private String currentPatientId;

    private static final String SUBMIT_URL = "http://192.168.110.171/gestational_diabetes/save_reports.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_report);

        // Get intent data
        username = getIntent().getStringExtra("USERNAME");
        currentPatientId = getIntent().getStringExtra("PATIENT_ID");

        // Initialize UI elements
        initializeViews();
        setupNavigationButtons();

        requestQueue = Volley.newRequestQueue(this);

        // Set patient ID if passed from previous activity
        if (currentPatientId != null) {
            patientId.setText(currentPatientId);
        }

        submitButton.setOnClickListener(v -> validateAndSubmit());
    }

    private void initializeViews() {
        patientId = findViewById(R.id.et_patient_id);
        scanName = findViewById(R.id.et_scan_name);
        suggestions = findViewById(R.id.et_suggestions);
        submitButton = findViewById(R.id.btn_submit);
        backButton = findViewById(R.id.btn_back);

        // Bottom navigation buttons
        homeButton = findViewById(R.id.home_button);
        addPatientButton = findViewById(R.id.search_button_nav);
        profileButton = findViewById(R.id.profile_button);
    }

    private void setupNavigationButtons() {
        // Back button - goes to DoctorView4Page (updated)
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorView4Page.class);
            if (username != null) intent.putExtra("USERNAME", username);
            if (currentPatientId != null) intent.putExtra("PATIENT_ID", currentPatientId);
            startActivity(intent);
            finish();
        });

        // Home button - goes to DoctorHomePage
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorHomePage.class);
            if (username != null) intent.putExtra("USERNAME", username);
            if (currentPatientId != null) intent.putExtra("PATIENT_ID", currentPatientId);
            startActivity(intent);
            finish();
        });

        // Add Patient button - goes to CreatePatientProfileActivity
        addPatientButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreatePatientProfileActivity.class);
            if (username != null) intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });

        // Profile button - goes to DoctorProfileActivity
        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DoctorProfileActivity.class);
        });
    }

    private void validateAndSubmit() {
        String id = patientId.getText().toString().trim();
        String scan = scanName.getText().toString().trim();
        String suggest = suggestions.getText().toString().trim();

        if (id.isEmpty() || scan.isEmpty() || suggest.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
        } else {
            submitReport(id, scan, suggest);
        }
    }

    private void submitReport(String id, String scan, String suggest) {
        try {
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("patient_id", id);
            jsonRequest.put("scan_name", scan);
            jsonRequest.put("suggestions", suggest);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    SUBMIT_URL,
                    jsonRequest,
                    response -> handleSubmissionResponse(response, id),
                    error -> handleSubmissionError(error)
            ) {
                @Override
                public String getBodyContentType() {
                    return "application/json; charset=utf-8";
                }

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e) {
            Log.e("PatientReport", "JSON Error", e);
            Toast.makeText(this, "Error creating request", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSubmissionResponse(JSONObject response, String patientId) {
        try {
            Log.d("PatientReport", "Response: " + response.toString());
            if (response.getBoolean("success")) {
                Toast.makeText(this, "Report submitted successfully", Toast.LENGTH_SHORT).show();
                currentPatientId = patientId;
                navigateToDoctorView3Page();
            } else {
                String error = response.getString("message");
                Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e("PatientReport", "Response Error", e);
            Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSubmissionError(VolleyError error) {
        String errorMsg = "Network error";
        if (error.networkResponse != null) {
            errorMsg = new String(error.networkResponse.data);
        }
        Log.e("PatientReport", "Volley Error: " + errorMsg);
        Toast.makeText(this, "Error: " + errorMsg, Toast.LENGTH_SHORT).show();
    }

    private void navigateToDoctorView3Page() {
        Intent intent = new Intent(this, DoctorView3Page.class);
        if (username != null) intent.putExtra("USERNAME", username);
        if (currentPatientId != null) intent.putExtra("PATIENT_ID", currentPatientId);
        startActivity(intent);
        finish();
    }
}