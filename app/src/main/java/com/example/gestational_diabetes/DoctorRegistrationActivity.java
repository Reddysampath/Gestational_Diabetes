package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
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

public class DoctorRegistrationActivity extends AppCompatActivity {
    EditText etFullname, etGender, etPhoneNumber, etEmail, etSpecialization, etExperience, etUsername, etPassword, etConfirmPassword;
    Button btnRegister, btnLogin;
    RequestQueue requestQueue;

    private static final String REGISTER_URL = "http://192.168.110.171/gestational_diabetes/doctor_register.php"; // Change if needed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_registration);

        // Initialize views
        etFullname = findViewById(R.id.fullname);
        etGender = findViewById(R.id.gender);
        etPhoneNumber = findViewById(R.id.phone);
        etEmail = findViewById(R.id.email);
        etSpecialization = findViewById(R.id.specialization);
        etExperience = findViewById(R.id.experience);
        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        etConfirmPassword = findViewById(R.id.confirm_password);
        btnRegister = findViewById(R.id.register_btn);
        btnLogin = findViewById(R.id.login);

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        // Set click listener for register button
        btnRegister.setOnClickListener(v -> registerDoctor());

        // Redirect to login page
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorRegistrationActivity.this, DoctorLoginActivity.class);
            startActivity(intent);
        });
    }

    private void registerDoctor() {
        // Get input values
        String fullname = etFullname.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String specialization = etSpecialization.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validate input fields
        if (fullname.isEmpty() || gender.isEmpty() || phone.isEmpty() || email.isEmpty() || specialization.isEmpty() ||
                experience.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate fullname (only letters and spaces)
        if (!fullname.matches("[a-zA-Z ]+")) {
            Toast.makeText(this, "Fullname should contain only letters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate gender (only letters)
        if (!gender.matches("[a-zA-Z]+")) {
            Toast.makeText(this, "Gender should contain only letters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate phone number (exactly 10 digits)
        if (!phone.matches("\\d{10}")) {
            Toast.makeText(this, "Phone number must be 10 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password match
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password strength (at least 6 characters)
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate experience (should be a number)
        try {
            int exp = Integer.parseInt(experience);
            if (exp < 0) {
                Toast.makeText(this, "Experience cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Experience should be a number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create JSON object to send data
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("Fullname", fullname);
            jsonObject.put("Gender", gender);
            jsonObject.put("Phone_number", phone);
            jsonObject.put("Email", email);
            jsonObject.put("Specialization", specialization);
            jsonObject.put("Experience", experience);
            jsonObject.put("Username", username);
            jsonObject.put("Password", password);
            jsonObject.put("Confirm_Password", confirmPassword);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Send JSON request to server
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, REGISTER_URL, jsonObject,
                response -> {
                    try {
                        // Log the server response for debugging
                        Log.d("Server Response", response.toString());

                        if (response.has("message")) {
                            String message = response.getString("message");
                            Toast.makeText(DoctorRegistrationActivity.this, message, Toast.LENGTH_SHORT).show();

                            // Check for the exact message returned by the server
                            if (message.equalsIgnoreCase("Doctor registration successful.")) {
                                // Redirect to DoctorLoginActivity
                                Intent intent = new Intent(DoctorRegistrationActivity.this, DoctorLoginActivity.class);
                                startActivity(intent);
                                finish(); // Close the current activity
                            } else {
                                Toast.makeText(DoctorRegistrationActivity.this, "Unexpected response: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } else if (response.has("error")) {
                            String error = response.getString("error");
                            Toast.makeText(DoctorRegistrationActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(DoctorRegistrationActivity.this, "Response parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", error.toString());
                    Toast.makeText(DoctorRegistrationActivity.this, "Network Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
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