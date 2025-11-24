package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import android.text.Editable;
import android.text.TextWatcher;

public class CreatePatientProfileActivity extends AppCompatActivity {

    private EditText etPatientId, etUsername;
    private Button btnNext;
    private TextView btnBack;
    private RequestQueue requestQueue;

    // Constants
    private static final String TAG = "CreatePatientProfile";
    private static final String GET_LAST_ID_URL = "http://192.168.110.171/gestational_diabetes/get_last_patient_id.php";
    private static final String INSERT_PROFILE_URL = "http://192.168.110.171/gestational_diabetes/createaccountpatient.php";
    private static final String CHECK_USERNAME_URL = "http://192.168.110.171/gestational_diabetes/check_patient_name.php";
    private static final int USERNAME_CHECK_DELAY = 1000; // 1 second delay for username check

    private Handler handler = new Handler(); // Handler for delaying API call
    private Runnable checkUsernameRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_patient_profile);
        Log.d(TAG, "Activity created");

        // Initialize views
        etPatientId = findViewById(R.id.editTextPatientID);
        etUsername = findViewById(R.id.editTextUsernameame);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);

        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(this);

        // Fetch and generate the next patient ID
        fetchLastPatientID();

        // Add text watcher for automatic username checking
        etUsername.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                handler.removeCallbacks(checkUsernameRunnable); // Remove previous callback
                checkUsernameRunnable = () -> checkPatientUsername(); // Use lambda expression
                handler.postDelayed(checkUsernameRunnable, USERNAME_CHECK_DELAY); // Execute after delay
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Set click listener for Next button
        btnNext.setOnClickListener(v -> checkPatientUsername());

        // Set click listener for Back button
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(CreatePatientProfileActivity.this, DoctorHomePage.class);
            startActivity(intent);
            finish();
        });
    }

    // Rest of your existing methods remain unchanged...
    private void fetchLastPatientID() {
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET, GET_LAST_ID_URL, null,
                response -> {
                    try {
                        String newPatientId = "SMPC001"; // Default if no records exist
                        if (response.has("last_id") && !response.isNull("last_id")) {
                            String lastId = response.getString("last_id");
                            newPatientId = generateNextPatientID(lastId);
                        }
                        etPatientId.setText(newPatientId);
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing last ID", e);
                        showToast("Error fetching last ID!");
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching last ID: " + error.toString());
                    showToast("Network error! Try again.");
                });

        requestQueue.add(jsonObjectRequest);
    }

    private String generateNextPatientID(String lastId) {
        String prefix = "SMPC";
        String numberPart = lastId.replaceAll("\\D", ""); // Extract numbers
        int nextNumber = numberPart.isEmpty() ? 1 : Integer.parseInt(numberPart) + 1;
        return String.format("%s%03d", prefix, nextNumber);
    }

    private void checkPatientUsername() {
        String username = etUsername.getText().toString().trim();

        if (username.isEmpty()) {
            showToast("Please enter a username!");
            return;
        }

        JSONObject requestData = new JSONObject();
        try {
            requestData.put("username", username);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating request JSON", e);
            showToast("Error creating request!");
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST, CHECK_USERNAME_URL, requestData,
                response -> {
                    Log.d(TAG, "Raw Server Response: " + response.toString());

                    try {
                        boolean isInRegister = response.optBoolean("in_register", false);

                        if (!isInRegister) {
                            showToast("No patient registered with this username!");
                        } else {
                            savePatientProfile(); // Proceed to save profile
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing response", e);
                        showToast("Response error!");
                    }
                },
                error -> {
                    Log.e(TAG, "Error checking username: " + error.toString());
                    showToast("Network error! Try again.");
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void savePatientProfile() {
        String patientId = etPatientId.getText().toString().trim();
        String username = etUsername.getText().toString().trim();

        JSONObject patientData = new JSONObject();
        try {
            patientData.put("patient_id", patientId);
            patientData.put("username", username);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating patient profile JSON", e);
            showToast("Error creating profile!");
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST, INSERT_PROFILE_URL, patientData,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            showToast("Profile saved!");
                            goToSuccessScreen(patientId);
                        } else {
                            showToast("Already username have account!");
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing save response", e);
                        showToast("Response error!");
                    }
                },
                error -> {
                    Log.e(TAG, "Error inserting patient profile: " + error.toString());
                    showToast("Network error! Try again.");
                });

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                5000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        requestQueue.add(jsonObjectRequest);
    }

    private void goToSuccessScreen(String patientId) {
        Intent intent = new Intent(this, PatientidSuccessActivity.class);
        intent.putExtra("patient_id", patientId);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}