package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AiModeActivity extends AppCompatActivity {

    private RadioGroup q1, q2, q3, q4, q5;
    private Button btnScanVibe;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_mode);

        // Firebase init
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // RadioGroups
        q1 = findViewById(R.id.q1_group);
        q2 = findViewById(R.id.q2_group);
        q3 = findViewById(R.id.q3_group);
        q4 = findViewById(R.id.q4_group);
        q5 = findViewById(R.id.q5_group);

        btnScanVibe = findViewById(R.id.btn_submit_ai);

        btnScanVibe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Check all questions answered
                if (q1.getCheckedRadioButtonId() == -1 ||
                        q2.getCheckedRadioButtonId() == -1 ||
                        q3.getCheckedRadioButtonId() == -1 ||
                        q4.getCheckedRadioButtonId() == -1 ||
                        q5.getCheckedRadioButtonId() == -1) {

                    Toast.makeText(AiModeActivity.this, "Please answer all questions", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Get selected values
                int answer1 = getSelectedValue(q1);
                int answer2 = getSelectedValue(q2);
                int answer3 = getSelectedValue(q3);
                int answer4 = getSelectedValue(q4);
                int answer5 = getSelectedValue(q5);

                // Predict mood
                String predictedMood = predictMood(answer1, answer2, answer3, answer4, answer5);

                // Save to Firebase and go to ChooseActivity
                saveMoodToFirebase(predictedMood);
            }
        });
    }

    private int getSelectedValue(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedButton = findViewById(selectedId);

        // Make sure each RadioButton text is "1", "2", "3", "4", "5"
        return Integer.parseInt(selectedButton.getText().toString().trim());
    }

    private String predictMood(int q1, int q2, int q3, int q4, int q5) {
        // Example simple rule-based logic
        int total = q1 + q2 + q3 + q4 + q5;

        if (total >= 20) {
            return "STRESSED";
        } else if (total >= 15) {
            return "SAD";
        } else if (total >= 10) {
            return "BORED";
        } else {
            return "LAZY";
        }
    }

    private void saveMoodToFirebase(String mood) {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please sign in to save your progress", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> moodData = new HashMap<>();
        moodData.put("mood", mood);
        moodData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .collection("mood_history")
                .add(moodData)
                .addOnSuccessListener(documentReference -> {
                    Intent intent = new Intent(AiModeActivity.this, ChooseActivity.class);
                    intent.putExtra("selected_mood", mood);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AiModeActivity.this, "Error saving vibe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}