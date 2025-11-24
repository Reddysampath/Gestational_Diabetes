package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONException;
import org.json.JSONObject;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class PatientProfileActivity extends AppCompatActivity {

    private TextView textViewName, textViewAge, textViewPatientId, textViewHeight,
            textViewWeight, textViewBMI, textViewBirthWeight,
            textViewChronicConditions, textViewFamilyHistory,
            textViewLMP, textViewGestationalAge, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile);

        initializeViews();

        // Set click listener for Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Simply close the current activity and return to previous
            }
        });

        // Check if we already have the profile data
        MyApplication app = MyApplication.getInstance();
        if (app.getPatientProfile() != null) {
            // Data already loaded, just update UI
            updatePatientUI(app.getPatientProfile());
        } else {
            // Need to fetch data
            String username = getIntent().getStringExtra("USERNAME");
            if (username != null && !username.isEmpty()) {
                app.setUsername(username);
                new FetchPatientIdTask().execute(username);
            } else {
                showError("Username not found!");
                finish();
            }
        }
    }

    private void initializeViews() {
        textViewName = findViewById(R.id.textViewName);
        textViewAge = findViewById(R.id.textViewAge);
        textViewPatientId = findViewById(R.id.textViewPatientId);
        textViewHeight = findViewById(R.id.textViewHeight);
        textViewWeight = findViewById(R.id.textViewWeight);
        textViewBMI = findViewById(R.id.textViewBMI);
        textViewBirthWeight = findViewById(R.id.textViewBirthWeight);
        textViewChronicConditions = findViewById(R.id.textViewChronicConditions);
        textViewFamilyHistory = findViewById(R.id.textViewFamilyHistory);
        textViewLMP = findViewById(R.id.textViewLMP);
        textViewGestationalAge = findViewById(R.id.textViewGestationalAge);
        btnBack = findViewById(R.id.btnBack);
    }

    private void showError(String message) {
        runOnUiThread(() -> Toast.makeText(
                PatientProfileActivity.this,
                message,
                Toast.LENGTH_LONG
        ).show());
    }

    private class FetchPatientIdTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            if (params == null || params.length == 0 || params[0] == null) {
                return "Error: No username provided";
            }

            String username = params[0];
            String serverUrl = "http://192.168.110.171/gestational_diabetes/get_patient_id_to_profile.php";

            HttpURLConnection conn = null;
            OutputStream os = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(serverUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String postData = "username=" + URLEncoder.encode(username, "UTF-8");
                os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return "HTTP Error: " + responseCode;
                }

                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();

            } catch (Exception e) {
                return "Error: " + e.getMessage();
            } finally {
                try {
                    if (os != null) os.close();
                    if (reader != null) reader.close();
                    if (conn != null) conn.disconnect();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                showError("No response from server");
                return;
            }

            if (result.startsWith("Error:")) {
                showError(result);
                return;
            }

            try {
                JSONObject response = new JSONObject(result);
                if (response.getBoolean("success")) {
                    String patientId = response.getString("patient_id");
                    MyApplication.getInstance().setPatientId(patientId);
                    new FetchPatientDetailsTask().execute(patientId);
                } else {
                    showError(response.optString("message", "Unknown error"));
                }
            } catch (JSONException e) {
                showError("Invalid server response");
            }
        }
    }

    private class FetchPatientDetailsTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            if (params == null || params.length == 0 || params[0] == null) {
                return "Error: No patient ID provided";
            }

            String patientId = params[0];
            String serverUrl = "http://192.168.110.171/gestational_diabetes/get_details_patient.php";

            HttpURLConnection conn = null;
            OutputStream os = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(serverUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                String postData = "patient_id=" + URLEncoder.encode(patientId, "UTF-8");
                os = conn.getOutputStream();
                os.write(postData.getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    return "HTTP Error: " + responseCode + " - " + conn.getResponseMessage();
                }

                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                Log.d("API_RESPONSE", "Patient Details: " + response.toString());
                return response.toString();

            } catch (Exception e) {
                Log.e("API_ERROR", "Error fetching patient details", e);
                return "Error: " + e.getMessage();
            } finally {
                try {
                    if (os != null) os.close();
                    if (reader != null) reader.close();
                    if (conn != null) conn.disconnect();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                showError("No response from server");
                return;
            }

            if (result.startsWith("Error:")) {
                showError(result);
                return;
            }

            try {
                Log.d("API_RESPONSE", "Raw JSON: " + result);

                JSONObject response = new JSONObject(result);
                if (!response.has("success")) {
                    showError("Invalid server response format - missing 'success' field");
                    return;
                }

                if (response.getBoolean("success")) {
                    if (!response.has("patient_details")) {
                        showError("Invalid server response - missing patient_details");
                        return;
                    }
                    JSONObject patientData = response.getJSONObject("patient_details");
                    MyApplication.getInstance().setPatientProfile(patientData);
                    updatePatientUI(patientData);
                } else {
                    showError(response.optString("message", "Request failed without explanation"));
                }
            } catch (JSONException e) {
                Log.e("JSON_ERROR", "Error parsing JSON", e);
                showError("Invalid server response format - " + e.getMessage());
            }
        }
    }

    private void updatePatientUI(JSONObject patientData) {
        try {
            // Display name
            textViewName.setText("Name: " + patientData.optString("Name", "N/A"));

            // Combine age and patient ID in one TextView
            String ageAndId = "Age: " + patientData.optString("Age", "N/A") +
                    "   |   Patient ID: " + MyApplication.getInstance().getPatientId();
            textViewAge.setText(ageAndId);

            // Hide the separate patient ID TextView since we're combining them
            textViewPatientId.setVisibility(View.GONE);

            // Update other fields
            textViewHeight.setText("Height: " + patientData.optString("Height", "N/A") + " cm");
            textViewWeight.setText("Weight: " + patientData.optString("Weight", "N/A") + " kg");

            // Handle BMI
            if (!patientData.isNull("BMI")) {
                textViewBMI.setText("BMI: " + patientData.getString("BMI"));
            } else {
                try {
                    double height = Double.parseDouble(patientData.getString("Height")) / 100;
                    double weight = Double.parseDouble(patientData.getString("Weight"));
                    double bmi = weight / (height * height);
                    textViewBMI.setText(String.format("BMI: %.1f", bmi));
                } catch (Exception e) {
                    textViewBMI.setText("BMI: Not available");
                }
            }

            // Update remaining fields
            textViewBirthWeight.setText("Birth Weight: " +
                    (patientData.isNull("Birth_weight") ? "N/A" : patientData.getString("Birth_weight") + " kg"));

            textViewChronicConditions.setText("Conditions: " +
                    (patientData.isNull("Chronic_Conditions") ? "None" : patientData.getString("Chronic_Conditions")));

            textViewFamilyHistory.setText("Family History: " +
                    (patientData.isNull("Family_History") ? "None" : patientData.getString("Family_History")));

            textViewLMP.setText("LMP: " +
                    (patientData.isNull("LMP") ? "N/A" : patientData.getString("LMP")));

            textViewGestationalAge.setText("Gestational Age: " +
                    (patientData.isNull("Gestational_Age") ? "N/A" : patientData.getString("Gestational_Age") + " weeks"));

        } catch (JSONException e) {
            showError("Error displaying patient data");
        }
    }
}