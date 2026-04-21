package com.example.inspireus;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private HorizontalBarChart chartWeeklyMood, chartMonthlyMood, chartWeeklyActivity, chartMonthlyActivity;

    private Spinner spinnerWeeklyMoodMonth, spinnerWeeklyMoodWeek;
    private Spinner spinnerMonthlyMoodMonth;
    private Spinner spinnerWeeklyActivityMonth, spinnerWeeklyActivityWeek;
    private Spinner spinnerMonthlyActivityMonth;

    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private final String[] weeks = {
            "1st Week", "2nd Week", "3rd Week", "4th Week"
    };

    private final String[] weekDays = {
            "Mon","Tue","Wed","Thu","Fri","Sat","Sun"
    };

    private final String[] moodWeeks = {
            "1st Week","2nd Week","3rd Week","4th Week"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        chartWeeklyMood = findViewById(R.id.chart_weekly_mood);
        chartMonthlyMood = findViewById(R.id.chart_monthly_mood);
        chartWeeklyActivity = findViewById(R.id.chart_weekly_activity);
        chartMonthlyActivity = findViewById(R.id.chart_monthly_activity);

        spinnerWeeklyMoodMonth = findViewById(R.id.spinner_weekly_mood_month);
        spinnerWeeklyMoodWeek = findViewById(R.id.spinner_weekly_mood_week);
        spinnerMonthlyMoodMonth = findViewById(R.id.spinner_monthly_mood_month);
        spinnerWeeklyActivityMonth = findViewById(R.id.spinner_weekly_activity_month);
        spinnerWeeklyActivityWeek = findViewById(R.id.spinner_weekly_activity_week);
        spinnerMonthlyActivityMonth = findViewById(R.id.spinner_monthly_activity_month);

        setupSpinners();
        setCurrentMonthSelections();
        setupListeners();

        loadWeeklyMoodChart();
        loadMonthlyMoodChart();
        loadWeeklyActivityChart();
        loadMonthlyActivityChart();
    }

    private void setupSpinners() {
        // Use R.layout.spinner_item (the custom one we created) instead of simple_spinner_item
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, R.layout.spinner_item, months);
        // Use simple_spinner_dropdown_item (this usually adapts to the theme automatically)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        ArrayAdapter<String> weekAdapter = new ArrayAdapter<>(
                this, R.layout.spinner_item, weeks);
        weekAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerWeeklyMoodMonth.setAdapter(monthAdapter);
        spinnerMonthlyMoodMonth.setAdapter(monthAdapter);
        spinnerWeeklyActivityMonth.setAdapter(monthAdapter);
        spinnerMonthlyActivityMonth.setAdapter(monthAdapter);

        spinnerWeeklyMoodWeek.setAdapter(weekAdapter);
        spinnerWeeklyActivityWeek.setAdapter(weekAdapter);
    }

    private void setCurrentMonthSelections() {
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        spinnerWeeklyMoodMonth.setSelection(currentMonth);
        spinnerMonthlyMoodMonth.setSelection(currentMonth);
        spinnerWeeklyActivityMonth.setSelection(currentMonth);
        spinnerMonthlyActivityMonth.setSelection(currentMonth);
    }

    private void setupListeners() {
        spinnerWeeklyMoodMonth.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadWeeklyMoodChart));
        spinnerWeeklyMoodWeek.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadWeeklyMoodChart));

        spinnerMonthlyMoodMonth.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadMonthlyMoodChart));

        spinnerWeeklyActivityMonth.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadWeeklyActivityChart));
        spinnerWeeklyActivityWeek.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadWeeklyActivityChart));

        spinnerMonthlyActivityMonth.setOnItemSelectedListener(new SimpleItemSelectedListener(this::loadMonthlyActivityChart));
    }

    private void loadWeeklyMoodChart() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        int selectedMonth = spinnerWeeklyMoodMonth.getSelectedItemPosition();
        int selectedWeek = spinnerWeeklyMoodWeek.getSelectedItemPosition();

        Date[] range = getMonthRange(selectedMonth);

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

                        if (mood == null || timestamp == null) continue;

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(timestamp.toDate());

                        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);
                        int weekIndex = getWeekIndex(dayOfMonth);

                        if (weekIndex != selectedWeek) continue;

                        String dayName = new SimpleDateFormat("EEE", Locale.getDefault()).format(cal.getTime());
                        float[] moodCounts = weeklyData.get(dayName);
                        if (moodCounts == null) continue;

                        switch (mood) {
                            case "SAD": moodCounts[0]++; break;
                            case "STRESSED": moodCounts[1]++; break;
                            case "BORED": moodCounts[2]++; break;
                            case "LAZY": moodCounts[3]++; break;
                        }
                    }

                    ArrayList<BarEntry> entries = new ArrayList<>();
                    for (int i = 0; i < weekDays.length; i++) {
                        entries.add(new BarEntry(i, weeklyData.get(weekDays[i])));
                    }

                    BarDataSet dataSet = new BarDataSet(entries, "");
                    dataSet.setColors(
                            Color.parseColor("#7E57C2"),
                            Color.parseColor("#FFEB3B"),
                            Color.parseColor("#42A5F5"),
                            Color.parseColor("#66BB6A")
                    );
                    dataSet.setStackLabels(new String[]{"Sad","Stressed","Bored","Lazy"});
                    dataSet.setDrawValues(false);

                    renderChart(chartWeeklyMood, dataSet, weekDays, 8f);
                });
    }

    private void loadMonthlyMoodChart() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        int selectedMonth = spinnerMonthlyMoodMonth.getSelectedItemPosition();

        Date[] range = getMonthRange(selectedMonth);

        db.collection("users")
                .document(userId)
                .collection("mood_history")
                .whereGreaterThanOrEqualTo("timestamp", range[0])
                .whereLessThan("timestamp", range[1])
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> monthlyData = new HashMap<>();
                    for (String week : moodWeeks) {
                        monthlyData.put(week, new float[]{0f,0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {
                        String mood = doc.getString("mood");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (mood == null || timestamp == null) continue;

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(timestamp.toDate());

                        int day = cal.get(Calendar.DAY_OF_MONTH);
                        String weekName = moodWeeks[getWeekIndex(day)];

                        float[] moodCounts = monthlyData.get(weekName);
                        if (moodCounts == null) continue;

                        switch (mood) {
                            case "SAD": moodCounts[0]++; break;
                            case "STRESSED": moodCounts[1]++; break;
                            case "BORED": moodCounts[2]++; break;
                            case "LAZY": moodCounts[3]++; break;
                        }
                    }

                    ArrayList<BarEntry> entries = new ArrayList<>();
                    for (int i = 0; i < moodWeeks.length; i++) {
                        entries.add(new BarEntry(i, monthlyData.get(moodWeeks[i])));
                    }

                    BarDataSet dataSet = new BarDataSet(entries, "");
                    dataSet.setColors(
                            Color.parseColor("#7E57C2"),
                            Color.parseColor("#FFEB3B"),
                            Color.parseColor("#42A5F5"),
                            Color.parseColor("#66BB6A")
                    );
                    dataSet.setStackLabels(new String[]{"Sad","Stressed","Bored","Lazy"});
                    dataSet.setDrawValues(false);

                    renderChart(chartMonthlyMood, dataSet, moodWeeks, 10f);
                });
    }

    private void loadWeeklyActivityChart() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        int selectedMonth = spinnerWeeklyActivityMonth.getSelectedItemPosition();
        int selectedWeek = spinnerWeeklyActivityWeek.getSelectedItemPosition();

        Date[] range = getMonthRange(selectedMonth);

        db.collection("users")
                .document(userId)
                .collection("activity_history")
                .whereGreaterThanOrEqualTo("timestamp", range[0])
                .whereLessThan("timestamp", range[1])
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> weeklyData = new HashMap<>();
                    for (String day : weekDays) {
                        weeklyData.put(day, new float[]{0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {
                        String activity = doc.getString("activity");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (activity == null || timestamp == null) continue;

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(timestamp.toDate());

                        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);
                        int weekIndex = getWeekIndex(dayOfMonth);

                        if (weekIndex != selectedWeek) continue;

                        String dayName = new SimpleDateFormat("EEE", Locale.getDefault()).format(cal.getTime());
                        float[] counts = weeklyData.get(dayName);
                        if (counts == null) continue;

                        switch (activity) {
                            case "DRAWING": counts[0]++; break;
                            case "MUSIC": counts[1]++; break;
                            case "WRITING": counts[2]++; break;
                        }
                    }

                    ArrayList<BarEntry> entries = new ArrayList<>();
                    for (int i = 0; i < weekDays.length; i++) {
                        entries.add(new BarEntry(i, weeklyData.get(weekDays[i])));
                    }

                    BarDataSet dataSet = new BarDataSet(entries, "");
                    dataSet.setColors(
                            Color.parseColor("#FF6B6B"),
                            Color.parseColor("#42A5F5"),
                            Color.parseColor("#66BB6A")
                    );
                    dataSet.setStackLabels(new String[]{"Drawing","Music","Writing"});
                    dataSet.setDrawValues(false);

                    renderChart(chartWeeklyActivity, dataSet, weekDays, 8f);
                });
    }

    private void loadMonthlyActivityChart() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        int selectedMonth = spinnerMonthlyActivityMonth.getSelectedItemPosition();

        Date[] range = getMonthRange(selectedMonth);

        db.collection("users")
                .document(userId)
                .collection("activity_history")
                .whereGreaterThanOrEqualTo("timestamp", range[0])
                .whereLessThan("timestamp", range[1])
                .get()
                .addOnSuccessListener(snap -> {

                    Map<String, float[]> monthlyData = new HashMap<>();
                    for (String week : moodWeeks) {
                        monthlyData.put(week, new float[]{0f,0f,0f});
                    }

                    for (DocumentSnapshot doc : snap) {
                        String activity = doc.getString("activity");
                        Timestamp timestamp = doc.getTimestamp("timestamp");

                        if (activity == null || timestamp == null) continue;

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(timestamp.toDate());

                        int day = cal.get(Calendar.DAY_OF_MONTH);
                        String weekName = moodWeeks[getWeekIndex(day)];

                        float[] counts = monthlyData.get(weekName);
                        if (counts == null) continue;

                        switch (activity) {
                            case "DRAWING": counts[0]++; break;
                            case "MUSIC": counts[1]++; break;
                            case "WRITING": counts[2]++; break;
                        }
                    }

                    ArrayList<BarEntry> entries = new ArrayList<>();
                    for (int i = 0; i < moodWeeks.length; i++) {
                        entries.add(new BarEntry(i, monthlyData.get(moodWeeks[i])));
                    }

                    BarDataSet dataSet = new BarDataSet(entries, "");
                    dataSet.setColors(
                            Color.parseColor("#FF6B6B"),
                            Color.parseColor("#42A5F5"),
                            Color.parseColor("#66BB6A")
                    );
                    dataSet.setStackLabels(new String[]{"Drawing","Music","Writing"});
                    dataSet.setDrawValues(false);

                    renderChart(chartMonthlyActivity, dataSet, moodWeeks, 10f);
                });
    }

    private int getWeekIndex(int day) {
        if (day <= 7) return 0;
        if (day <= 14) return 1;
        if (day <= 21) return 2;
        return 3;
    }

    private Date[] getMonthRange(int month) {
        Calendar startCal = Calendar.getInstance();
        startCal.set(Calendar.YEAR, Calendar.getInstance().get(Calendar.YEAR));
        startCal.set(Calendar.MONTH, month);
        startCal.set(Calendar.DAY_OF_MONTH, 1);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);

        Calendar endCal = (Calendar) startCal.clone();
        endCal.add(Calendar.MONTH, 1);

        return new Date[]{startCal.getTime(), endCal.getTime()};
    }

    private void renderChart(HorizontalBarChart barChart, BarDataSet dataSet, String[] labels, float xTextSize) {
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);

        Legend legend = barChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(15f);
        legend.setFormToTextSpace(5f);
        legend.setXEntrySpace(8f);
        legend.setYEntrySpace(10f);
        legend.setTextSize(14f);
        legend.setTextColor(Color.WHITE);
        legend.setTypeface(Typeface.DEFAULT_BOLD);

        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.setExtraBottomOffset(40f);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setDrawGridLines(false);
        barChart.getAxisLeft().setDrawLabels(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.setDoubleTapToZoomEnabled(false);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(xTextSize);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.getAxisLeft().setDrawAxisLine(false);
        barChart.animateY(800);
        barChart.invalidate();
    }
}