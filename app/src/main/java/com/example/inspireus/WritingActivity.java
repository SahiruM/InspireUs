package com.example.inspireus;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WritingActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView txtTitle, txtPromptTitle, txtPrompt;
    private EditText edtWriting;
    private LinearLayout btnSave;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String mood;
    private String entryId;
    private String modeTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_writing);

        // Init views
        btnBack = findViewById(R.id.btn_back);
        txtTitle = findViewById(R.id.txt_title);
        txtPromptTitle = findViewById(R.id.txt_prompt_title);
        txtPrompt = findViewById(R.id.txt_prompt);
        edtWriting = findViewById(R.id.edt_writing);
        btnSave = findViewById(R.id.btn_save);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        entryId = getIntent().getStringExtra("entry_id");
        modeTheme = ModeTheme.fromIntent(getIntent());

        // Get mood
        mood = getIntent().getStringExtra("mood");
        if (mood == null) {
            mood = getIntent().getStringExtra("saved_mood");
        }

        if (mood == null) {
            Toast.makeText(this, "Mood not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mood = mood.toUpperCase().trim();
        if (ModeTheme.SMART.equals(modeTheme)) {
            txtTitle.setText("Writing Space");
        } else {
            txtTitle.setText("Writing for " + mood);
        }
        applyModeAccent();

        String savedText = getIntent().getStringExtra("saved_text");
        if (entryId != null && savedText != null) {
            txtPromptTitle.setText("Saved Entry");
            txtPrompt.setText("Continue your previous writing.");
            edtWriting.setText(savedText);
            edtWriting.setSelection(edtWriting.getText().length());
        } else {
            loadRandomPrompt();
        }

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveEntry());
    }

    private void applyModeAccent() {
        int accentColor = ModeTheme.accentColor(modeTheme);
        findViewById(R.id.screen_root).setBackgroundResource(ModeTheme.screenBorder(modeTheme));
        btnBack.setColorFilter(accentColor);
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

                    // Random prompt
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

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Please sign in to save your writing",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> entry = new HashMap<>();
        entry.put("mood", mood);
        entry.put("text", text);
        entry.put("timestamp", FieldValue.serverTimestamp());

        if (entryId == null) {
            db.collection("users")
                    .document(userId)
                    .collection("journal_entries")
                    .add(entry)
                    .addOnSuccessListener(doc -> {
                        entryId = doc.getId();
                        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Error saving entry",
                                    Toast.LENGTH_SHORT).show()
                    );
        } else {
            db.collection("users")
                    .document(userId)
                    .collection("journal_entries")
                    .document(entryId)
                    .set(entry)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Error updating entry",
                                    Toast.LENGTH_SHORT).show()
                    );
        }
    }
}
