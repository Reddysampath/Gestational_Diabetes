package com.example.gestational_diabetes;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class PatientRegisterActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "new_patient_channel";
    private static final int NOTIFICATION_ID = 1001;

    private ActivityResultLauncher<String> requestPermissionLauncher;
    private boolean hasNotificationPermission = false;

    // UI elements
    private EditText etFullname, etPhone, etDob, etGestAge, etAddress, etDiabetesHistory, etUsername, etPassword, etConfirmPassword;
    private Button btnRegister, btnLogin;
    private RequestQueue requestQueue;

    private static final String REGISTER_URL = "http://192.168.110.171/gestational_diabetes/patient_register.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_register);

        // Initialize permission launcher
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    hasNotificationPermission = isGranted;
                    if (!isGranted) {
                        Toast.makeText(this,
                                "Notification permission denied - doctors won't be notified",
                                Toast.LENGTH_LONG).show();
                    }
                }
        );

        checkNotificationPermission();
        createNotificationChannel();
        initializeViews();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                hasNotificationPermission = true;
            } else {
                if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                    Toast.makeText(this,
                            "Notifications help doctors be alerted when new patients register",
                            Toast.LENGTH_LONG).show();
                }
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            // Permission not required for pre-Android 13
            hasNotificationPermission = true;
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "New Patient Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alerts doctors about new patient registrations");
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void initializeViews() {
        etFullname = findViewById(R.id.fullname);
        etPhone = findViewById(R.id.phone);
        etDob = findViewById(R.id.dob);
        etGestAge = findViewById(R.id.gestationalAge);
        etAddress = findViewById(R.id.address);
        etDiabetesHistory = findViewById(R.id.diabetesHistory);
        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        etConfirmPassword = findViewById(R.id.confirm_password);
        btnRegister = findViewById(R.id.register_btn);
        btnLogin = findViewById(R.id.loginButton);

        requestQueue = Volley.newRequestQueue(this);

        etDob.setOnClickListener(v -> showDatePickerDialog());
        btnRegister.setOnClickListener(v -> registerPatient());
        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(PatientRegisterActivity.this, PatientLoginActivity.class));
        });
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) ->
                        etDob.setText(String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void registerPatient() {
        String fullname = etFullname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String gestAge = etGestAge.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String diabetesHistory = etDiabetesHistory.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (!validateInputs(fullname, phone, dob, gestAge, address, diabetesHistory, username, password, confirmPassword)) {
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("Fullname", fullname);
            jsonObject.put("Phone_number", phone);
            jsonObject.put("Date_of_Birth", dob);
            jsonObject.put("Gestational_Age", gestAge);
            jsonObject.put("Address", address);
            jsonObject.put("History_of_Diabetes", diabetesHistory);
            jsonObject.put("Username", username);
            jsonObject.put("Password", password);
            jsonObject.put("Confirm_Password", confirmPassword);
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    REGISTER_URL,
                    jsonObject,
                    response -> handleRegistrationResponse(response, fullname, username),
                    error -> {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(this, "Registration failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
            ) {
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

            requestQueue.add(request);

        } catch (JSONException e) {
            Toast.makeText(this, "Error creating registration request", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String fullname, String phone, String dob,
                                   String gestAge, String address, String diabetesHistory,
                                   String username, String password, String confirmPassword) {
        if (fullname.isEmpty() || phone.isEmpty() || dob.isEmpty() || gestAge.isEmpty() || address.isEmpty() ||
                diabetesHistory.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate fullname (only letters and spaces)
        if (!fullname.matches("[a-zA-Z ]+")) {
            Toast.makeText(this, "Fullname should contain only letters and spaces", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate phone number (exactly 10 digits)
        if (!phone.matches("\\d{10}")) {
            Toast.makeText(this, "Phone number must be 10 digits", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate date of birth format (simple format check: dd/mm/yyyy or dd-mm-yyyy)
        if (!dob.matches("^(0[1-9]|[12][0-9]|3[01])[-/](0[1-9]|1[012])[-/]\\d{4}$")) {
            Toast.makeText(this, "Please enter date in DD/MM/YYYY or DD-MM-YYYY format", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate gestational age (should be a positive number between 1-42 weeks)
        try {
            int age = Integer.parseInt(gestAge);
            if (age < 1 || age > 42) {
                Toast.makeText(this, "Gestational age must be between 1-42 weeks", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Gestational age must be a number", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate username (alphanumeric with optional underscores)
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            Toast.makeText(this, "Username can only contain letters, numbers and underscores", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate password match
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Validate password strength (at least 6 characters with at least one number)
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!password.matches(".*\\d.*")) {
            Toast.makeText(this, "Password must contain at least one number", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void handleRegistrationResponse(JSONObject response, String fullname, String username) {
        try {
            Log.d("RegistrationResponse", response.toString()); // Add this line to see the actual response

            if (response.getBoolean("success")) {
                // 1. Send notification to doctor
                sendDoctorNotification(fullname, username);

                // 2. Navigate patient to their home page
                Intent patientIntent = new Intent(this, PatientHomePage.class);
                patientIntent.putExtra("Username", username);
                startActivity(patientIntent);
                finish();

                // 3. Also send broadcast to DoctorHomePage
                sendBroadcastToDoctor(fullname, username);
            } else {
                String error = response.optString("error", "Registration failed");
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                Log.e("RegistrationError", error);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error processing registration: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("RegistrationError", "Response: " + response.toString(), e);
        }
    }

    private void sendDoctorNotification(String patientName, String username) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                Log.w("Notification", "Notification permission not granted");
                return;
            }

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.img_8)
                    .setContentTitle("New Patient Registered")
                    .setContentText(patientName + " (" + username + ")")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            NotificationManagerCompat manager = NotificationManagerCompat.from(this);
            if (manager.areNotificationsEnabled()) {
                manager.notify(NOTIFICATION_ID, builder.build());
            }
        } catch (SecurityException e) {
            Log.e("Notification", "Security exception: " + e.getMessage());
        }
    }

    private void sendBroadcastToDoctor(String patientName, String username) {
        Intent broadcastIntent = new Intent();
        broadcastIntent.setAction("com.example.gestational_diabetes.NEW_PATIENT");
        broadcastIntent.putExtra("patient_name", patientName);
        broadcastIntent.putExtra("username", username);
        sendBroadcast(broadcastIntent);
    }
}