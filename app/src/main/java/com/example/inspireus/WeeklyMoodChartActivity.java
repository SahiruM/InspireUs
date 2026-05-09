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

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        barChart = findViewById(R.id.barChart);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadData();
    }

    private void loadData() {

        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        Date[] range = getCurrentWeekRange();

        db.collection("users")
                .document(userId)
                .collection("mood_history")
                .whereGreaterThanOrEqualTo("timestamp", range[0])
                .whereLessThan("timestamp", range[1])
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

                            float[] moodCounts = weeklyData.get(weekDays[getMondayFirstDayIndex(cal)]);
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

    private Date[] getCurrentWeekRange() {
        Calendar startCal = Calendar.getInstance();
        startCal.setFirstDayOfWeek(Calendar.MONDAY);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);

        int dayOffset = (startCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7;
        startCal.add(Calendar.DAY_OF_MONTH, -dayOffset);

        Calendar endCal = (Calendar) startCal.clone();
        endCal.add(Calendar.DAY_OF_MONTH, 7);

        return new Date[]{startCal.getTime(), endCal.getTime()};
    }

    private int getMondayFirstDayIndex(Calendar calendar) {
        return (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7;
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
        xAxis.setTextSize(8f);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.getLegend().setTextColor(Color.WHITE);
        barChart.getLegend().setTextSize(15f);

        barChart.getAxisLeft().setDrawAxisLine(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}
