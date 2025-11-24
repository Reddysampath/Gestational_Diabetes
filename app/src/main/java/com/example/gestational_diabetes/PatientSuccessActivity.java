package com.example.gestational_diabetes;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class PatientSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patientsuccess);

        Button showDialogButton = findViewById(R.id.showDialogButton);
        showDialogButton.setOnClickListener(v -> showSuccessDialog());
    }

    private void showSuccessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.success_dialog);
        dialog.setCancelable(true);

        Button btnDone = dialog.findViewById(R.id.btnDone);
        btnDone.setOnClickListener(v -> {
            Log.d("FetalKickCountEntry", "Done button clicked");
            dialog.dismiss(); // Close the dialog
            // Start PatientHomePage activity
            Intent intent = new Intent(PatientSuccessActivity.this, PatientHomePage.class);
            startActivity(intent);
            finish(); // Optionally finish this activity if you don't want to return here on back press
        });

        dialog.show();
    }
}
