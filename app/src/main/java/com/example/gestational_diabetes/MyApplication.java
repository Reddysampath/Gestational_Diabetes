// MyApplication.java
package com.example.gestational_diabetes;

import android.app.Application;
import org.json.JSONObject;

public class MyApplication extends Application {
    private static MyApplication instance;
    private JSONObject patientProfile;
    private String patientId;
    private String username;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static MyApplication getInstance() {
        return instance;
    }

    public JSONObject getPatientProfile() {
        return patientProfile;
    }

    public void setPatientProfile(JSONObject patientProfile) {
        this.patientProfile = patientProfile;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void clearPatientData() {
        patientProfile = null;
        patientId = null;
        username = null;
    }
}