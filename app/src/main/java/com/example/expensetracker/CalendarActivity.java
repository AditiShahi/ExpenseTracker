package com.example.expensetracker;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.TransactionAdapter;
import com.example.expensetracker.DatabaseHelper;
import com.example.expensetracker.TransactionModel;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarActivity extends AppCompatActivity {

    CalendarView calendarView;
    RecyclerView recyclerDay;
    TextView tvTotal;
    PieChart pieChart;

    DatabaseHelper dbHelper;
    List<TransactionModel> list;
    TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String today = sdf.format(new Date());

        calendarView = findViewById(R.id.calendarView);
        recyclerDay = findViewById(R.id.recyclerDay);
        tvTotal = findViewById(R.id.tvTotal);
        pieChart = findViewById(R.id.pieChart);

        dbHelper = new DatabaseHelper(this);

        list = new ArrayList<>();
        adapter = new TransactionAdapter(list);

        recyclerDay.setLayoutManager(new LinearLayoutManager(this));
        recyclerDay.setAdapter(adapter);

        loadDayData(today);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {

            String selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, (month + 1), year);

            loadDayData(selectedDate);
        });
    }

    private void loadDayData(String date) {

        list.clear();
        double total = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT type, category, amount, date FROM transactions WHERE date=? AND LOWER(type)='expense'",
                new String[]{date}
        );

        Map<String, Float> map = new HashMap<>();

        while (cursor.moveToNext()) {

            String type = cursor.getString(0);
            String category = cursor.getString(1);
            double amount = cursor.getDouble(2);
            String d = cursor.getString(3);

            total += amount;

            TransactionModel t = new TransactionModel();
            t.type = type;
            t.category = category;
            t.amount = amount;
            t.date = d;
            list.add(t);

            map.put(category, map.getOrDefault(category, 0f) + (float)amount);
        }

        cursor.close();

        tvTotal.setText("Total Expense: ₹ " + String.format("%.2f", total));

        adapter.notifyDataSetChanged();

        updatePieChart(map);
    }

    private void updatePieChart(Map<String, Float> map) {
        List<PieEntry> entries = new ArrayList<>();

        for (String key : map.keySet()) {
            entries.add(new PieEntry(map.get(key), key));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Daily Expenses");
        ArrayList<Integer> colors = new ArrayList<>();

        colors.add(Color.parseColor("#FF6384")); // pink
        colors.add(Color.parseColor("#36A2EB")); // blue
        colors.add(Color.parseColor("#FFCE56")); // yellow
        colors.add(Color.parseColor("#4CAF50")); // green
        colors.add(Color.parseColor("#9C27B0")); // purple
        colors.add(Color.parseColor("#FF9800")); // orange

        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setCenterText("Expenses");
        pieChart.animateY(1000);
        pieChart.invalidate();
    }
}
