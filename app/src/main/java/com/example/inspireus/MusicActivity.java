package com.example.inspireus;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class MusicActivity extends AppCompatActivity {

    private TextView txtTitle;
    private ImageButton btnBack;

    private LinearLayout card1, card2;
    private TextView title1, sub1;
    private TextView title2, sub2;

    private FirebaseFirestore db;
    private String mood;
    private String modeTheme;

    private String url1, url2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        // Init views
        btnBack = findViewById(R.id.btn_back);
        txtTitle = findViewById(R.id.txt_title);

        card1 = findViewById(R.id.card_playlist_1);
        card2 = findViewById(R.id.card_playlist_2);

        title1 = findViewById(R.id.txt_playlist_title_1);
        sub1 = findViewById(R.id.txt_playlist_sub_1);

        title2 = findViewById(R.id.txt_playlist_title_2);
        sub2 = findViewById(R.id.txt_playlist_sub_2);
        modeTheme = ModeTheme.fromIntent(getIntent());

        // Get mood from intent
        mood = getIntent().getStringExtra("mood");

        if (mood == null) {
            Toast.makeText(this, "Mood not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mood = mood.toUpperCase().trim();

        Log.d("MUSIC_DEBUG", "Mood: " + mood);

        if (ModeTheme.SMART.equals(modeTheme)) {
            txtTitle.setText("Music for you");
        } else {
            txtTitle.setText("Music for " + mood);
        }
        applyModeAccent();

        db = FirebaseFirestore.getInstance();

        loadMusic();

        btnBack.setOnClickListener(v -> finish());
    }

    private void applyModeAccent() {
        int accentColor = ModeTheme.accentColor(modeTheme);
        findViewById(R.id.screen_root).setBackgroundResource(ModeTheme.screenBorder(modeTheme));
        btnBack.setColorFilter(accentColor);
    }

    private void loadMusic() {

        db.collection("mood_activties")
                .document(mood)
                .collection("MUSIC")
                .get()
                .addOnSuccessListener(query -> {

                    List<DocumentSnapshot> docs = query.getDocuments();

                    Log.d("FIRESTORE", "Docs found: " + docs.size());

                    if (docs.size() == 0) {
                        Toast.makeText(this,
                                "No playlists available",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // First playlist
                    if (docs.size() >= 1) {
                        DocumentSnapshot doc1 = docs.get(0);

                        title1.setText(doc1.getString("title"));
                        sub1.setText(doc1.getString("subtitle"));
                        url1 = doc1.getString("url");

                        card1.setOnClickListener(v -> openSpotify(url1));
                    }

                    // Second playlist
                    if (docs.size() >= 2) {
                        DocumentSnapshot doc2 = docs.get(1);

                        title2.setText(doc2.getString("title"));
                        sub2.setText(doc2.getString("subtitle"));
                        url2 = doc2.getString("url");

                        card2.setOnClickListener(v -> openSpotify(url2));
                    }

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }

    private void openSpotify(String url) {

        if (url == null || url.isEmpty()) {
            Toast.makeText(this,
                    "Playlist not available",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

        // Try opening in Spotify app first
        intent.setPackage("com.spotify.music");

        try {
            startActivity(intent);
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        }
    }
}
