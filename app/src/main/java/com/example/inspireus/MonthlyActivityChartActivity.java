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

import java.util.*;

public class MonthlyActivityChartActivity extends AppCompatActivity {

    private HorizontalBarChart barChart;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private final String[] weeks = {
            "1st Week",
            "2nd Week",
            "3rd Week",
            "4th Week"
    };
    private final String[] weekLabels = {
            "Days 1-7",
            "Days 8-14",
            "Days 15-21",
            "Days 22+"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_chart);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        barChart = findViewById(R.id.barChart);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadData();
    }

    private void loadData() {

        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        Date[] range = getCurrentMonthRange();

        db.collection("users")
                .document(userId)
                .collection("activity_history")
                .whereGreaterThanOrEqualTo("timestamp", range[0])
                .whereLessThan("timestamp", range[1])
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> monthlyData = new HashMap<>();

                    for (String week : weeks) {
                        monthlyData.put(week, new float[]{0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {

                        String activity = doc.getString("activity");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (timestamp != null && activity != null) {

                            Calendar cal = Calendar.getInstance();
                            cal.setTime(timestamp.toDate());

                            int day = cal.get(Calendar.DAY_OF_MONTH);

                            String weekName;

                            if (day <= 7) weekName = "1st Week";
                            else if (day <= 14) weekName = "2nd Week";
                            else if (day <= 21) weekName = "3rd Week";
                            else weekName = "4th Week";

                            float[] counts = monthlyData.get(weekName);
                            if (counts == null) continue;

                            switch (activity) {
                                case "DRAWING": counts[0]++; break;
                                case "MUSIC": counts[1]++; break;
                                case "WRITING": counts[2]++; break;
                            }
                        }
                    }

                    showChart(monthlyData);
                });
    }

    private Date[] getCurrentMonthRange() {
        Calendar startCal = Calendar.getInstance();
        startCal.set(Calendar.DAY_OF_MONTH, 1);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);

        Calendar endCal = (Calendar) startCal.clone();
        endCal.add(Calendar.MONTH, 1);

        return new Date[]{startCal.getTime(), endCal.getTime()};
    }

    private void showChart(Map<String, float[]> monthlyData) {

        List<BarEntry> entries = new ArrayList<>();

        for (int i = 0; i < weeks.length; i++) {
            entries.add(new BarEntry(i, monthlyData.get(weeks[i])));
        }

        BarDataSet dataSet = new BarDataSet(entries, "");

        dataSet.setColors(
                Color.parseColor("#FF6B6B"),
                Color.parseColor("#42A5F5"),
                Color.parseColor("#66BB6A")
        );

        dataSet.setStackLabels(new String[]{
                "Drawing",
                "Music",
                "Writing"
        });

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
        barChart.setExtraLeftOffset(36f);
        barChart.setExtraRightOffset(12f);
        barChart.setMinOffset(12f);
        barChart.setFitBars(true);

        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setDrawLabels(false);
        barChart.getAxisLeft().setDrawAxisLine(false);
        barChart.setDoubleTapToZoomEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setScaleEnabled(false);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weekLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(11f);
        xAxis.setTypeface(Typeface.DEFAULT_BOLD);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(weekLabels.length);
        xAxis.setAvoidFirstLastClipping(false);
        xAxis.setDrawGridLines(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}
