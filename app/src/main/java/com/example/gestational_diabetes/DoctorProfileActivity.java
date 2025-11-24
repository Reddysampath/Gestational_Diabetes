package com.example.gestational_diabetes;

import android.content.Intent;  // Make sure this import is present
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DoctorProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvFullname, tvGender, tvPhoneNumber, tvEmail, tvSpecialization, tvExperience;
    private Button btnBack;
    private ImageButton homeButton, searchButton, profileButton;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "DoctorPrefs";
    private static final String KEY_USERNAME = "doctor_username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize UI components
        initializeViews();

        // Check if data is already cached
        JSONObject cachedDoctorData = DoctorDataManager.getInstance().getDoctorData();
        if (cachedDoctorData != null) {
            updateDoctorProfileUI(cachedDoctorData);
        }

        // Get username from SharedPreferences
        String username = sharedPreferences.getString(KEY_USERNAME, null);
        if (username != null) {
            Log.d("DoctorProfileActivity", "Retrieved username from SharedPreferences: " + username);
            new FetchDoctorData().execute(username);
        } else {
            Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
            Log.e("DoctorProfileActivity", "Username not found in SharedPreferences");
            finish(); // Close activity if no username
        }
    }

    private void initializeViews() {
        tvUsername = findViewById(R.id.tv_username);
        tvFullname = findViewById(R.id.tv_fullname);
        tvGender = findViewById(R.id.tv_gender);
        tvPhoneNumber = findViewById(R.id.tv_phone_number);
        tvEmail = findViewById(R.id.tv_email);
        tvSpecialization = findViewById(R.id.tv_specialization);
        tvExperience = findViewById(R.id.tv_experience);

        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        homeButton = findViewById(R.id.home_button);
        searchButton = findViewById(R.id.search_button_nav);
        profileButton = findViewById(R.id.profile_button);

        setupNavigationButtons();
    }

    private void setupNavigationButtons() {
        // Home Button - Goes to DoctorHomePage
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorProfileActivity.this, DoctorHomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Search/Add Patient Button - Goes to AddPatientActivity
        searchButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorProfileActivity.this, CreatePatientProfileActivity.class);
            startActivity(intent);
        });

        // Profile Button - Refresh data
        profileButton.setOnClickListener(v -> {
            String username = sharedPreferences.getString(KEY_USERNAME, null);
            if (username != null) {
                new FetchDoctorData().execute(username);
            } else {
                Toast.makeText(DoctorProfileActivity.this, "Username not found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateDoctorProfileUI(JSONObject doctorData) {
        try {
            tvUsername.setText(doctorData.getString("Username"));
            tvFullname.setText(doctorData.getString("Fullname"));
            tvGender.setText(doctorData.getString("Gender"));
            tvPhoneNumber.setText(doctorData.getString("Phone_number"));
            tvEmail.setText(doctorData.getString("Email"));
            tvSpecialization.setText(doctorData.getString("Specialization"));
            tvExperience.setText(doctorData.getString("Experience"));
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(DoctorProfileActivity.this, "Error displaying doctor data", Toast.LENGTH_SHORT).show();
        }
    }

    private class FetchDoctorData extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            String username = params[0];
            try {
                URL url = new URL("http://192.168.110.171/gestational_diabetes/get_doctor_data.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setDoOutput(true);

                String postData = "username=" + username;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                return result.toString();
            } catch (Exception e) {
                Log.e("FetchDoctorData", "Error: " + e.getMessage());
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                Toast.makeText(DoctorProfileActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject jsonResponse = new JSONObject(result);
                if (jsonResponse.has("success")) {
                    JSONObject doctorData = jsonResponse.getJSONObject("doctor_data");

                    // Cache the data in Singleton
                    DoctorDataManager.getInstance().setDoctorData(doctorData);

                    // Update UI
                    updateDoctorProfileUI(doctorData);
                } else {
                    Toast.makeText(DoctorProfileActivity.this, jsonResponse.getString("error"), Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(DoctorProfileActivity.this, "Invalid response from server", Toast.LENGTH_SHORT).show();
            }
        }
    }
}