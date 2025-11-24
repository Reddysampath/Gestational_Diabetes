package com.example.gestational_diabetes;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class PatientDetailEnterActivity extends AppCompatActivity {
    // UI Components
    private EditText etName, etAge, etPatientId, etHeight, etWeight, etBirthWeightPrevious, etFamilyHistory, etLMP, etGestationalAge;
    private TextView tvBMI;
    private Spinner spinnerChronicConditions;
    private Button btnSubmit, btnLabTest;
    private ImageButton homeButton, settingsButton, profileButton;

    // Volley RequestQueue
    private RequestQueue requestQueue;

    // Constants
    private static final String PATIENT_REGISTER_URL = "http://192.168.110.171/gestational_diabetes/patient_detail_enter.php";
    private static final String PATIENT_UPDATE_URL = "http://192.168.110.171/gestational_diabetes/patient_detail_update.php";
    private static final String PATIENT_GET_URL = "http://192.168.110.171/gestational_diabetes/get_patient_detail_for_details.php";
    private static final String KEY_NAME = "Name";
    private static final String KEY_AGE = "Age";
    private static final String KEY_PATIENT_ID = "Patient_Id";
    private static final String KEY_HEIGHT = "Height";
    private static final String KEY_WEIGHT = "Weight";
    private static final String KEY_BMI = "BMI";
    private static final String KEY_BIRTH_WEIGHT = "Birth_weight";
    private static final String KEY_FAMILY_HISTORY = "Family_History";
    private static final String KEY_LMP = "LMP";
    private static final String KEY_GESTATIONAL_AGE = "Gestational_Age";
    private static final String KEY_CHRONIC_CONDITIONS = "Chronic_Conditions";
    private static final String KEY_USERNAME = "Username";

    // Username from PatientLoginActivity
    private String username;
    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail_entry);

        // Retrieve the username from the Intent
        Intent intent = getIntent();
        username = intent.getStringExtra("Username");

        // Initialize UI Components
        initializeViews();

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        // Populate Spinner
        setupSpinner();

        // Check if we're editing existing data
        checkExistingData();

        // Set listeners
        etLMP.setOnClickListener(v -> showDatePicker());
        btnSubmit.setOnClickListener(v -> {
            if (isEditing) {
                updatePatient();
            } else {
                registerPatient();
            }
        });
        btnLabTest.setOnClickListener(v -> navigateToLabTest());

        // Add focus change listeners for height and weight fields
        etHeight.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                calculateBMI();
            }
        });

        etWeight.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                calculateBMI();
            }
        });

        // Set up navigation button click listeners
        setupNavigationButtons();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etPatientId = findViewById(R.id.etPatientId);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        etBirthWeightPrevious = findViewById(R.id.etBirthWeightPrevious);
        etFamilyHistory = findViewById(R.id.etFamilyHistory);
        etLMP = findViewById(R.id.etLMP);
        etGestationalAge = findViewById(R.id.etGestationalAge);
        tvBMI = findViewById(R.id.etBMI);
        spinnerChronicConditions = findViewById(R.id.spinnerChronicConditions);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnLabTest = findViewById(R.id.btnLabTest);

        // Navigation buttons
        homeButton = findViewById(R.id.home_button);
        settingsButton = findViewById(R.id.settings_button);
        profileButton = findViewById(R.id.profile_button);
    }

    private void setupNavigationButtons() {
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(PatientDetailEnterActivity.this, PatientHomePage.class);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(PatientDetailEnterActivity.this, SettingsActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(PatientDetailEnterActivity.this, PatientProfileActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.chronic_conditions, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerChronicConditions.setAdapter(adapter);
    }

    private void checkExistingData() {
        String url = PATIENT_GET_URL + "?username=" + username;

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Checking existing data...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressDialog.dismiss();
                    try {
                        if (response.getBoolean("success")) {
                            isEditing = true;
                            btnSubmit.setText("Update");
                            populateFormFields(response);
                        }
                    } catch (JSONException e) {
                        // No existing data, proceed with new registration
                    }
                },
                error -> progressDialog.dismiss());

        requestQueue.add(request);
    }

    private void populateFormFields(JSONObject patientData) throws JSONException {
        etName.setText(patientData.optString(KEY_NAME, ""));
        etAge.setText(patientData.optString(KEY_AGE, ""));
        etPatientId.setText(patientData.optString(KEY_PATIENT_ID, ""));
        etHeight.setText(patientData.optString(KEY_HEIGHT, ""));
        etWeight.setText(patientData.optString(KEY_WEIGHT, ""));
        tvBMI.setText(patientData.optString(KEY_BMI, ""));
        etBirthWeightPrevious.setText(patientData.optString(KEY_BIRTH_WEIGHT, ""));
        etFamilyHistory.setText(patientData.optString(KEY_FAMILY_HISTORY, ""));
        etLMP.setText(patientData.optString(KEY_LMP, ""));
        etGestationalAge.setText(patientData.optString(KEY_GESTATIONAL_AGE, ""));

        String condition = patientData.optString(KEY_CHRONIC_CONDITIONS, "");
        if (!condition.isEmpty()) {
            ArrayAdapter adapter = (ArrayAdapter) spinnerChronicConditions.getAdapter();
            int position = adapter.getPosition(condition);
            if (position >= 0) {
                spinnerChronicConditions.setSelection(position);
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) ->
                        etLMP.setText(selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear),
                year, month, day);
        datePickerDialog.show();
    }

    private void registerPatient() {
        if (!validateInputs()) {
            return;
        }

        if (!calculateBMI()) {
            Toast.makeText(this, "Invalid height or weight", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject jsonObject = createJsonPayload();
        if (jsonObject == null) {
            return;
        }

        sendRequest(jsonObject, PATIENT_REGISTER_URL, "Registering patient...");
    }

    private void updatePatient() {
        if (!validateInputs()) {
            return;
        }

        if (!calculateBMI()) {
            Toast.makeText(this, "Invalid height or weight", Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject jsonObject = createJsonPayload();
        if (jsonObject == null) {
            return;
        }

        sendRequest(jsonObject, PATIENT_UPDATE_URL, "Updating patient...");
    }

    private boolean validateInputs() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String patientId = etPatientId.getText().toString().trim();

        if (name.isEmpty() || age.isEmpty() || patientId.isEmpty()) {
            Toast.makeText(this, "Name, Age, and Patient ID are required.", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int ageValue = Integer.parseInt(age);
            if (ageValue <= 0) {
                Toast.makeText(this, "Age must be a positive number.", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid age format.", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private JSONObject createJsonPayload() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(KEY_NAME, etName.getText().toString().trim());
            jsonObject.put(KEY_AGE, etAge.getText().toString().trim());
            jsonObject.put(KEY_PATIENT_ID, etPatientId.getText().toString().trim());
            jsonObject.put(KEY_HEIGHT, etHeight.getText().toString().trim());
            jsonObject.put(KEY_WEIGHT, etWeight.getText().toString().trim());
            jsonObject.put(KEY_BMI, tvBMI.getText().toString().trim());
            jsonObject.put(KEY_BIRTH_WEIGHT, etBirthWeightPrevious.getText().toString().trim());
            jsonObject.put(KEY_FAMILY_HISTORY, etFamilyHistory.getText().toString().trim());
            jsonObject.put(KEY_LMP, etLMP.getText().toString().trim());
            jsonObject.put(KEY_GESTATIONAL_AGE, etGestationalAge.getText().toString().trim());
            jsonObject.put(KEY_CHRONIC_CONDITIONS, spinnerChronicConditions.getSelectedItem().toString());
            jsonObject.put(KEY_USERNAME, username);

            Log.d("JSON Payload", jsonObject.toString());
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating JSON data", Toast.LENGTH_SHORT).show();
            return null;
        }
        return jsonObject;
    }

    private void sendRequest(JSONObject jsonObject, String url, String progressMessage) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(progressMessage);
        progressDialog.setCancelable(false);
        progressDialog.show();

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    progressDialog.dismiss();
                    handleServerResponse(response);
                },
                error -> {
                    progressDialog.dismiss();
                    handleError(error);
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

        requestQueue.add(jsonObjectRequest);
    }

    private void handleServerResponse(JSONObject response) {
        try {
            Log.d("Server Response", response.toString());

            if (response.has("success") && response.getBoolean("success")) {
                String message = response.optString("message",
                        isEditing ? "Patient details updated successfully." : "Patient registration successful.");
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, Patient2PageActivity.class);
                intent.putExtra("Username", username);
                startActivity(intent);
                finish();
            } else if (response.has("error")) {
                String errorMessage = response.optString("error", "Unknown error occurred.");
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Response parsing error", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleError(VolleyError error) {
        if (error instanceof NetworkError) {
            Toast.makeText(this, "Network Error: Check your internet connection", Toast.LENGTH_SHORT).show();
        } else if (error instanceof ServerError) {
            Toast.makeText(this, "Server Error: Please try again later", Toast.LENGTH_SHORT).show();
        } else if (error instanceof TimeoutError) {
            Toast.makeText(this, "Timeout Error: Please try again", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }
        Log.e("Volley Error", error.toString());
    }

    private void navigateToLabTest() {
        Intent intent = new Intent(this, LaboratoryTestActivity.class);
        intent.putExtra("Username", username);
        startActivity(intent);
    }

    private boolean calculateBMI() {
        try {
            float height = Float.parseFloat(etHeight.getText().toString()) / 100;
            float weight = Float.parseFloat(etWeight.getText().toString());

            if (height <= 0 || weight <= 0) {
                tvBMI.setText("Invalid Input");
                return false;
            }

            float bmi = weight / (height * height);
            tvBMI.setText(String.format("%.2f", bmi));
            return true;
        } catch (NumberFormatException e) {
            tvBMI.setText("Invalid Input");
            return false;
        }
    }
}