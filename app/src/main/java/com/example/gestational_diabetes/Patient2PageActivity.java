package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Patient2PageActivity extends AppCompatActivity {

    private Button btnYes, btnNo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient2_page);

        // Initialize Buttons
        btnYes = findViewById(R.id.btnYes);
        btnNo = findViewById(R.id.btnNo);

        // Yes Button Click
        // Yes Button Click
        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Patient2PageActivity.this, "You selected Yes", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Patient2PageActivity.this, DrugNameEnterActivity.class);
                startActivity(intent);
            }
        });


        // No Button Click
        // Yes Button Click
        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Patient2PageActivity.this, "You selected No", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Patient2PageActivity.this, PatientHomePage.class);
                startActivity(intent);
            }
        });

    }
}
