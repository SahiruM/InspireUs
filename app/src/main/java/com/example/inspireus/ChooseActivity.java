package com.example.inspireus;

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

public class ChooseActivity extends AppCompatActivity implements View.OnClickListener {

    private LinearLayout btnDrawing, btnMusic, btnWriting;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose); // match your XML file name

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnDrawing = findViewById(R.id.btn_drawing);
        btnMusic = findViewById(R.id.btn_music);
        btnWriting = findViewById(R.id.btn_writing);

        btnDrawing.setOnClickListener(this);
        btnMusic.setOnClickListener(this);
        btnWriting.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {

        String selectedActivity = "";

        int id = v.getId();
        if (id == R.id.btn_drawing) {
            selectedActivity = "DRAWING";
        } else if (id == R.id.btn_music) {
            selectedActivity = "MUSIC";
        } else if (id == R.id.btn_writing) {
            selectedActivity = "WRITING";
        }

        if (!selectedActivity.isEmpty()) {
            saveActivityToFirebase(selectedActivity);
        }
    }

    private void saveActivityToFirebase(String activity) {

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> activityData = new HashMap<>();
        activityData.put("activity", activity);
        activityData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .collection("activity_history")
                .add(activityData)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "Flow saved 🔥", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}