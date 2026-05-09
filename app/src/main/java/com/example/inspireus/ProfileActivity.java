package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView tvUsername, tvInitial;
    private LinearLayout btnLogout, btnViewStats, btnAboutUs, btnSavedWriting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        tvUsername = findViewById(R.id.tv_full_username);
        tvInitial = findViewById(R.id.profile_initial_large);
        btnLogout = findViewById(R.id.btn_logout);
        btnViewStats = findViewById(R.id.btn_view_stats);
        btnAboutUs = findViewById(R.id.btn_about_us);
        btnSavedWriting = findViewById(R.id.btn_saved_writing);

        btnViewStats.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, StatsActivity.class);
            startActivity(intent);
        });

        btnSavedWriting.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SavedWritingsActivity.class);
            startActivity(intent);
        });

        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();

            db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    String name = doc.getString("username");

                    if (name != null && !name.isEmpty()) {
                        tvUsername.setText(name);
                        tvInitial.setText(name.substring(0, 1).toUpperCase());
                    }
                }
            });
        }

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, SigninActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
