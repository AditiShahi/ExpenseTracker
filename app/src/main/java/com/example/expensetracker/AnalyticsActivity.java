package com.example.expensetracker;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.HashMap;

public class AnalyticsActivity extends AppCompatActivity {

    PieChart pieChart;
    BarChart barChart;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);

        db = new DatabaseHelper(this);

        loadPieChart();
        loadBarChart();
    }

    private void loadPieChart() {

        HashMap<String, Float> data = db.getCategoryWiseExpense();

        ArrayList<PieEntry> entries = new ArrayList<>();

        for (String key : data.keySet()) {
            entries.add(new PieEntry(data.get(key), key));
        }

        if (entries.size() == 0) {
            entries.add(new PieEntry(1, "No Data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expenses");

        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);

        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);

        pieChart.setData(pieData);

        pieChart.setUsePercentValues(true);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.setCenterText("Category");
        pieChart.setCenterTextSize(16f);
        pieChart.getDescription().setEnabled(false);

        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void loadBarChart() {

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        Cursor cursor = db.getDailyExpenses();

        int index = 0;

        if (cursor != null && cursor.moveToFirst()) {
            do {
                float amount = cursor.getFloat(cursor.getColumnIndexOrThrow("total"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                entries.add(new BarEntry(index, amount));
                labels.add(date);

                index++;

            } while (cursor.moveToNext());
        }

        if (cursor != null) {
            cursor.close();
        }

        Log.d("BAR_CHART", "Entries count: " + entries.size());

        if (entries.size() == 0) {
            entries.add(new BarEntry(0, 0));
            labels.add("No Data");
        }

        BarDataSet dataSet = new BarDataSet(entries, "Daily Spending");
        ArrayList<Integer> colors = new ArrayList<>();

        colors.add(Color.parseColor("#FF6384")); // pink
        colors.add(Color.parseColor("#36A2EB")); // blue
        colors.add(Color.parseColor("#FFCE56")); // yellow
        colors.add(Color.parseColor("#4BC0C0")); // teal
        colors.add(Color.parseColor("#9966FF")); // purple
        colors.add(Color.parseColor("#FF9F40")); // orange

        dataSet.setColors(colors);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setLabelRotationAngle(45);

        barChart.getDescription().setEnabled(false);
        barChart.invalidate();
    }
}
