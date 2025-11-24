package com.example.gestational_diabetes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Database Version
    private static final int DATABASE_VERSION = 1;

    // Database Name
    private static final String DATABASE_NAME = "sampath.db";

    // Table Names
    private static final String TABLE_PATIENT_ID = "patientid";
    private static final String TABLE_DOCTOR_VIEW = "doctor_view";
    private static final String TABLE_PATIENT_REPORTS = "patient_reports";

    // Common column names
    private static final String KEY_PATIENT_ID = "patient_id";

    // PatientID table columns
    private static final String KEY_USERNAME = "username";

    // DoctorView table columns
    private static final String KEY_RISK_LEVEL = "risk_level";

    // PatientReports table columns
    private static final String KEY_SCAN_NAME = "scan_name";
    private static final String KEY_SUGGESTIONS = "suggestions";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create patientid table
        String CREATE_PATIENTID_TABLE = "CREATE TABLE " + TABLE_PATIENT_ID + "("
                + KEY_PATIENT_ID + " INTEGER PRIMARY KEY,"
                + KEY_USERNAME + " TEXT UNIQUE)";
        db.execSQL(CREATE_PATIENTID_TABLE);

        // Create doctor_view table
        String CREATE_DOCTOR_VIEW_TABLE = "CREATE TABLE " + TABLE_DOCTOR_VIEW + "("
                + KEY_PATIENT_ID + " INTEGER PRIMARY KEY,"
                + KEY_RISK_LEVEL + " TEXT)";
        db.execSQL(CREATE_DOCTOR_VIEW_TABLE);

        // Create patient_reports table
        String CREATE_PATIENT_REPORTS_TABLE = "CREATE TABLE " + TABLE_PATIENT_REPORTS + "("
                + KEY_PATIENT_ID + " INTEGER PRIMARY KEY,"
                + KEY_SCAN_NAME + " TEXT,"
                + KEY_SUGGESTIONS + " TEXT)";
        db.execSQL(CREATE_PATIENT_REPORTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENT_ID);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTOR_VIEW);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENT_REPORTS);
        onCreate(db);
    }

    public int getPatientIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENT_ID,
                new String[]{KEY_PATIENT_ID},
                KEY_USERNAME + "=?",
                new String[]{username},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int patientId = cursor.getInt(0);
            cursor.close();
            return patientId;
        }
        return -1;
    }

    public String getRiskLevel(int patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTOR_VIEW,
                new String[]{KEY_RISK_LEVEL},
                KEY_PATIENT_ID + "=?",
                new String[]{String.valueOf(patientId)},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String riskLevel = cursor.getString(0);
            cursor.close();
            return riskLevel;
        }
        return null;
    }

    public ScanDetails getScanDetails(int patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENT_REPORTS,
                new String[]{KEY_SCAN_NAME, KEY_SUGGESTIONS},
                KEY_PATIENT_ID + "=?",
                new String[]{String.valueOf(patientId)},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            ScanDetails details = new ScanDetails();
            details.setScanName(cursor.getString(0));
            details.setSuggestions(cursor.getString(1));
            cursor.close();
            return details;
        }
        return null;
    }

    public static class ScanDetails {
        private String scanName;
        private String suggestions;

        public String getScanName() {
            return scanName;
        }

        public void setScanName(String scanName) {
            this.scanName = scanName;
        }

        public String getSuggestions() {
            return suggestions;
        }

        public void setSuggestions(String suggestions) {
            this.suggestions = suggestions;
        }
    }
}