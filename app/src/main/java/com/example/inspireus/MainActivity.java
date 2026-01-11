package com.example.inspireus;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // This line connects the Java code to your XML layout
        setContentView(R.layout.activity_main);

        // Initialize your interactive cards
        LinearLayout rapidMode = findViewById(R.id.btn_rapid_mode);
        LinearLayout aiMode = findViewById(R.id.btn_ai_mode);

        // Set Click Listener for Rapid Mode
        rapidMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Rapid Mode Selected! ⚡", Toast.LENGTH_SHORT).show();
                // Future step: StartActivity(new Intent(MainActivity.this, RapidActivity.class));
            }
        });

        // Set Click Listener for AI Mode
        aiMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "AI Scan Starting... 🤖", Toast.LENGTH_SHORT).show();
                // Future step: StartActivity(new Intent(MainActivity.this, AIActivity.class));
            }
        });
    }
}