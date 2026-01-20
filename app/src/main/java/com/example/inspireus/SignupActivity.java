package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    private EditText username, email, password, confirmPass;
    private Button btnSignUp;
    private RelativeLayout loadingOverlay;
    private TextView tvLoginLink; //
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize UI
        username = findViewById(R.id.username);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPass = findViewById(R.id.confirmPass);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLoginLink = findViewById(R.id.tvLoginLink);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSignUp.setOnClickListener(v -> registerUser());
        // GO TO LOGIN ACTION
        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, SigninActivity.class);
            startActivity(intent);
            // We don't finish() here so they can come back to signup if they want
        });
    }

    private void registerUser() {
        String user = username.getText().toString().trim();
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString().trim();
        String confirm = confirmPass.getText().toString().trim();

        // 1. Validation
        if (user.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Start Loading State
        showLoading(true);

        // 3. Create Firebase User
        mAuth.createUserWithEmailAndPassword(mail, pass)
                .addOnSuccessListener(authResult -> {
                    String uid = mAuth.getCurrentUser().getUid();

                    // Prepare Firestore Data
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("username", user);
                    userMap.put("email", mail);
                    userMap.put("uid", uid);
                    userMap.put("createdAt", FieldValue.serverTimestamp());

                    // Save to Firestore
                    db.collection("users").document(uid)
                            .set(userMap)
                            .addOnSuccessListener(unused -> {
                                showLoading(false);
                                Toast.makeText(this, "Welcome to InspireUs!", Toast.LENGTH_SHORT).show();

                                // Redirect to SigninActivity
                                Intent intent = new Intent(SignupActivity.this, SigninActivity.class);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                Toast.makeText(this, "Database Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Auth Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Toggles the loading overlay and button state
     */
    private void showLoading(boolean isLoading) {
        if (isLoading) {
            loadingOverlay.setVisibility(View.VISIBLE);
            btnSignUp.setEnabled(false);
        } else {
            loadingOverlay.setVisibility(View.GONE);
            btnSignUp.setEnabled(true);
        }
    }
}