package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class QuickModeActivity extends AppCompatActivity implements View.OnClickListener {

    private LinearLayout btnSad, btnStressed, btnBored, btnLazy;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quick_mode); // Ensure this matches your XML file name

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // 1. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Initialize UI Elements
        btnSad = findViewById(R.id.btn_sad);
        btnStressed = findViewById(R.id.btn_stressed);
        btnBored = findViewById(R.id.btn_bored);
        btnLazy = findViewById(R.id.btn_lazy);

        // 3. Set Click Listeners
        btnSad.setOnClickListener(this);
        btnStressed.setOnClickListener(this);
        btnBored.setOnClickListener(this);
        btnLazy.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String selectedMood = "";

        // Identify which mood was pressed
        int id = v.getId();
        if (id == R.id.btn_sad) {
            selectedMood = "SAD";
        } else if (id == R.id.btn_stressed) {
            selectedMood = "STRESSED";
        } else if (id == R.id.btn_bored) {
            selectedMood = "BORED";
        } else if (id == R.id.btn_lazy) {
            selectedMood = "LAZY";
        }

        if (!selectedMood.isEmpty()) {
            saveMoodToFirebase(selectedMood);
        }
    }

    private void saveMoodToFirebase(String mood) {
        // Check if user is logged in
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please sign in to save your progress", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        // Create data object for Firestore
        Map<String, Object> moodData = new HashMap<>();
        moodData.put("mood", mood);
        moodData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .collection("mood_history")
                .add(moodData)
                .addOnSuccessListener(documentReference -> {
                    // Navigate to the next screen after successful save
                    Intent intent = new Intent(QuickModeActivity.this, ChooseActivity.class);
                    intent.putExtra("selected_mood", mood);
                    intent.putExtra(ModeTheme.EXTRA_MODE_THEME, ModeTheme.QUICK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error saving vibe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
