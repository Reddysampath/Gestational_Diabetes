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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WeightGainHistory extends AppCompatActivity {

    private static final String TAG = "WeightGainHistory";
    private static final int VOLLEY_TIMEOUT = 10000;

    private RecyclerView rvWeightHistory;
    private TextView tvPatientInfo, tvEmptyView;
    private ProgressBar progressBar;
    private WeightHistoryAdapter adapter;
    private List<Object> displayItems = new ArrayList<>();
    private RequestQueue requestQueue;
    private String patientId, username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_gain_history);

        initViews();
        patientId = getIntent().getStringExtra("PATIENT_ID");
        username = getIntent().getStringExtra("USERNAME");

        if (patientId == null || patientId.isEmpty()) {
            showErrorAndFinish("Patient ID not found");
            return;
        }

        Log.d(TAG, "Initializing with patient ID: " + patientId);
        requestQueue = Volley.newRequestQueue(this);
        setupRecyclerView();
        fetchPatientDetails();

        // Add back button functionality
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(WeightGainHistory.this, DoctorView4Page.class);
            intent.putExtra("PATIENT_ID", patientId);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {
        rvWeightHistory = findViewById(R.id.rvWeightHistory);
        tvPatientInfo = findViewById(R.id.tvPatientInfo);
        tvEmptyView = findViewById(R.id.tvEmptyView);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        rvWeightHistory.setLayoutManager(new LinearLayoutManager(this));
        rvWeightHistory.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new WeightHistoryAdapter(displayItems);
        rvWeightHistory.setAdapter(adapter);
    }

    private void fetchPatientDetails() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_patient_by_id.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            String fullName = jsonResponse.optString("fullname", "");
                            username = jsonResponse.optString("username", "");
                            updatePatientInfo(patientId, username, fullName);
                            fetchWeightHistory();
                        } else {
                            showError(jsonResponse.optString("message", "Failed to load patient details"));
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

    private void fetchWeightHistory() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_weight_by_username.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    showLoading(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            JSONArray entries = jsonResponse.getJSONArray("data");
                            if (entries.length() > 0) {
                                processWeightEntries(entries);
                            } else {
                                showEmptyState("No weight records found");
                            }
                        } else {
                            showError(jsonResponse.optString("message", "Failed to load weight history"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing weight response", e);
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

    private void processWeightEntries(JSONArray entries) {
        try {
            displayItems.clear();
            List<WeightEntry> allEntries = new ArrayList<>();

            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);

                double weightValue;
                try {
                    weightValue = entry.getDouble("weight");
                } catch (JSONException e) {
                    try {
                        String weightStr = entry.optString("weight", "0").trim();
                        weightValue = Double.parseDouble(weightStr);
                    } catch (NumberFormatException ex) {
                        weightValue = 0;
                        Log.e(TAG, "Failed to parse weight", ex);
                    }
                }

                WeightEntry weightEntry = new WeightEntry(
                        formatDate(entry.optString("date", "N/A")),
                        formatTime(entry.optString("time", "N/A")),
                        entry.optString("day", "N/A"),
                        weightValue,
                        entry.optString("created_at", "N/A")
                );
                allEntries.add(weightEntry);
            }

            Collections.sort(allEntries, (e1, e2) -> e2.getCreatedAt().compareTo(e1.getCreatedAt()));

            String currentDate = null;
            for (WeightEntry entry : allEntries) {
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
            showError("Error processing data: " + e.getMessage());
        }
    }

    private String formatDate(String dbDate) {
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = dbFormat.parse(dbDate);
            return displayFormat.format(date);
        } catch (Exception e) {
            return dbDate;
        }
    }

    private String formatTime(String dbTime) {
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date time = dbFormat.parse(dbTime);
            return displayFormat.format(time);
        } catch (Exception e) {
            return dbTime;
        }
    }

    private void updatePatientInfo(String patientId, String username, String fullName) {
        StringBuilder info = new StringBuilder();
        info.append("Patient ID: ").append(patientId).append("\n");
        info.append("Username: ").append(username);

        if (fullName != null && !fullName.isEmpty()) {
            info.append("\nName: ").append(fullName);
        }

        tvPatientInfo.setText(info.toString());
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        rvWeightHistory.setVisibility(isLoading ? View.GONE : View.VISIBLE);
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

    private void showEmptyState(String message) {
        tvEmptyView.setText(message);
        tvEmptyView.setVisibility(View.VISIBLE);
        rvWeightHistory.setVisibility(View.GONE);
    }

    private void checkEmptyState() {
        boolean isEmpty = displayItems.isEmpty();
        tvEmptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvWeightHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }

    public static class WeightEntry {
        private final String date, time, day, createdAt;
        private final double weightGain;

        public WeightEntry(String date, String time, String day, double weightGain, String createdAt) {
            this.date = date;
            this.time = time;
            this.day = day;
            this.weightGain = weightGain;
            this.createdAt = createdAt;
        }

        public String getFormattedTime() { return time; }
        public String getDate() { return date; }
        public String getDay() { return day; }
        public double getWeightGain() { return weightGain; }
        public String getWeightGainFormatted() {
            return String.format(Locale.getDefault(), "%.1f kg", weightGain);
        }
        public String getCreatedAt() { return createdAt; }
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

    public static class WeightHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ENTRY = 1;

        private final List<Object> items;

        public WeightHistoryAdapter(List<Object> items) {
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
                View view = inflater.inflate(R.layout.item_weight_entry, parent, false);
                return new WeightEntryViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder.getItemViewType() == TYPE_HEADER) {
                DateHeader header = (DateHeader) items.get(position);
                DateHeaderViewHolder headerHolder = (DateHeaderViewHolder) holder;
                headerHolder.tvDate.setText(String.format("%s, %s", header.getDay(), header.getDate()));
            } else {
                WeightEntry entry = (WeightEntry) items.get(position);
                WeightEntryViewHolder entryHolder = (WeightEntryViewHolder) holder;

                entryHolder.tvTime.setText(entry.getFormattedTime());
                entryHolder.tvWeight.setText(entry.getWeightGainFormatted());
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

        static class WeightEntryViewHolder extends RecyclerView.ViewHolder {
            TextView tvTime, tvWeight;

            WeightEntryViewHolder(View itemView) {
                super(itemView);
                tvTime = itemView.findViewById(R.id.tvTime);
                tvWeight = itemView.findViewById(R.id.tvWeight);
            }
        }
    }
}