package com.example.expensetracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView tvBalance, tvIncome, tvExpense, tvBudget;
    ProgressBar progressBar;
    FloatingActionButton btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBalance = findViewById(R.id.tvBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        tvBudget = findViewById(R.id.tvBudget);
        progressBar = findViewById(R.id.progressBar);
        btnAdd = findViewById(R.id.fabAdd);

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddTransactionActivity.class));
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        nav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.settings) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                return true;
            }

            if (itemId == R.id.analytics) {
                startActivity(new Intent(MainActivity.this, AnalyticsActivity.class));
                return true;
            } else if (itemId == R.id.calendar) {
                startActivity(new Intent(MainActivity.this, CalendarActivity.class));
                return true;
            } else if (itemId == R.id.history) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                return true;
            } else if (itemId == R.id.home) {
                return true;
            }
            return false;

        });
    }

    private void checkBudgetAlert(double expense, int budget) {
        if (budget == 0) return;

        int percent = (int) ((expense * 100) / budget);

        if (percent >= 100) {
            Toast.makeText(this, "❌ Budget exceeded!", Toast.LENGTH_LONG).show();
        } else if (percent >= 90) {
            Toast.makeText(this, "🚨 90% budget used!", Toast.LENGTH_LONG).show();
        } else if (percent >= 50) {
            Toast.makeText(this, "⚠️ 50% budget used!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor incomeCursor = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE LOWER(type)='income'", null);

        Cursor expenseCursor = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE LOWER(type)='expense'", null);

        double income = 0, expense = 0;

        if (incomeCursor.moveToFirst()) {
            income = incomeCursor.getDouble(0);
        }

        if (expenseCursor.moveToFirst()) {
            expense = expenseCursor.getDouble(0);
        }

        double balance = income - expense;

        tvIncome.setText("Income ₹ " + String.format("%.2f", income));
        tvExpense.setText("Expense ₹ " + String.format("%.2f", expense));
        tvBalance.setText("₹ " + String.format("%.2f", balance));

        incomeCursor.close();
        expenseCursor.close();

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        int budget = prefs.getInt("budget", 50000); // default

        tvBudget.setText("₹ " + String.format("%.2f", expense) + " / ₹" + budget);

        if (budget > 0) {
            int progress = (int) ((expense * 100) / budget);
            progressBar.setProgress(progress);
        }
        checkBudgetAlert(expense, budget);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}
