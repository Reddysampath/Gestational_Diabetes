package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class BloodGlucoseSuccessMessage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bloodglucose_success);

        // Set listener for the back arrow
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(BloodGlucoseSuccessMessage.this, BloodglucoseEntry.class);
            startActivity(intent);
            // Navigate back (finish the current activity)
            finish();
        });

        // Set listener for the Done button (inside the success dialog layout)
        Button doneButton = findViewById(R.id.doneButton);
        doneButton.setOnClickListener(v -> {
            // Navigate to PatientHomePage activity
            Intent intent = new Intent(BloodGlucoseSuccessMessage.this, PatientHomePage.class);
            startActivity(intent);
            finish(); // Close this activity if you don't want to return on back press
        });
    }
}
