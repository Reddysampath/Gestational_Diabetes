package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class PatientHistoryActivity extends AppCompatActivity {

    private EditText etName, etAge, etHeight, etWeight, etBMI, etBirthWeight, etChronicConditions,
            etFamilyHistory, etLMP, etGestationalAge, etHba1c, etSugar, etProtein;
    private Button btnNext;
    private RequestQueue requestQueue;

    private static final String FETCH_URL = "http://192.168.110.171/gestational_diabetes/get_patient_data.php";
    private String patientId;
    private boolean patientDataLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_history);

        // Initialize UI elements
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        etHeight = findViewById(R.id.et_height);
        etWeight = findViewById(R.id.et_weight);
        etBMI = findViewById(R.id.et_bmi);
        etBirthWeight = findViewById(R.id.et_previous_weight_pregnancy);
        etChronicConditions = findViewById(R.id.et_chronic_condition);
        etFamilyHistory = findViewById(R.id.et_family_history);
        etLMP = findViewById(R.id.et_lmp);
        etGestationalAge = findViewById(R.id.et_gestational_age);
        etHba1c = findViewById(R.id.et_hba1c);
        etSugar = findViewById(R.id.et_sugar_value);
        etProtein = findViewById(R.id.et_protein_value);
        btnNext = findViewById(R.id.btn_next);

        requestQueue = Volley.newRequestQueue(this);

        // Get selected patient_id from the previous page
        // In PatientHistoryActivity
        patientId = getIntent().getStringExtra("PATIENT_ID");
        Log.d("PatientHistoryActivity", "Received patient_id: " + patientId);

        if (patientId != null && !patientId.isEmpty()) {
            fetchPatientData(patientId); // Fetch patient data
        } else {
            Toast.makeText(this, "No Patient ID found", Toast.LENGTH_SHORT).show();
        }

        // Navigate to DoctorView2Page activity only if data is successfully loaded
        btnNext.setOnClickListener(v -> {
            if (patientDataLoaded) {
                // If patient data is found, navigate to DoctorView2Page
                Intent intent = new Intent(PatientHistoryActivity.this, DoctorView2Page.class);
                intent.putExtra("PATIENT_ID", patientId); // Pass the patient_id to DoctorView2Page
                startActivity(intent);
            } else {
                // If no patient data, navigate back to DoctorHomePage
                Toast.makeText(this, "No patient data found. Please try again.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PatientHistoryActivity.this, DoctorHomePage.class);
                startActivity(intent);
            }
        });
    }

    private void fetchPatientData(String patientId) {
        patientDataLoaded = false; // Reset the flag
        try {
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("patient_id", patientId);

            Log.d("PatientHistoryActivity", "Sending request: " + jsonRequest.toString());

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, FETCH_URL, jsonRequest,
                    response -> {
                        Log.d("PatientHistoryActivity", "Response: " + response.toString());

                        try {
                            if (response.getBoolean("success")) {
                                JSONObject patientData = response.optJSONObject("patient_data");
                                JSONObject labData = response.optJSONObject("lab_data");

                                if (patientData != null && labData != null) {
                                    // Set patient data in EditText fields
                                    etName.setText(patientData.optString("Name", "N/A"));
                                    etAge.setText(patientData.optString("Age", "N/A"));
                                    etHeight.setText(patientData.optString("Height", "N/A"));
                                    etWeight.setText(patientData.optString("Weight", "N/A"));
                                    etBMI.setText(patientData.optString("BMI", "N/A"));
                                    etBirthWeight.setText(patientData.optString("Birth_weight", "N/A"));
                                    etChronicConditions.setText(patientData.optString("Chronic_Conditions", "N/A"));
                                    etFamilyHistory.setText(patientData.optString("Family_History", "N/A"));
                                    etLMP.setText(patientData.optString("LMP", "N/A"));
                                    etGestationalAge.setText(patientData.optString("Gestational_Age", "N/A"));

                                    // Set lab data in EditText fields
                                    etHba1c.setText(labData.optString("Hba1c", "N/A"));
                                    etSugar.setText(labData.optString("sugar", "N/A"));
                                    etProtein.setText(labData.optString("protein", "N/A"));

                                    patientDataLoaded = true; // Mark data as successfully loaded
                                } else {
                                    Toast.makeText(this, "Invalid data format", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(this, "Error: " + response.optString("message", "Unknown error"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.e("Volley Error", "Error: " + error.toString());
                        Toast.makeText(this, "Network Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            requestQueue.add(jsonObjectRequest);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}