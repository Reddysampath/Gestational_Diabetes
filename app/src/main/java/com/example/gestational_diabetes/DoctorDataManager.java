package com.example.gestational_diabetes;

import org.json.JSONObject;

public class DoctorDataManager {
    private static DoctorDataManager instance;
    private JSONObject doctorData;

    // Private constructor to prevent instantiation
    private DoctorDataManager() {}

    // Singleton instance getter
    public static synchronized DoctorDataManager getInstance() {
        if (instance == null) {
            instance = new DoctorDataManager();
        }
        return instance;
    }

    // Set doctor data
    public void setDoctorData(JSONObject data) {
        this.doctorData = data;
    }

    // Get doctor data
    public JSONObject getDoctorData() {
        return doctorData;
    }

    // Clear data (optional, e.g., on logout)
    public void clearData() {
        doctorData = null;
    }
}