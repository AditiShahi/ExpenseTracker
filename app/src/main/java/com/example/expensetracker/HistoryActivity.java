package com.example.expensetracker;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.TransactionAdapter;
import com.example.expensetracker.DatabaseHelper;
import com.example.expensetracker.TransactionModel;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<TransactionModel> list;
    TransactionAdapter adapter;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);

        dbHelper = new DatabaseHelper(this);

        list = new ArrayList<>();
        adapter = new TransactionAdapter(list);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {

        list.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM transactions ORDER BY id DESC",
                null
        );

        while (cursor.moveToNext()) {

            TransactionModel t = new TransactionModel();

            t.id = cursor.getInt(0);
            t.type = cursor.getString(1);
            t.category = cursor.getString(2);
            t.amount = cursor.getDouble(3);
            t.date = cursor.getString(4);
            t.note = cursor.getString(5);

            list.add(t);
        }

        cursor.close();

        adapter.notifyDataSetChanged();
    }
}
