package com.example.inspireus;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.github.mikephil.charting.components.Legend;
import java.text.SimpleDateFormat;
import com.github.mikephil.charting.components.Legend;
import java.util.*;

public class WeeklyMoodChartActivity extends AppCompatActivity {

    private HorizontalBarChart barChart;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private final String[] weekDays = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_mood_chart);

        barChart = findViewById(R.id.barChart);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadData();
    }

    private void loadData() {

        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -6);
        Date startDate = calendar.getTime();

        db.collection("users")
                .document(userId)
                .collection("mood_history")
                .whereGreaterThan("timestamp", startDate)
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> weeklyData = new HashMap<>();

                    for (String day : weekDays) {
                        weeklyData.put(day, new float[]{0f,0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {

                        String mood = doc.getString("mood");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (timestamp != null && mood != null) {

                            Calendar cal = Calendar.getInstance();
                            cal.setTime(timestamp.toDate());

                            String dayName = new SimpleDateFormat("EEE", Locale.getDefault())
                                    .format(cal.getTime());

                            float[] moodCounts = weeklyData.get(dayName);
                            if (moodCounts == null) continue;

                            switch (mood) {
                                case "SAD": moodCounts[0]++; break;
                                case "STRESSED": moodCounts[1]++; break;
                                case "BORED": moodCounts[2]++; break;
                                case "LAZY": moodCounts[3]++; break;
                            }
                        }
                    }

                    showChart(weeklyData);
                });
    }

    private void showChart(Map<String, float[]> weeklyData) {

        List<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < weekDays.length; i++) {
            entries.add(new BarEntry(i, weeklyData.get(weekDays[i])));
        }

        BarDataSet dataSet = new BarDataSet(entries, "");

        dataSet.setColors(
                Color.parseColor("#7E57C2"),  // Sad (Deep Purple - heavy/somber)
                Color.parseColor("#FFEB3B"),  // Stressed (Bright Yellow - high energy/alert)
                Color.parseColor("#42A5F5"),  // Bored (Steel Blue - flat/static)
                Color.parseColor("#66BB6A")   // Lazy (Leaf Green - relaxed/passive)
        );
        dataSet.setStackLabels(new String[]{"Sad","Stressed","Bored","Lazy"});

        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);
        // Improve legend visibility
        Legend legend = barChart.getLegend();

// legend styles
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(15f);
        legend.setFormToTextSpace(10f);
        legend.setXEntrySpace(20f);
        legend.setYEntrySpace(10f);

        legend.setTextSize(14f);
        legend.setTextColor(android.graphics.Color.WHITE);
        legend.setTypeface(Typeface.DEFAULT_BOLD);

//bar chart styles

        barChart.setData(data);

        barChart.getDescription().setEnabled(false);
        barChart.setExtraBottomOffset(40f);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setDrawGridLines(false);
        barChart.getAxisLeft().setDrawLabels(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weekDays));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(8f);   // 🔥 BIGGER TEXT
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.getLegend().setTextColor(Color.WHITE);
        barChart.getLegend().setTextSize(15f);

        barChart.getAxisLeft().setDrawAxisLine(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}