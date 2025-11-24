package com.example.gestational_diabetes;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DoctorHomePage extends AppCompatActivity {

    private ImageButton homeButton, searchButtonNav, profileButton;
    private String username;
    private SharedPreferences sharedPreferences;
    private LinearLayout patientListContainer;
    private BroadcastReceiver newPatientReceiver;
    private LocalBroadcastManager localBroadcastManager;

    private static final String FETCH_ALL_PATIENTS_URL = "http://192.168.110.171/gestational_diabetes/get_all_patients.php";
    private static final String PREFS_NAME = "DoctorPrefs";
    private static final String KEY_USERNAME = "doctor_username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.doctorhomepage);

        // Initialize LocalBroadcastManager
        localBroadcastManager = LocalBroadcastManager.getInstance(this);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize views
        patientListContainer = findViewById(R.id.patient_list_container);
        homeButton = findViewById(R.id.home_button);
        searchButtonNav = findViewById(R.id.search_button_nav);
        profileButton = findViewById(R.id.profile_button);

        // Get username from intent or SharedPreferences
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
            // Save username to SharedPreferences
            sharedPreferences.edit().putString(KEY_USERNAME, username).apply();
            Log.d("DoctorHomePage", "Received username: " + username);
        } else {
            // Try to get username from SharedPreferences
            username = sharedPreferences.getString(KEY_USERNAME, null);
            if (username == null) {
                Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
                Log.e("DoctorHomePage", "Username not found");
                finish(); // Close activity if no username
                return;
            }
        }

        // Fetch all patients
        new FetchAllPatients().execute();

        // Set up profile button navigation
        profileButton.setOnClickListener(v -> {
            Intent profileIntent = new Intent(DoctorHomePage.this, DoctorProfileActivity.class);
            startActivity(profileIntent);
        });

        // Search button navigation to CreatePatientProfileActivity
        searchButtonNav.setOnClickListener(v -> {
            Intent createPatientIntent = new Intent(DoctorHomePage.this, CreatePatientProfileActivity.class);
            startActivity(createPatientIntent);
        });

        // Home button navigation
        homeButton.setOnClickListener(v -> {
            try {
                Intent homeIntent = new Intent(DoctorHomePage.this, DoctorHomePage.class);
                startActivity(homeIntent);
            } catch (Exception e) {
                Log.e("NavigationError", "Failed to navigate: " + e.getMessage());
                Toast.makeText(DoctorHomePage.this,
                        "Navigation error: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize and register the BroadcastReceiver
        setupNewPatientReceiver();
    }

    private void setupNewPatientReceiver() {
        newPatientReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction() != null && intent.getAction().equals("com.example.gestational_diabetes.NEW_PATIENT")) {
                    String patientName = intent.getStringExtra("patient_name");
                    String username = intent.getStringExtra("username");

                    // Show a toast notification
                    Toast.makeText(DoctorHomePage.this,
                            "New patient registered: " + patientName + " (" + username + ")",
                            Toast.LENGTH_LONG).show();

                    // Refresh the patient list
                    new FetchAllPatients().execute();
                }
            }
        };

        // Register the receiver
        IntentFilter filter = new IntentFilter("com.example.gestational_diabetes.NEW_PATIENT");
        localBroadcastManager.registerReceiver(newPatientReceiver, filter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister the receiver when the activity is destroyed
        if (newPatientReceiver != null) {
            localBroadcastManager.unregisterReceiver(newPatientReceiver);
        }
    }

    private class FetchAllPatients extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... params) {
            try {
                URL url = new URL(FETCH_ALL_PATIENTS_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                return result.toString();
            } catch (Exception e) {
                Log.e("FetchAllPatients", "Error: " + e.getMessage());
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                Toast.makeText(DoctorHomePage.this, "Error fetching patient data", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONArray jsonArray = new JSONArray(result);
                // Remove all patient cards except logo and title (first 3 views)
                if (patientListContainer.getChildCount() > 3) {
                    patientListContainer.removeViews(3, patientListContainer.getChildCount() - 3);
                }

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject patient = jsonArray.getJSONObject(i);
                    String patientId = patient.getString("Patient_Id");
                    String name = patient.getString("Name");

                    // Inflate patient card layout
                    View patientCard = LayoutInflater.from(DoctorHomePage.this)
                            .inflate(R.layout.patient_card_layout, patientListContainer, false);

                    TextView patientIdView = patientCard.findViewById(R.id.patient_id);
                    TextView patientNameView = patientCard.findViewById(R.id.patient_name);

                    patientIdView.setText("Patient ID: " + patientId);
                    patientNameView.setText("Name: " + name);

                    // Set click listener for the card
                    patientCard.setOnClickListener(v -> {
                        Intent historyIntent = new Intent(DoctorHomePage.this, PatientHistoryActivity.class);
                        historyIntent.putExtra("PATIENT_ID", patientId);
                        startActivity(historyIntent);
                    });

                    patientListContainer.addView(patientCard);
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(DoctorHomePage.this, "Error parsing patient data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}