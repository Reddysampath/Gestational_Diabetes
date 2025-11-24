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
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class WeightGainActivity extends AppCompatActivity {

    private EditText edtDate, edtTime, edtDay, edtWeight;
    private Button btnAdd, btnHistory;
    private ImageButton imgBack, homeButton, settingsButton, profileButton;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weightgain);

        // Initialize all views first
        initializeViews();

        // Then get username from intent
        username = getIntent().getStringExtra("Username");
        if (username == null || username.isEmpty()) {
            Toast.makeText(this, "User not identified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set current date and time
        setDateTimeAutomatically();

        // Finally setup click listeners
        setupClickListeners();
    }

    private void initializeViews() {
        // Input fields
        edtDate = findViewById(R.id.edt_date);
        edtTime = findViewById(R.id.edt_time);
        edtDay = findViewById(R.id.edt_day);
        edtWeight = findViewById(R.id.edt_weight);

        // Action buttons
        btnAdd = findViewById(R.id.btn_add);
        btnHistory = findViewById(R.id.btn_history);

        // Navigation buttons
        imgBack = findViewById(R.id.backButton);
        homeButton = findViewById(R.id.home_button);
        settingsButton = findViewById(R.id.settings_button);
        profileButton = findViewById(R.id.profile_button);

        // Debug checks
        if (imgBack == null) Log.e("WeightGain", "Back button not found");
        if (homeButton == null) Log.e("WeightGain", "Home button not found");
        if (settingsButton == null) Log.e("WeightGain", "Settings button not found");
        if (profileButton == null) Log.e("WeightGain", "Profile button not found");

        // Disable manual input for date/time fields
        edtDate.setFocusable(false);
        edtTime.setFocusable(false);
        edtDay.setFocusable(false);
    }

    private void setDateTimeAutomatically() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());

        edtDate.setText(dateFormat.format(calendar.getTime()));
        edtTime.setText(timeFormat.format(calendar.getTime()));
        edtDay.setText(dayFormat.format(calendar.getTime()));
    }

    private void setupClickListeners() {
        // Back Button
        if (imgBack != null) {
            imgBack.setOnClickListener(v -> {
                Intent intent = new Intent(WeightGainActivity.this, PatientHomePage.class);
                intent.putExtra("Username", username);
                startActivity(intent);
                finish();
            });
        }

        // Add Button
        btnAdd.setOnClickListener(v -> {
            String weight = edtWeight.getText().toString().trim();
            if (weight.isEmpty()) {
                Toast.makeText(this, "Please enter weight!", Toast.LENGTH_SHORT).show();
            } else {
                saveWeightData(username, weight);
            }
        });

        // History Button - Updated to pass username
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(WeightGainActivity.this, WeightGainHistoryPatientView.class);
            intent.putExtra("Username", username); // Pass the username to the history view
            startActivity(intent);
        });

        // Bottom Navigation Buttons
        if (homeButton != null) {
            homeButton.setOnClickListener(v -> {
                Intent intent = new Intent(WeightGainActivity.this, PatientHomePage.class);
                intent.putExtra("Username", username);
                startActivity(intent);
                finish();
            });
        }

        if (settingsButton != null) {
            settingsButton.setOnClickListener(v -> {
                Intent intent = new Intent(WeightGainActivity.this, SettingsActivity.class);
                intent.putExtra("Username", username);
                startActivity(intent);
            });
        }

        if (profileButton != null) {
            profileButton.setOnClickListener(v -> {
                Intent intent = new Intent(WeightGainActivity.this, PatientProfileActivity.class);
                intent.putExtra("Username", username);
                startActivity(intent);
            });
        }
    }

    private void saveWeightData(String username, String weight) {
        try {
            double weightValue = Double.parseDouble(weight);
            if (weightValue <= 0) {
                Toast.makeText(this, "Weight must be positive", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid weight number", Toast.LENGTH_SHORT).show();
            return;
        }

        String SAVE_URL = "http://192.168.110.171/gestational_diabetes/weight_gain.php";
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, SAVE_URL,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            Toast.makeText(this, "Weight data saved successfully", Toast.LENGTH_SHORT).show();
                            edtWeight.setText("");
                            Intent intent = new Intent(WeightGainActivity.this, WeightGainSuccessActivity.class);
                            intent.putExtra("Username", username);
                            startActivity(intent);
                            finish();
                        } else {
                            String error = jsonResponse.optString("message", "Unknown error occurred");
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Log.e("WeightGain", "JSON Error", e);
                        Toast.makeText(this, "Error processing response", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("WeightGain", "Volley Error", error);
                    Toast.makeText(this, "Network error. Please try again.", Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("weight_gain", weight);
                params.put("date", edtDate.getText().toString());
                params.put("time", edtTime.getText().toString());
                params.put("day", edtDay.getText().toString());
                return params;
            }
        };

        queue.add(request);
    }
}