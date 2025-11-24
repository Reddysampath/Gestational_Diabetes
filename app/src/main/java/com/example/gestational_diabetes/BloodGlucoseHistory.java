package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BloodGlucoseHistory extends AppCompatActivity {

    private static final String TAG = "GlucoseHistory";
    private static final int VOLLEY_TIMEOUT = 10000;

    private RecyclerView rvGlucoseHistory;
    private TextView tvPatientInfo, tvEmptyView;
    private ProgressBar progressBar;
    private GlucoseHistoryAdapter adapter;
    private List<Object> displayItems = new ArrayList<>();
    private RequestQueue requestQueue;
    private String patientId, username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_glucose_history);

        initViews();
        patientId = getIntent().getStringExtra("PATIENT_ID");
        username = getIntent().getStringExtra("USERNAME");

        if (patientId == null || patientId.isEmpty()) {
            showErrorAndFinish("Patient ID not found");
            return;
        }

        Log.d(TAG, "Initializing with patient ID: " + patientId + " and username: " + username);
        requestQueue = Volley.newRequestQueue(this);
        setupRecyclerView();
        fetchPatientDetails();
    }

    private void initViews() {
        rvGlucoseHistory = findViewById(R.id.rvGlucoseHistory);
        tvPatientInfo = findViewById(R.id.tvPatientInfo);
        tvEmptyView = findViewById(R.id.tvEmptyView);
        progressBar = findViewById(R.id.progressBar);

        // Back button setup
        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(BloodGlucoseHistory.this, DoctorView4Page.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });
    }

    private void setupRecyclerView() {
        rvGlucoseHistory.setLayoutManager(new LinearLayoutManager(this));
        rvGlucoseHistory.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new GlucoseHistoryAdapter(displayItems);
        rvGlucoseHistory.setAdapter(adapter);
    }

    private void fetchPatientDetails() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_patient_by_id.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        Log.d(TAG, "Patient response: " + response);
                        JSONObject jsonResponse = new JSONObject(response);

                        if (jsonResponse.getBoolean("success")) {
                            username = jsonResponse.optString("username", "");
                            updatePatientInfo(patientId, username);
                            fetchGlucoseHistory();
                        } else {
                            String errorMsg = jsonResponse.optString("message", "Failed to load patient details");
                            showError(errorMsg);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing patient response", e);
                        showError("Invalid patient data format");
                    }
                },
                error -> {
                    Log.e(TAG, "Network error", error);
                    showError("Network error: " + error.getMessage());
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("patient_id", patientId);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                VOLLEY_TIMEOUT,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }

    private void fetchGlucoseHistory() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_glucose_by_username.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    showLoading(false);
                    try {
                        Log.d(TAG, "Glucose response: " + response);
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            JSONArray entries = jsonResponse.getJSONArray("data");
                            if (entries.length() > 0) {
                                processGlucoseEntries(entries);
                            } else {
                                showEmptyState("No glucose records found");
                            }
                        } else {
                            showError(jsonResponse.optString("message", "Failed to load glucose history"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing glucose response", e);
                        showError("Invalid data format: " + e.getMessage());
                    }
                },
                error -> {
                    showLoading(false);
                    Log.e(TAG, "Network error", error);
                    showError("Network error: " + error.getMessage());
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                VOLLEY_TIMEOUT,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(request);
    }

    private void processGlucoseEntries(JSONArray entries) {
        try {
            displayItems.clear();
            List<GlucoseEntry> allEntries = new ArrayList<>();

            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                GlucoseEntry glucoseEntry = new GlucoseEntry(
                        entry.getString("date"),
                        entry.getString("time"),
                        entry.getString("day"),
                        entry.getString("food"),
                        entry.getString("bloodsugar"),
                        entry.optString("measurement_time", "")
                );
                allEntries.add(glucoseEntry);
            }

            Collections.sort(allEntries, (e1, e2) -> {
                int dateCompare = e2.getDate().compareTo(e1.getDate());
                if (dateCompare != 0) return dateCompare;
                return e2.getTime().compareTo(e1.getTime());
            });

            String currentDate = null;
            for (GlucoseEntry entry : allEntries) {
                if (!entry.getDate().equals(currentDate)) {
                    currentDate = entry.getDate();
                    displayItems.add(new DateHeader(currentDate, entry.getDay()));
                }
                displayItems.add(entry);
            }

            adapter.notifyDataSetChanged();
            checkEmptyState();
        } catch (JSONException e) {
            Log.e(TAG, "Error processing entries", e);
            showError("Error processing data");
        }
    }

    private void updatePatientInfo(String patientId, String username) {
        String info = String.format("Patient ID: %s\nUsername: %s", patientId, username);
        tvPatientInfo.setText(info);
    }

    private void checkEmptyState() {
        boolean isEmpty = displayItems.isEmpty();
        tvEmptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvGlucoseHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void showEmptyState(String message) {
        tvEmptyView.setText(message);
        tvEmptyView.setVisibility(View.VISIBLE);
        rvGlucoseHistory.setVisibility(View.GONE);
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        rvGlucoseHistory.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        tvEmptyView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        showEmptyState(message);
    }

    private void showErrorAndFinish(String message) {
        showError(message);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }

    public static class GlucoseEntry {
        private final String date, time, day, foodType, glucoseLevel, measurementTime;

        public GlucoseEntry(String date, String time, String day,
                            String foodType, String glucoseLevel, String measurementTime) {
            this.date = date;
            this.time = time;
            this.day = day;
            this.foodType = foodType;
            this.glucoseLevel = glucoseLevel;
            this.measurementTime = measurementTime;
        }

        public String getFormattedTime() {
            return measurementTime.isEmpty() ? time : String.format("%s (%s)", time, measurementTime);
        }
        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getDay() { return day; }
        public String getFoodType() { return foodType; }
        public String getGlucoseLevel() { return glucoseLevel + " mg/dL"; }
    }

    public static class DateHeader {
        private final String date, day;

        public DateHeader(String date, String day) {
            this.date = date;
            this.day = day;
        }

        public String getDate() { return date; }
        public String getDay() { return day; }
    }

    public static class GlucoseHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ENTRY = 1;

        private final List<Object> items;

        public GlucoseHistoryAdapter(List<Object> items) {
            this.items = items;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position) instanceof DateHeader ? TYPE_HEADER : TYPE_ENTRY;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            if (viewType == TYPE_HEADER) {
                View view = inflater.inflate(R.layout.item_date_header, parent, false);
                return new DateHeaderViewHolder(view);
            } else {
                View view = inflater.inflate(R.layout.item_glucose_entry, parent, false);
                return new GlucoseEntryViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder.getItemViewType() == TYPE_HEADER) {
                DateHeader header = (DateHeader) items.get(position);
                DateHeaderViewHolder headerHolder = (DateHeaderViewHolder) holder;
                headerHolder.tvDate.setText(String.format("%s, %s", header.getDay(), header.getDate()));
            } else {
                GlucoseEntry entry = (GlucoseEntry) items.get(position);
                GlucoseEntryViewHolder entryHolder = (GlucoseEntryViewHolder) holder;

                entryHolder.tvTime.setText(entry.getFormattedTime());
                entryHolder.tvFoodType.setText("Food: " + entry.getFoodType());
                entryHolder.tvGlucoseLevel.setText("Glucose: " + entry.getGlucoseLevel());
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
            TextView tvDate;

            DateHeaderViewHolder(View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tvDateHeader);
            }
        }

        static class GlucoseEntryViewHolder extends RecyclerView.ViewHolder {
            TextView tvTime, tvFoodType, tvGlucoseLevel;

            GlucoseEntryViewHolder(View itemView) {
                super(itemView);
                tvTime = itemView.findViewById(R.id.tvTime);
                tvFoodType = itemView.findViewById(R.id.tvFoodType);
                tvGlucoseLevel = itemView.findViewById(R.id.tvGlucoseLevel);
            }
        }
    }
}