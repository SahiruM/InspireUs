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

public class SigninActivity extends AppCompatActivity {

    private EditText emailField, passwordField;
    private Button btnSignIn;
    private TextView tvRegisterLink;
    private RelativeLayout loadingOverlay;
    private FirebaseAuth mAuth;


    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(SigninActivity.this, MainActivity.class));
            finish();
        }
    }
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI Elements
        // Note: Using your XML IDs.
        // If your XML says ID 'username', we use that for the email login.
        emailField = findViewById(R.id.username);
        passwordField = findViewById(R.id.password);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvRegisterLink = findViewById(R.id.tvLoginLink);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        // Sign In Button Click
        btnSignIn.setOnClickListener(v -> loginUser());

        // Redirect to Register Screen if they don't have an account
        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(SigninActivity.this, SignupActivity.class));
        });
    }

    private void loginUser() {
        String email = emailField.getText().toString().trim();
        String pass = passwordField.getText().toString().trim();

        // 1. Basic Validation
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Show Loading Overlay
        showLoading(true);

        // 3. Firebase Sign In
        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    showLoading(false);
                    Toast.makeText(SigninActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                    // Go to MainActivity / Home
                    Intent intent = new Intent(SigninActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish(); // Close login so user can't go back
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(SigninActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            loadingOverlay.setVisibility(View.VISIBLE);
            btnSignIn.setEnabled(false);
        } else {
            loadingOverlay.setVisibility(View.GONE);
            btnSignIn.setEnabled(true);
        }
    }
}