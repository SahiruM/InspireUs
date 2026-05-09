package com.example.inspireus;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class Seeder {

    private static final String CONTENT_COLLECTION = "mood_activties";

    public static void seedDefaultContent(FirebaseFirestore db) {
        seedWriting(db);
        seedDrawing(db);
        seedMusic(db);
    }

    private static void seedWriting(FirebaseFirestore db) {
        addWritingPrompt(db, "BORED", "bored_skill", "Try something new",
                "If you could instantly master any skill, what would it be?");
        addWritingPrompt(db, "BORED", "bored_place", "Explore imagination",
                "Describe a place you have never been but want to visit.");
        addWritingPrompt(db, "BORED", "bored_story", "Creative spark",
                "Write a short story that starts with: Today felt different...");

        addWritingPrompt(db, "LAZY", "lazy_day", "Take it slow",
                "What does your perfect lazy day look like?");
        addWritingPrompt(db, "LAZY", "lazy_cozy", "Comfort zone",
                "Write about something that makes you feel cozy.");
        addWritingPrompt(db, "LAZY", "lazy_relax", "No pressure",
                "List five small things that make you feel relaxed.");

        addWritingPrompt(db, "SAD", "sad_mind", "Let it out",
                "What has been on your mind lately?");
        addWritingPrompt(db, "SAD", "sad_letter", "Be honest",
                "Write a letter to yourself about how you feel.");
        addWritingPrompt(db, "SAD", "sad_understood", "Deep thoughts",
                "What do you wish someone understood about you?");

        addWritingPrompt(db, "STRESSED", "stressed_list", "Clear your mind",
                "List everything stressing you out right now.");
        addWritingPrompt(db, "STRESSED", "stressed_control", "Take control",
                "What can you control today?");
        addWritingPrompt(db, "STRESSED", "stressed_overcame", "Perspective",
                "Write about a time you overcame something difficult.");
    }

    private static void seedDrawing(FirebaseFirestore db) {
        addDrawingPrompt(db, "BORED", "bored_creature", "Invent a Character",
                "Draw a strange little character from another world.");
        addDrawingPrompt(db, "LAZY", "lazy_shapes", "Slow Shapes",
                "Fill the page with soft shapes and calm lines.");
        addDrawingPrompt(db, "SAD", "sad_weather", "Mood Weather",
                "Draw your feelings as weather: clouds, rain, sun, or wind.");
        addDrawingPrompt(db, "STRESSED", "stressed_lines", "Continuous Line Art",
                "Draw without lifting your finger until the space feels full.");
    }

    private static void seedMusic(FirebaseFirestore db) {
        addMusic(db, "BORED", "bored_discover", "Discover Something New",
                "Fresh sounds for a restless mind",
                "https://open.spotify.com/search/discover%20weekly");
        addMusic(db, "BORED", "bored_energy", "Creative Energy",
                "Upbeat tracks to wake up ideas",
                "https://open.spotify.com/search/creative%20energy");

        addMusic(db, "LAZY", "lazy_chill", "Soft Chill",
                "Easy listening for slow moments",
                "https://open.spotify.com/search/chill%20playlist");
        addMusic(db, "LAZY", "lazy_lofi", "Lo-Fi Rest",
                "Gentle beats for relaxing",
                "https://open.spotify.com/search/lofi%20chill");

        addMusic(db, "SAD", "sad_comfort", "Comfort Mix",
                "Calm songs for low moments",
                "https://open.spotify.com/search/comfort%20playlist");
        addMusic(db, "SAD", "sad_acoustic", "Acoustic Calm",
                "Warm acoustic songs",
                "https://open.spotify.com/search/acoustic%20calm");

        addMusic(db, "STRESSED", "stressed_focus", "Focus Reset",
                "Music to slow the mind",
                "https://open.spotify.com/search/focus%20calm");
        addMusic(db, "STRESSED", "stressed_breathe", "Breathe Out",
                "Relaxing tracks for pressure",
                "https://open.spotify.com/search/relaxing%20music");
    }

    private static void addWritingPrompt(FirebaseFirestore db,
                                         String mood,
                                         String documentId,
                                         String title,
                                         String prompt) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("prompt", prompt);

        setContent(db, mood, "WRITING", documentId, data);
    }

    private static void addDrawingPrompt(FirebaseFirestore db,
                                         String mood,
                                         String documentId,
                                         String title,
                                         String description) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("description", description);

        setContent(db, mood, "DRAWING", documentId, data);
    }

    private static void addMusic(FirebaseFirestore db,
                                 String mood,
                                 String documentId,
                                 String title,
                                 String subtitle,
                                 String url) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("subtitle", subtitle);
        data.put("url", url);

        setContent(db, mood, "MUSIC", documentId, data);
    }

    private static void setContent(FirebaseFirestore db,
                                   String mood,
                                   String activity,
                                   String documentId,
                                   Map<String, Object> data) {
        db.collection(CONTENT_COLLECTION)
                .document(mood)
                .collection(activity)
                .document(documentId)
                .set(data, SetOptions.merge());
    }
}
