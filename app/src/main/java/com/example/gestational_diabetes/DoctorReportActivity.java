package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DoctorReportActivity extends AppCompatActivity {
    private TextView riskTextView, scanNameTextView, suggestionsTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_report);

        riskTextView = findViewById(R.id.riskTextView);
        scanNameTextView = findViewById(R.id.scanNameTextView);
        suggestionsTextView = findViewById(R.id.suggestionsTextView);

        // Get the back button from layout and set click listener
        Button backButton = findViewById(R.id.bottomBackButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(DoctorReportActivity.this, PatientHomePage.class);

            // Preserve the username
            String username = getIntent().getStringExtra("Username");
            if (username != null) {
                intent.putExtra("Username", username);
            }

            startActivity(intent);
            finish(); // Optional: removes current activity from stack
        });

        // Rest of your existing code remains unchanged
        String username = getIntent().getStringExtra("Username");
        Log.d("DoctorReport", "Received username: " + (username != null ? username : "NULL"));

        if (username == null) {
            riskTextView.setText("Error: No username provided");
            return;
        }

        new FetchReportTask().execute(username);
    }

    // Rest of your existing AsyncTask class remains unchanged
    private class FetchReportTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                URL url = new URL("http://192.168.110.171/gestational_diabetes/get_report.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "username=" + params[0];
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                return response.toString();
            } catch (Exception e) {
                Log.e("FetchReportTask", "Error: " + e.getMessage());
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                Log.d("FetchReportTask", "Raw response: " + result);
                JSONObject json = new JSONObject(result);

                if (json.has("error")) {
                    riskTextView.setText("Error: " + json.getString("error"));
                    return;
                }

                riskTextView.setText(" " + json.getString("risk_level"));
                scanNameTextView.setText(" " + json.getString("scan_name"));
                suggestionsTextView.setText(" " + json.getString("suggestions"));
            } catch (Exception e) {
                Log.e("FetchReportTask", "JSON Error: " + e.getMessage());
                riskTextView.setText("Error loading report. Data: " + result);
            }
        }
    }
}