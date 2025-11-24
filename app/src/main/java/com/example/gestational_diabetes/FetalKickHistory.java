package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class FetalKickHistory extends AppCompatActivity {

    private static final String TAG = "FetalKickHistory";
    private static final int VOLLEY_TIMEOUT = 10000;

    private RecyclerView rvFetalKickHistory;
    private TextView tvPatientInfo, tvEmptyView;
    private ProgressBar progressBar;
    private FetalKickAdapter adapter;
    private List<Object> displayItems = new ArrayList<>();
    private RequestQueue requestQueue;
    private String patientId, username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fetal_kick_history);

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
    }

    private void initViews() {
        rvFetalKickHistory = findViewById(R.id.rvFetalKickHistory);
        tvPatientInfo = findViewById(R.id.tvPatientInfo);
        tvEmptyView = findViewById(R.id.tvEmptyView);
        progressBar = findViewById(R.id.progressBar);

        // Set click listener for back button
        findViewById(R.id.backButton).setOnClickListener(v -> {
            Intent intent = new Intent(FetalKickHistory.this, DoctorView4Page.class);
            intent.putExtra("PATIENT_ID", patientId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });
    }

    private void setupRecyclerView() {
        rvFetalKickHistory.setLayoutManager(new LinearLayoutManager(this));
        rvFetalKickHistory.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new FetalKickAdapter(displayItems);
        rvFetalKickHistory.setAdapter(adapter);
    }

    private void fetchPatientDetails() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_patient_by_id.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            username = jsonResponse.optString("username", "");
                            updatePatientInfo(patientId, username);
                            fetchFetalKickHistory();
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

    private void fetchFetalKickHistory() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_fetalkick_by_username.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    showLoading(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            JSONArray entries = jsonResponse.getJSONArray("data");
                            if (entries.length() > 0) {
                                processFetalKickEntries(entries);
                            } else {
                                showEmptyState("No fetal kick records found");
                            }
                        } else {
                            showError(jsonResponse.optString("message", "Failed to load fetal kick history"));
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing fetal kick response", e);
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

    private void processFetalKickEntries(JSONArray entries) {
        try {
            displayItems.clear();
            List<FetalKickEntry> allEntries = new ArrayList<>();

            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                FetalKickEntry fetalKickEntry = new FetalKickEntry(
                        entry.getString("date"),
                        entry.getString("time"),
                        entry.getString("day"),
                        entry.getString("fetal_count"),
                        entry.getString("created_at")
                );
                allEntries.add(fetalKickEntry);
            }

            // Sort by date (newest first)
            Collections.sort(allEntries, (e1, e2) -> e2.getCreatedAt().compareTo(e1.getCreatedAt()));

            // Group by date
            String currentDate = null;
            for (FetalKickEntry entry : allEntries) {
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
        StringBuilder info = new StringBuilder();
        info.append("Patient ID: ").append(patientId);

        if (!username.isEmpty()) {
            info.append("\nUsername: ").append(username);
        }

        tvPatientInfo.setText(info.toString());
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        rvFetalKickHistory.setVisibility(isLoading ? View.GONE : View.VISIBLE);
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
        rvFetalKickHistory.setVisibility(View.GONE);
    }

    private void checkEmptyState() {
        boolean isEmpty = displayItems.isEmpty();
        tvEmptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvFetalKickHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }

    public static class FetalKickEntry {
        private final String date, time, day, fetalCount, createdAt;

        public FetalKickEntry(String date, String time, String day, String fetalCount, String createdAt) {
            this.date = date;
            this.time = time;
            this.day = day;
            this.fetalCount = fetalCount;
            this.createdAt = createdAt;
        }

        public String getFormattedTime() {
            return time;
        }
        public String getDate() { return date; }
        public String getDay() { return day; }
        public String getFetalCount() { return fetalCount + " kicks"; }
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

    public static class FetalKickAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ENTRY = 1;

        private final List<Object> items;

        public FetalKickAdapter(List<Object> items) {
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
                View view = inflater.inflate(R.layout.item_fetal_kick_entry, parent, false);
                return new FetalKickEntryViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder.getItemViewType() == TYPE_HEADER) {
                DateHeader header = (DateHeader) items.get(position);
                DateHeaderViewHolder headerHolder = (DateHeaderViewHolder) holder;
                headerHolder.tvDate.setText(String.format("%s, %s", header.getDay(), header.getDate()));
            } else {
                FetalKickEntry entry = (FetalKickEntry) items.get(position);
                FetalKickEntryViewHolder entryHolder = (FetalKickEntryViewHolder) holder;

                entryHolder.tvTime.setText(entry.getFormattedTime());
                entryHolder.tvFetalCount.setText("Fetal Count: " + entry.getFetalCount());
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

        static class FetalKickEntryViewHolder extends RecyclerView.ViewHolder {
            TextView tvTime, tvFetalCount;

            FetalKickEntryViewHolder(View itemView) {
                super(itemView);
                tvTime = itemView.findViewById(R.id.tvTime);
                tvFetalCount = itemView.findViewById(R.id.tvFetalCount);
            }
        }
    }
}