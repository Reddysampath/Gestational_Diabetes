package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class DoctorLoginActivity extends AppCompatActivity {

    private EditText editUsername, editPassword;
    private Button btnLogin;
    private TextView registerLink;
    private static final String LOGIN_URL = "http://192.168.110.171/gestational_diabetes/doctor_login.php";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_login);

        // Initialize UI elements
        editUsername = findViewById(R.id.doctorId);
        editPassword = findViewById(R.id.password);
        btnLogin = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerButton);

        // Login button click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // Register link click
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DoctorLoginActivity.this, DoctorRegistrationActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loginUser() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(DoctorLoginActivity.this, "Please enter Username and Password", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, LOGIN_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            Log.d("Server Response", response); // Debug log
                            JSONObject jsonResponse = new JSONObject(response);
                            if (jsonResponse.has("success")) {
                                Toast.makeText(DoctorLoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                                // Get user details
                                String username = jsonResponse.optString("Username", "N/A");
                                String email = jsonResponse.optString("Email", "N/A");

                                // Redirect to DoctorHomePage and pass the username
                                Intent intent = new Intent(DoctorLoginActivity.this, DoctorHomePage.class);
                                intent.putExtra("username", username); // Pass the username
                                intent.putExtra("Email", email); // Pass the email (if needed)
                                Log.d("DoctorLoginActivity", "Passing username: " + username); // Debug log
                                startActivity(intent);
                                finish(); // Close the current activity
                            } else {
                                Toast.makeText(DoctorLoginActivity.this, jsonResponse.getString("error"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(DoctorLoginActivity.this, "JSON Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(DoctorLoginActivity.this, "Volley Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("Username", username);
                params.put("Password", password);
                return params;
            }
        };

        queue.add(request);
    }
}