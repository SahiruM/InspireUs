package com.example.inspireus;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SadMusicActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sad_music);

        LinearLayout cardSad = findViewById(R.id.card_playlist_mood_sad);
        LinearLayout cardNostalgia = findViewById(R.id.card_playlist_nostalgia);
        LinearLayout cardChill = findViewById(R.id.card_playlist_chill_vibes);


        cardSad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl("https://open.spotify.com/playlist/1IVjTvg9jO3VYlrmXPbSTL");
            }
        });

        cardNostalgia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl("https://open.spotify.com/playlist/2lkpCgEkXtBLWkJcAVM6Wa");
            }
        });

        cardChill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl("https://open.spotify.com/playlist/3v5QWUnH0qRrG1ZPHdSCSh");
            }
        });
    }


    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }
}