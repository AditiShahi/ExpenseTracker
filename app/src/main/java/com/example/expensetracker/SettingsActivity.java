package com.example.expensetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.expensetracker.R;

public class SettingsActivity extends AppCompatActivity {

    Switch switchDark;
    EditText etBudget;
    Button btnSave;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchDark = findViewById(R.id.switchDark);
        etBudget = findViewById(R.id.etBudget);
        btnSave = findViewById(R.id.btnSave);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        btnSave.setOnClickListener(v -> {

            String budgetStr = etBudget.getText().toString();

            if (budgetStr.isEmpty()) return;

            int budget = Integer.parseInt(budgetStr);

            SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            editor.putInt("budget", budget);
            editor.apply();

            Toast.makeText(this, "Budget Saved!", Toast.LENGTH_SHORT).show();
        });
        boolean isDark = prefs.getBoolean("dark", false);
        switchDark.setChecked(isDark);

        int budget = prefs.getInt("budget", 0);
        if (budget != 0) {
            etBudget.setText(String.valueOf(budget));
        }

        switchDark.setOnCheckedChangeListener((buttonView, isChecked) -> {

            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("dark", isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnSave.setOnClickListener(v -> {

            String value = etBudget.getText().toString();

            if (value.isEmpty()) {
                etBudget.setError("Enter budget");
                return;
            }

            int budgetValue = Integer.parseInt(value);

            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("budget", budgetValue);
            editor.apply();

            Toast.makeText(this, "Budget Saved!", Toast.LENGTH_SHORT).show();
        });
    }
}