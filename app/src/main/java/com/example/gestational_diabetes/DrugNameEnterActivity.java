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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class DrugNameEnterActivity extends AppCompatActivity {
    private EditText etPatientId, etDrugName, etDosage, etFrequency;
    private Button btnDone;
    private RequestQueue requestQueue;
    private ImageButton homeButton, settingsButton, profileButton;

    private static final String DRUG_ENTRY_URL = "http://192.168.110.171/gestational_diabetes/drugdetails.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drug_name_enter);

        // Initialize UI components
        etPatientId = findViewById(R.id.patientId);
        etDrugName = findViewById(R.id.drugName);
        etDosage = findViewById(R.id.dosage);
        etFrequency = findViewById(R.id.frequency);
        btnDone = findViewById(R.id.btnDone);

        // Initialize ImageButtons from bottom navigation
        homeButton = findViewById(R.id.home_button);
        settingsButton = findViewById(R.id.settings_button);
        profileButton = findViewById(R.id.profile_button);

        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(this);

        // Submit drug details to database
        btnDone.setOnClickListener(v -> saveDrugDetails());

        // Set up ImageButton click listeners with explicit intents
        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent homeIntent = new Intent(DrugNameEnterActivity.this, PatientHomePage.class);
                homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(homeIntent);
                finish();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent settingsIntent = new Intent(DrugNameEnterActivity.this, SettingsActivity.class);
                settingsIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(settingsIntent);
            }
        });

        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent profileIntent = new Intent(DrugNameEnterActivity.this, PatientProfileActivity.class);
                // Pass the patient ID if needed
                if (!etPatientId.getText().toString().isEmpty()) {
                    profileIntent.putExtra("PATIENT_ID", etPatientId.getText().toString());
                }
                startActivity(profileIntent);
            }
        });
    }

    private void saveDrugDetails() {
        String patientId = etPatientId.getText().toString().trim();
        String drugName = etDrugName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();
        String frequency = etFrequency.getText().toString().trim();

        // Validation checks remain the same
        if (patientId.isEmpty()) {
            etPatientId.setError("Patient ID is required");
            etPatientId.requestFocus();
            return;
        }
        if (drugName.isEmpty()) {
            etDrugName.setError("Drug name is required");
            etDrugName.requestFocus();
            return;
        }
        if (dosage.isEmpty()) {
            etDosage.setError("Dosage is required");
            etDosage.requestFocus();
            return;
        }
        if (frequency.isEmpty()) {
            etFrequency.setError("Frequency is required");
            etFrequency.requestFocus();
            return;
        }

        // Rest of your Volley request code remains unchanged
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("patient_id", patientId);
            jsonObject.put("drugname", drugName);
            jsonObject.put("dosage", dosage);
            jsonObject.put("frequency", frequency);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, DRUG_ENTRY_URL, jsonObject,
                response -> {
                    try {
                        if (response.has("message")) {
                            Toast.makeText(DrugNameEnterActivity.this, response.getString("message"), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(DrugNameEnterActivity.this, PatientHomePage.class);
                            intent.putExtra("PATIENT_ID", patientId); // Pass patient ID if needed
                            startActivity(intent);
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    Toast.makeText(DrugNameEnterActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(jsonObjectRequest);
    }
}