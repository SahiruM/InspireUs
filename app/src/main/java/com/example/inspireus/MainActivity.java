package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private TextView profileInitial, tvWelcomeUser;
    private androidx.cardview.widget.CardView profileCard;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db; // Add Firestore instance
    private LinearLayout btnRapidMode;
    private LinearLayout btnAiMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Seeder.seedWriting(db);
        // Initialize Views
        profileInitial = findViewById(R.id.tv_profile_initial);
        profileCard = findViewById(R.id.profile_card);
        tvWelcomeUser = findViewById(R.id.tv_welcome_user);

        // 1. Fetch Username from Firestore
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();

            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Get the username string you saved during Signup
                            String realUsername = documentSnapshot.getString("username");

                            if (realUsername != null && !realUsername.isEmpty()) {
                                // Update the Welcome Text
                                tvWelcomeUser.setText("Hey " + realUsername);

                                // Update the Circle Initial (first letter of username)
                                String initial = realUsername.substring(0, 1).toUpperCase();
                                profileInitial.setText(initial);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        tvWelcomeUser.setText("Hey there!"); // Fallback
                    });
        }
        findViewById(R.id.card_weekly_mood).setOnClickListener(v ->
                startActivity(new Intent(this, WeeklyMoodChartActivity.class)));

        findViewById(R.id.card_monthly_mood).setOnClickListener(v ->
                startActivity(new Intent(this, MonthlyMoodChartActivity.class)));

        findViewById(R.id.card_weekly_activity).setOnClickListener(v ->
                startActivity(new Intent(this, WeeklyActivityChartActivity.class)));

        findViewById(R.id.card_monthly_activity).setOnClickListener(v ->
                startActivity(new Intent(this, MonthlyActivityChartActivity.class)));

        // 2. Navigation to the blank window
        profileCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
        // Initialize the Quick Mode button
        btnRapidMode = findViewById(R.id.btn_rapid_mode);

// Navigation to QuickModeActivity
        btnRapidMode.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QuickModeActivity.class);
            startActivity(intent);
        });

        // Initialize the AI Mode button
        btnAiMode = findViewById(R.id.btn_ai_mode);

// Navigation to AiModeActivity
        btnAiMode.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AiModeActivity.class);
            startActivity(intent);
        });
    }
}