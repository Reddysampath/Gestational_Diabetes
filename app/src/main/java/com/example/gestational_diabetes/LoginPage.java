package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LoginPage extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_page);

        // Doctor Login Button
        Button doctorLoginButton = findViewById(R.id.doctorLoginButton);
        doctorLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginPage.this, DoctorLoginActivity.class);
                startActivity(intent);
            }
        });

        // Patient Login Button
        Button patientLoginButton = findViewById(R.id.patientLoginButton);
        patientLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginPage.this, PatientLoginActivity.class);
                startActivity(intent);
            }
        });
    }
}
