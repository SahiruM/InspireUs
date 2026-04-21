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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_chart);

        barChart = findViewById(R.id.barChart);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadData();
    }

    private void loadData() {

        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -29);
        Date startDate = calendar.getTime();

        db.collection("users")
                .document(userId)
                .collection("activity_history")
                .whereGreaterThan("timestamp", startDate)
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

        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setDrawLabels(false);
        barChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weeks));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(10f);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}