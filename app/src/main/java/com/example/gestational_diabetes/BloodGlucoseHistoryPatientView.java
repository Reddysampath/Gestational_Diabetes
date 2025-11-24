package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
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
import com.android.volley.Response;
import com.android.volley.VolleyError;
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

public class BloodGlucoseHistoryPatientView extends AppCompatActivity {

    private static final String TAG = "GlucoseHistory";
    private static final int VOLLEY_TIMEOUT = 10000;

    // Views
    private RecyclerView rvGlucoseHistory;
    private TextView tvPatientInfo, tvEmptyView;
    private ProgressBar progressBar;
    private Button bottomBackButton;
    private ImageButton homeButton, settingsButton, profileButton;

    // Data
    private GlucoseHistoryAdapter adapter;
    private List<Object> displayItems = new ArrayList<>();
    private RequestQueue requestQueue;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_glucose_patient_view);

        // Get username first
        username = getIntent().getStringExtra("Username");
        if (username == null || username.isEmpty()) {
            Toast.makeText(this, "User not identified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d(TAG, "Creating history view for: " + username);

        // Then initialize views
        initViews();
        requestQueue = Volley.newRequestQueue(this);
        setupRecyclerView();
        fetchGlucoseHistory();
    }

    private void initViews() {
        rvGlucoseHistory = findViewById(R.id.rvGlucoseHistory);
        tvPatientInfo = findViewById(R.id.tvPatientInfo);
        tvEmptyView = findViewById(R.id.tvEmptyView);
        progressBar = findViewById(R.id.progressBar);

        // Initialize the back button
        Button bottomBackButton = findViewById(R.id.bottomBackButton);
        bottomBackButton.setOnClickListener(v -> {
            Intent intent = new Intent(BloodGlucoseHistoryPatientView.this, BloodglucoseEntry.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });

        // Initialize bottom navigation buttons
        ImageButton homeButton = findViewById(R.id.home_button);
        ImageButton settingsButton = findViewById(R.id.settings_button);
        ImageButton profileButton = findViewById(R.id.profile_button);

        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientHomePage.class);
            intent.putExtra("Username", username);
            startActivity(intent);
            finish();
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientProfileActivity.class);
            intent.putExtra("Username", username);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        rvGlucoseHistory.setLayoutManager(new LinearLayoutManager(this));
        rvGlucoseHistory.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new GlucoseHistoryAdapter(displayItems);
        rvGlucoseHistory.setAdapter(adapter);
    }

    private void fetchGlucoseHistory() {
        showLoading(true);
        String url = "http://192.168.110.171/gestational_diabetes/get_glucose_by_username.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    showLoading(false);
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            JSONArray entries = jsonResponse.getJSONArray("data");
                            if (entries.length() > 0) {
                                processGlucoseEntries(entries);
                            } else {
                                showEmptyState("No glucose records found");
                            }
                        } else {
                            String errorMsg = jsonResponse.optString("message", "Failed to load data");
                            showError(errorMsg);
                        }
                    } catch (JSONException e) {
                        showError("Data format error");
                    }
                },
                error -> {
                    showLoading(false);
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

    private void processGlucoseEntries(JSONArray entries) throws JSONException {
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
                    entry.optString("measurement_time", "N/A")
            );
            allEntries.add(glucoseEntry);
        }

        // Sort by date (newest first) then by time (newest first)
        Collections.sort(allEntries, (e1, e2) -> {
            int dateCompare = e2.getDate().compareTo(e1.getDate());
            if (dateCompare != 0) return dateCompare;
            return e2.getTime().compareTo(e1.getTime());
        });

        // Group by date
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
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        rvGlucoseHistory.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        tvEmptyView.setVisibility(isLoading ? View.GONE : View.VISIBLE);
    }

    private void showEmptyState(String message) {
        tvEmptyView.setText(message);
        tvEmptyView.setVisibility(View.VISIBLE);
        rvGlucoseHistory.setVisibility(View.GONE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        showEmptyState(message);
    }

    private void checkEmptyState() {
        boolean isEmpty = displayItems.isEmpty();
        tvEmptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvGlucoseHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }

    // Data model classes
    public static class GlucoseEntry {
        private final String date, time, day, foodType, glucoseLevel;

        public GlucoseEntry(String date, String time, String day,
                            String foodType, String glucoseLevel, String measurementTime) {
            this.date = date;
            this.time = time;
            this.day = day;
            this.foodType = foodType;
            this.glucoseLevel = glucoseLevel;
        }

        public String getFormattedTime() {
            return time;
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

    // RecyclerView Adapter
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