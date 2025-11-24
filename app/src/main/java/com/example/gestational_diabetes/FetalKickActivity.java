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
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class FetalKickActivity extends AppCompatActivity {

    private EditText etDate, etTime, etDay, etKickCount;
    private Button btnHistory, btnAdd;
    private ImageButton imgBack, homeButton, settingsButton, profileButton;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fetal_kick);

        // Retrieve and validate username from the intent
        if (getIntent() != null && getIntent().hasExtra("Username")) {
            username = getIntent().getStringExtra("Username");
        }

        if (username == null || username.isEmpty()) {
            Toast.makeText(this, "User not identified. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initializeViews();
        setDateTimeAutomatically();
        setupClickListeners();
    }

    private void initializeViews() {
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        etDay = findViewById(R.id.et_day);
        etKickCount = findViewById(R.id.et_kick_count);
        btnHistory = findViewById(R.id.btn_history);
        btnAdd = findViewById(R.id.btn_add);
        imgBack = findViewById(R.id.backButton);

        // Initialize bottom navigation ImageButtons
        homeButton = findViewById(R.id.home_button);
        settingsButton = findViewById(R.id.settings_button);
        profileButton = findViewById(R.id.profile_button);

        // Disable manual input for date/time fields
        etDate.setFocusable(false);
        etTime.setFocusable(false);
        etDay.setFocusable(false);
    }

    private void setDateTimeAutomatically() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());

        etDate.setText(dateFormat.format(calendar.getTime()));
        etTime.setText(timeFormat.format(calendar.getTime()));
        etDay.setText(dayFormat.format(calendar.getTime()));
    }

    private void setupClickListeners() {
        btnAdd.setOnClickListener(v -> {
            String kicks = etKickCount.getText().toString().trim();

            if (kicks.isEmpty()) {
                Toast.makeText(FetalKickActivity.this, "Please enter kick count!", Toast.LENGTH_SHORT).show();
            } else {
                try {
                    int kickCount = Integer.parseInt(kicks);
                    if (kickCount <= 0) {
                        Toast.makeText(FetalKickActivity.this, "Kick count must be positive", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saveFetalKickData(username, kicks);
                } catch (NumberFormatException e) {
                    Toast.makeText(FetalKickActivity.this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickActivity.this, FetalKickHistoryPatientView.class);
            intent.putExtra("Username", username); // Make sure this matches what you're expecting in the next activity
            startActivity(intent);
        });

        imgBack.setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickActivity.this, PatientHomePage.class);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });

        // Bottom Navigation Click Listeners
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickActivity.this, PatientHomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickActivity.this, SettingsActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickActivity.this, PatientProfileActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });
    }

    private void saveFetalKickData(String username, String kicks) {
        String SAVE_URL = "http://192.168.110.171/gestational_diabetes/fetal_count.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, SAVE_URL,
                response -> {
                    Log.d("FetalKick", "Server Response: " + response);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            Toast.makeText(FetalKickActivity.this, "Data Saved Successfully", Toast.LENGTH_SHORT).show();

                            // Clear input after successful save
                            etKickCount.setText("");

                            // Navigate to confirmation screen
                            Intent intent = new Intent(FetalKickActivity.this, FetalKickCountEntry.class);
                            intent.putExtra("Username", username);
                            startActivity(intent);
                            finish();
                        } else {
                            String error = jsonResponse.optString("message", "Save failed");
                            Toast.makeText(FetalKickActivity.this, error, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Log.e("FetalKick", "JSON Error", e);
                        Toast.makeText(FetalKickActivity.this, "Error processing response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("FetalKick", "Volley Error", error);
                    Toast.makeText(FetalKickActivity.this, "Network error. Please try again.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("fetal_count", kicks);
                params.put("date", etDate.getText().toString());
                params.put("time", etTime.getText().toString());
                params.put("day", etDay.getText().toString());
                Log.d("FetalKick", "Request Params: " + params.toString());
                return params;
            }

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/x-www-form-urlencoded");
                return headers;
            }
        };

        queue.add(request);
    }
}