package com.example.inspireus;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {



        EditText username, email, password, confirmPass;
        Button btnSignUp;
        TextView tvLoginLink;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);


            setContentView(R.layout.activity_signup);


            username = findViewById(R.id.username);
            email = findViewById(R.id.email);
            password = findViewById(R.id.password);
            confirmPass = findViewById(R.id.confirmPass);
            btnSignUp = findViewById(R.id.btnSignUp);
            tvLoginLink = findViewById(R.id.tvLoginLink);
        }
    }
