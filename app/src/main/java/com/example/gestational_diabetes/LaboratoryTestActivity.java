package com.example.gestational_diabetes;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.view.View;
import android.widget.AdapterView;
import android.content.Intent; // ✅ Add this import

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

public class LaboratoryTestActivity extends AppCompatActivity {

    private EditText editTextPatientId, editTextHba1c;
    private Spinner spinnerSugarTest, spinnerProteinTest;
    private Button doneButton;
    private String selectedSugarTest = "NIL";
    private String selectedProteinTest = "NIL";

    private static final String LAB_TEST_URL = "http://192.168.110.171/gestational_diabetes/labpost.php"; // Server URL
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laboratory_test);

        // Initialize UI elements
        editTextPatientId = findViewById(R.id.editText_patient_id);
        editTextHba1c = findViewById(R.id.edit_hba1c);
        spinnerSugarTest = findViewById(R.id.spinner_sugar_test);
        spinnerProteinTest = findViewById(R.id.spinner_protein_test);
        doneButton = findViewById(R.id.doneButton);

        // Define dropdown options for Sugar and Protein Tests
        String[] testOptions = {"NIL", "1+", "2+", "3+"};

        // Set adapters for Spinners
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, testOptions);
        spinnerSugarTest.setAdapter(adapter);
        spinnerProteinTest.setAdapter(adapter);

        // Set Spinner listeners using Anonymous Inner Classes (Fix for Compilation Error)
        spinnerSugarTest.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSugarTest = testOptions[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerProteinTest.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedProteinTest = testOptions[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        // Set click listener for submit button
        doneButton.setOnClickListener(view -> submitLabTest());
    }

    private void submitLabTest() {
        // Get input values
        String patientId = editTextPatientId.getText().toString().trim();
        String hba1c = editTextHba1c.getText().toString().trim();

        // Validate input fields
        if (patientId.isEmpty() || hba1c.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create JSON object to send data
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("patient_id", patientId);
            jsonObject.put("Hba1c", hba1c);
            jsonObject.put("sugar", selectedSugarTest);
            jsonObject.put("protein", selectedProteinTest);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Send JSON request to server
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, LAB_TEST_URL, jsonObject,
                response -> {
                    try {
                        // Log server response for debugging
                        Log.d("Server Response", response.toString());

                        if (response.has("message")) {
                            String message = response.getString("message");
                            Toast.makeText(LaboratoryTestActivity.this, message, Toast.LENGTH_SHORT).show();

                            // ✅ Navigate to PatientHomePage on success
                            if (message.equalsIgnoreCase("Data saved successfully")) {
                                Intent intent = new Intent(LaboratoryTestActivity.this, PatientHomePage.class);
                                startActivity(intent);
                                finish(); // Close current activity
                            }
                        } else if (response.has("error")) {
                            String error = response.getString("error");
                            Toast.makeText(LaboratoryTestActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LaboratoryTestActivity.this, "Response parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", error.toString());
                    Toast.makeText(LaboratoryTestActivity.this, "Network Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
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

        // Add request to the queue
        requestQueue.add(jsonObjectRequest);
    }
}
