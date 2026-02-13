package com.example.inspireus;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ChooseActivity extends AppCompatActivity implements View.OnClickListener {

    // Declare the layouts that act as buttons
    private LinearLayout btnDrawing, btnMusic, btnWriting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure this filename matches your XML file exactly!
        setContentView(R.layout.activity_choose);

        // 1. Initialize views
        btnDrawing = findViewById(R.id.btn_drawing);
        btnMusic = findViewById(R.id.btn_music);
        btnWriting = findViewById(R.id.btn_writing);

        // 2. Set click listeners
        btnDrawing.setOnClickListener(this);
        btnMusic.setOnClickListener(this);
        btnWriting.setOnClickListener(this);

        // 3. Optional: Get the mood from the previous activity
        String mood = getIntent().getStringExtra("selected_mood");
        if (mood != null) {
            Toast.makeText(this, "Vibe received: " + mood, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View v) {
        // Using if-else for better compatibility
        int id = v.getId();

        if (id == R.id.btn_drawing) {
            handleSelection("Drawing");
        } else if (id == R.id.btn_music) {
            handleSelection("Music");
        } else if (id == R.id.btn_writing) {
            handleSelection("Writing");
        }
    }

    private void handleSelection(String activityName) {
        // Replace this Toast with an Intent to go to your specific activity
        Toast.makeText(this, "Starting " + activityName, Toast.LENGTH_SHORT).show();

        /* Example:
        Intent intent = new Intent(this, DrawingActivity.class);
        startActivity(intent);
        */
    }
}