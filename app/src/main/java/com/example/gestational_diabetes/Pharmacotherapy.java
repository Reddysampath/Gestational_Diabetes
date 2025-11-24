package com.example.gestational_diabetes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Pharmacotherapy extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacotherapy);

        // Handle Bottom Navigation


        // Forward button click event
        ImageView forwardButton = findViewById(R.id.arrow_icon);
        forwardButton.setOnClickListener(view -> {
            Intent intent = new Intent(Pharmacotherapy.this, TherapyActivity.class);
            startActivity(intent);
        });
    }
}
