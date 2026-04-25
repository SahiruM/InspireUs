package com.example.inspireus;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Seeder {

    public static void seedWriting(FirebaseFirestore db) {

        // BORED
        addPrompt(db, "BORED", "Try something new",
                "If you could instantly master any skill, what would it be?");
        addPrompt(db, "BORED", "Explore imagination",
                "Describe a place you've never been but want to visit.");
        addPrompt(db, "BORED", "Creative spark",
                "Write a short story that starts with: 'Today felt different...'");

        // LAZY
        addPrompt(db, "LAZY", "Take it slow",
                "What does your perfect lazy day look like?");
        addPrompt(db, "LAZY", "Comfort zone",
                "Write about something that makes you feel cozy.");
        addPrompt(db, "LAZY", "No pressure",
                "List 5 small things that make you feel relaxed.");

        // SAD
        addPrompt(db, "SAD", "Let it out",
                "What’s been on your mind lately?");
        addPrompt(db, "SAD", "Be honest",
                "Write a letter to yourself about how you feel.");
        addPrompt(db, "SAD", "Deep thoughts",
                "What do you wish someone understood about you?");

        // STRESSED
        addPrompt(db, "STRESSED", "Clear your mind",
                "List everything stressing you out right now.");
        addPrompt(db, "STRESSED", "Take control",
                "What can you control today?");
        addPrompt(db, "STRESSED", "Perspective",
                "Write about a time you overcame something difficult.");
    }

    private static void addPrompt(FirebaseFirestore db,
                                  String mood,
                                  String title,
                                  String prompt) {

        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("prompt", prompt);

        db.collection("mood_activties")
                .document(mood)
                .collection("WRITING")
                .add(data); // 🔥 auto ID = multiple prompts
    }
}