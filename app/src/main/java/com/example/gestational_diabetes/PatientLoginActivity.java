package com.example.gestational_diabetes;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.DefaultRetryPolicy;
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

public class PatientLoginActivity extends AppCompatActivity {

    private EditText editUsername, editPassword;
    private ProgressBar progressBar;
    private Button btnLogin;

    private static final String LOGIN_URL = "http://192.168.110.171/gestational_diabetes/patient_login.php";
    public static final String PREFS_NAME = "GestationalDiabetesPrefs";
    public static final String KEY_USERNAME = "current_username";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_SESSION_TOKEN = "session_token";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_login);

        initializeViews();
    }

    private void initializeViews() {
        editUsername = findViewById(R.id.username);
        editPassword = findViewById(R.id.password);
        progressBar = findViewById(R.id.progressBar);
        btnLogin = findViewById(R.id.Login);
        TextView registerLink = findViewById(R.id.registerButton);

        btnLogin.setOnClickListener(v -> attemptLogin());
        registerLink.setOnClickListener(v ->
                startActivity(new Intent(this, PatientRegisterActivity.class)));
    }

    private void attemptLogin() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (validateInputs(username, password)) {
            showLoading(true);
            sendLoginRequest(username, password);
        }
    }

    private boolean validateInputs(String username, String password) {
        if (username.isEmpty()) {
            editUsername.setError("Username required");
            editUsername.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            editPassword.setError("Password required");
            editPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void sendLoginRequest(String username, String password) {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, LOGIN_URL,
                response -> handleLoginResponse(response, username),
                error -> {
                    showLoading(false);
                    Toast.makeText(this, "Login failed. Please try again.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(request);
    }

    private void handleLoginResponse(String response, String username) {
        showLoading(false);

        if (response == null || response.trim().isEmpty()) {
            Toast.makeText(this, "Empty response from server", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject jsonResponse = new JSONObject(response);

            if (jsonResponse.has("success")) {
                if (jsonResponse.getBoolean("success")) {
                    saveLoginState(username);
                    navigateToHome(username);
                    return;
                } else {
                    String error = jsonResponse.optString("error", "Login failed");
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // If we get here, the response format is unexpected
            Toast.makeText(this, "Unexpected response format: " + response, Toast.LENGTH_LONG).show();

        } catch (JSONException e) {
            Log.e("LoginError", "Invalid JSON: " + response, e);
            Toast.makeText(this, "Server returned invalid data", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLoginState(String username) {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(KEY_USERNAME, username);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public static void logout(Context context) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(context, PatientLoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    private void navigateToHome(String username) {
        Intent intent = new Intent(this, PatientHomePage.class);
        intent.putExtra("Username", username);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        btnLogin.setEnabled(!show);
        btnLogin.setText(show ? "Please wait..." : "Login");
    }
}