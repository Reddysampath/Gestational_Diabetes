package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class DoctorView2Page extends AppCompatActivity {

    private TextView txtDrugName, txtDosage, txtFrequency;
    private RequestQueue requestQueue;
    private String patientId;

    private static final String FETCH_URL = "http://192.168.110.171/gestational_diabetes/fetch_drug_details.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_view2);

        // Initialize TextView fields
        txtDrugName = findViewById(R.id.txtDrugName);
        txtDosage = findViewById(R.id.txtDosage);
        txtFrequency = findViewById(R.id.txtFrequency);

        requestQueue = Volley.newRequestQueue(this);

        // Get patientId from PatientHistoryActivity
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("PATIENT_ID")) {
            patientId = intent.getStringExtra("PATIENT_ID"); // Fixed the typo here
            Log.d("DoctorView2Page", "Received patient_id: " + patientId);
            fetchPatientData(patientId); // Fetch and display patient details
        } else {
            Toast.makeText(this, "No Patient ID found", Toast.LENGTH_SHORT).show();
        }

        // Handle Next Button Click - Modified to pass patientId
        findViewById(R.id.btnNext).setOnClickListener(v -> {
            Intent view4Intent = new Intent(DoctorView2Page.this, DoctorView4Page.class);
            view4Intent.putExtra("PATIENT_ID", patientId);
            startActivity(view4Intent);
        });

        // Handle Bottom Navigation ImageButton Clicks
        ImageButton homeButton = findViewById(R.id.home_button);
        ImageButton searchButton = findViewById(R.id.search_button_nav);
        ImageButton profileButton = findViewById(R.id.profile_button);

        homeButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(DoctorView2Page.this, DoctorView4Page.class);
            homeIntent.putExtra("PATIENT_ID", patientId); // Also pass patientId here if needed
            startActivity(homeIntent);
        });

        searchButton.setOnClickListener(v -> {
            Intent searchIntent = new Intent(DoctorView2Page.this, CreatePatientProfileActivity.class);
            startActivity(searchIntent);
        });

        profileButton.setOnClickListener(v -> {
            Intent profileIntent = new Intent(DoctorView2Page.this, DoctorProfileActivity.class);
            startActivity(profileIntent);
        });
    }

    private void fetchPatientData(String patientId) {
        JSONObject requestParams = new JSONObject();
        try {
            requestParams.put("patient_id", patientId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, FETCH_URL, requestParams,
                response -> {
                    try {
                        Log.d("DoctorView2Page", "Response: " + response.toString());

                        if (response.has("error")) {
                            Toast.makeText(this, "No Data Available", Toast.LENGTH_SHORT).show();
                        } else if (response.getBoolean("success")) {
                            JSONArray dataArray = response.getJSONArray("data");

                            if (dataArray.length() > 0) {
                                JSONObject drugDetails = dataArray.getJSONObject(0);

                                String drugName = drugDetails.optString("drugname", "N/A");
                                String dosage = drugDetails.optString("dosage", "N/A");
                                String frequency = drugDetails.optString("frequency", "N/A");

                                txtDrugName.setText(drugName);
                                txtDosage.setText(dosage);
                                txtFrequency.setText(frequency);
                            } else {
                                Toast.makeText(this, "No drug details found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Error: " + response.optString("message", "Unknown error"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Invalid response from server", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("DoctorView2Page", "Volley Error: " + error.toString());
                    Toast.makeText(this, "Error fetching data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }
}