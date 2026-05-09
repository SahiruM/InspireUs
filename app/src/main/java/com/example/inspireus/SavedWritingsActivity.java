package com.example.inspireus;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class SavedWritingsActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private LinearLayout listEntries;
    private TextView txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_writings);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        listEntries = findViewById(R.id.list_entries);
        txtEmpty = findViewById(R.id.txt_empty);

        loadEntries();
    }

    private void loadEntries() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please sign in to view saved writing", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("journal_entries")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    listEntries.removeAllViews();
                    txtEmpty.setVisibility(query.isEmpty() ? View.VISIBLE : View.GONE);

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        addEntryCard(doc);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load saved writing", Toast.LENGTH_SHORT).show()
                );
    }

    private void addEntryCard(DocumentSnapshot doc) {
        String mood = doc.getString("mood");
        String text = doc.getString("text");

        if (mood == null) mood = "MOOD";
        if (text == null) text = "";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 20, 24, 20);
        card.setBackgroundResource(R.drawable.glass_card_base);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 18);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(mood);
        title.setTextColor(android.graphics.Color.WHITE);
        title.setTextSize(17f);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        TextView preview = new TextView(this);
        preview.setText(text.length() > 90 ? text.substring(0, 90) + "..." : text);
        preview.setTextColor(android.graphics.Color.parseColor("#CCCCCC"));
        preview.setTextSize(14f);
        preview.setPadding(0, 8, 0, 0);

        card.addView(title);
        card.addView(preview);

        String finalMood = mood;
        String finalText = text;
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, WritingActivity.class);
            intent.putExtra("entry_id", doc.getId());
            intent.putExtra("saved_mood", finalMood);
            intent.putExtra("saved_text", finalText);
            startActivity(intent);
        });

        listEntries.addView(card);
    }
}
