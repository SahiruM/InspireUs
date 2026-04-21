package com.example.inspireus;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class WeeklyActivityChartActivity extends AppCompatActivity {

    private HorizontalBarChart barChart;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private final String[] weekDays = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_chart);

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
                .collection("activity_history")
                .whereGreaterThan("timestamp", startDate)
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> weeklyData = new HashMap<>();

                    for (String day : weekDays) {
                        weeklyData.put(day, new float[]{0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {

                        String activity = doc.getString("activity");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (timestamp != null && activity != null) {

                            Calendar cal = Calendar.getInstance();
                            cal.setTime(timestamp.toDate());

                            String dayName = new SimpleDateFormat("EEE", Locale.getDefault())
                                    .format(cal.getTime());

                            float[] counts = weeklyData.get(dayName);
                            if (counts == null) continue;

                            switch (activity) {
                                case "DRAWING": counts[0]++; break;
                                case "MUSIC": counts[1]++; break;
                                case "WRITING": counts[2]++; break;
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
                Color.parseColor("#FF6B6B"), // Drawing
                Color.parseColor("#42A5F5"), // Music
                Color.parseColor("#66BB6A")  // Writing
        );

        dataSet.setStackLabels(new String[]{"Drawing","Music","Writing"});
        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);

        Legend legend = barChart.getLegend();

        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);

        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(15f);
        legend.setTextSize(14f);
        legend.setTextColor(Color.WHITE);
        legend.setTypeface(Typeface.DEFAULT_BOLD);

        barChart.setData(data);

        barChart.getDescription().setEnabled(false);
        barChart.setExtraBottomOffset(40f);
        barChart.setDoubleTapToZoomEnabled(false);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setDrawLabels(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weekDays));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(8f);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}