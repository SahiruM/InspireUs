package com.example.inspireus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DrawingActivity extends AppCompatActivity {

    private TextView txtMoodTitle;
    private TextView txtPromptTitle;
    private TextView txtPromptDescription;
    private TextView btnBack;
    private LinearLayout btnOpenCanvas;

    private FirebaseFirestore db;
    private String mood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawing);

        // 🔹 Initialize views
        txtMoodTitle = findViewById(R.id.txt_mood_title);
        txtPromptTitle = findViewById(R.id.txt_prompt_title);
        txtPromptDescription = findViewById(R.id.txt_prompt_description);
        btnBack = findViewById(R.id.btn_back);
        btnOpenCanvas = findViewById(R.id.btn_open_canvas);

        // 🔹 Get mood from intent
        mood = getIntent().getStringExtra("mood");

        if (mood == null) {
            Toast.makeText(this, "Mood not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔹 Set mood title dynamically
        txtMoodTitle.setText("Feeling " + mood + "?");

        // 🔹 Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // 🔹 Load drawing prompt
        loadDrawingContent();

        // 🔹 Back button
        btnBack.setOnClickListener(v -> finish());

        btnOpenCanvas.setOnClickListener(v -> {
            Intent intent = new Intent(DrawingActivity.this, CanvasActivity.class);
            startActivity(intent);
        });
    }

    private void loadDrawingContent() {

        db.collection("mood_activties")
                .document(mood)
                .collection("DRAWING")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    if (!queryDocumentSnapshots.isEmpty()) {

                        DocumentSnapshot doc =
                                queryDocumentSnapshots.getDocuments().get(0);

                        String title = doc.getString("title");
                        String description = doc.getString("description");

                        if (title != null)
                            txtPromptTitle.setText(title);

                        if (description != null)
                            txtPromptDescription.setText(description);

                    } else {
                        Toast.makeText(this,
                                "No drawing content for this mood",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }
}