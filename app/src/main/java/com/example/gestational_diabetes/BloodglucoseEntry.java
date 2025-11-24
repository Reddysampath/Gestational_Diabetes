package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.NetworkResponse;
import com.android.volley.VolleyError;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BloodglucoseEntry extends AppCompatActivity {

    private Button btnHistory, btnAdd;
    private ImageButton btnBack, btnHome, btnProfile, btnSettings;
    private EditText etDate, etTime, etDay, etFood, etBloodSugar;
    private String username;
    private static final String TAG = "BloodglucoseEntry";
    private static final String SAVE_URL = "http://192.168.110.171/gestational_diabetes/blood_glucose_track.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bloodglucose);

        // Initialize views
        initViews();

        // Retrieve and validate username
        username = getIntent().getStringExtra("Username");
        if (username == null || username.isEmpty()) {
            Toast.makeText(this, "User not identified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set up date/time
        setDateTimeAutomatically();

        // Set up click listeners
        setupClickListeners();
    }

    private void initViews() {
        btnHistory = findViewById(R.id.btn_history);
        btnAdd = findViewById(R.id.btn_add);
        btnBack = findViewById(R.id.backButton);
        btnHome = findViewById(R.id.home_button);
        btnProfile = findViewById(R.id.profile_button);
        btnSettings = findViewById(R.id.settings_button);

        etDate = findViewById(R.id.edt_date);
        etTime = findViewById(R.id.edt_time);
        etDay = findViewById(R.id.edt_day);
        etFood = findViewById(R.id.edt_food);
        etBloodSugar = findViewById(R.id.edt_blood_sugar);
    }

    private void setDateTimeAutomatically() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());

        etDate.setText(dateFormat.format(calendar.getTime()));
        etTime.setText(timeFormat.format(calendar.getTime()));
        etDay.setText(dayFormat.format(calendar.getTime()));

        etDate.setEnabled(false);
        etTime.setEnabled(false);
        etDay.setEnabled(false);
    }

    private void setupClickListeners() {
        // History Button - Updated to pass username correctly
        // Update the history button click listener
        btnHistory.setOnClickListener(view -> {
            if (username == null || username.isEmpty()) {
                Toast.makeText(this, "Username not available", Toast.LENGTH_SHORT).show();
                return;
            }
            Log.d(TAG, "Opening history for user: " + username);
            Intent intent = new Intent(this, BloodGlucoseHistoryPatientView.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });

        btnAdd.setOnClickListener(view -> validateAndSaveData());

        // Navigation buttons
        btnBack.setOnClickListener(view -> navigateTo(PatientHomePage.class));
        btnHome.setOnClickListener(view -> navigateTo(PatientHomePage.class));
        btnProfile.setOnClickListener(view -> navigateTo(PatientProfileActivity.class)); // Fixed to go to Profile
        btnSettings.setOnClickListener(view -> navigateTo(SettingsActivity.class));
    }

    private void validateAndSaveData() {
        String food = etFood.getText().toString().trim();
        String bloodSugar = etBloodSugar.getText().toString().trim();

        if (food.isEmpty()) {
            etFood.setError("Enter Food Details");
            etFood.requestFocus();
            return;
        }

        if (bloodSugar.isEmpty()) {
            etBloodSugar.setError("Enter Blood Sugar Level");
            etBloodSugar.requestFocus();
            return;
        }

        if (!bloodSugar.matches("\\d+(\\.\\d+)?")) {
            etBloodSugar.setError("Enter a valid number");
            etBloodSugar.requestFocus();
            return;
        }

        saveData();
    }

    private void saveData() {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, SAVE_URL,
                this::handleResponse,
                this::handleError) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("food", etFood.getText().toString().trim());
                params.put("bloodsugar", etBloodSugar.getText().toString().trim());
                params.put("date", etDate.getText().toString().trim());
                params.put("time", etTime.getText().toString().trim());
                params.put("day", etDay.getText().toString().trim());
                return params;
            }
        };

        queue.add(request);
    }

    private void handleResponse(String response) {
        try {
            JSONObject jsonResponse = new JSONObject(response);
            if (jsonResponse.getBoolean("success")) {
                Toast.makeText(this, "Data Saved Successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, BloodGlucoseSuccessMessage.class);
                intent.putExtra("Username", username); // Passing username to success screen
                startActivity(intent);
                finish();
            } else {
                String errorMessage = jsonResponse.optString("error", "Unknown error occurred");
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e(TAG, "JSON Error: " + e.getMessage());
            Toast.makeText(this, "Error processing response", Toast.LENGTH_LONG).show();
        }
    }

    private void handleError(VolleyError error) {
        Log.e(TAG, "Volley Error: " + error.getMessage());
        if (error.networkResponse != null) {
            Log.e(TAG, "Status Code: " + error.networkResponse.statusCode);
            Log.e(TAG, "Response Data: " + new String(error.networkResponse.data));
        }
        Toast.makeText(this, "Network Error: Please try again.", Toast.LENGTH_LONG).show();
    }

    private void navigateTo(Class<?> destination) {
        Intent intent = new Intent(this, destination);
        intent.putExtra("Username", username); // Passing username consistently
        startActivity(intent);
        if (destination.equals(PatientHomePage.class)) {
            finish(); // Only finish if going to home to maintain back stack
        }
    }
}