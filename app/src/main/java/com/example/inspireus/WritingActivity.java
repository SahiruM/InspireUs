package com.example.inspireus;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WritingActivity extends AppCompatActivity {

    private TextView btnBack, txtTitle, txtPromptTitle, txtPrompt;
    private EditText edtWriting;
    private LinearLayout btnSave;

    private FirebaseFirestore db;
    private String mood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_writing);

        // 🔹 Init views
        btnBack = findViewById(R.id.btn_back);
        txtTitle = findViewById(R.id.txt_title);
        txtPromptTitle = findViewById(R.id.txt_prompt_title);
        txtPrompt = findViewById(R.id.txt_prompt);
        edtWriting = findViewById(R.id.edt_writing);
        btnSave = findViewById(R.id.btn_save);

        db = FirebaseFirestore.getInstance();

        // 🔹 Get mood
        mood = getIntent().getStringExtra("mood");

        if (mood == null) {
            Toast.makeText(this, "Mood not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mood = mood.toUpperCase().trim();
        txtTitle.setText("Writing for " + mood);

        loadRandomPrompt();

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveEntry());
    }

    private void loadRandomPrompt() {

        db.collection("mood_activties")
                .document(mood)
                .collection("WRITING")
                .get()
                .addOnSuccessListener(query -> {

                    List<DocumentSnapshot> docs = query.getDocuments();

                    if (docs.size() == 0) {
                        txtPrompt.setText("Write anything that's on your mind.");
                        return;
                    }

                    // 🔥 Random prompt
                    int randomIndex = new Random().nextInt(docs.size());
                    DocumentSnapshot doc = docs.get(randomIndex);

                    String title = doc.getString("title");
                    String prompt = doc.getString("prompt");

                    if (title != null)
                        txtPromptTitle.setText(title);

                    if (prompt != null)
                        txtPrompt.setText(prompt);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load prompt",
                                Toast.LENGTH_SHORT).show()
                );
    }

    private void saveEntry() {

        String text = edtWriting.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this,
                    "Write something first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> entry = new HashMap<>();
        entry.put("mood", mood);
        entry.put("text", text);
        entry.put("timestamp", System.currentTimeMillis());

        db.collection("journal_entries")
                .add(entry)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    edtWriting.setText("");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error saving entry",
                                Toast.LENGTH_SHORT).show()
                );
    }
}