package com.example.expensetracker;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashMap;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "expense.db";
    private static final int DB_VERSION = 2;

    public static final String TABLE_NAME = "transactions";

    public static final String ID = "id";
    public static final String AMOUNT = "amount";
    public static final String TYPE = "type";
    public static final String CATEGORY = "category";
    public static final String DATE = "date";
    public static final String NOTE = "note";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT, " +
                "category TEXT, " +
                "amount REAL, " +
                "date TEXT, " +
                "note TEXT" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public HashMap<String, Float> getCategoryWiseExpense() {

        HashMap<String, Float> map = new HashMap<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT LOWER(category), SUM(amount) FROM transactions WHERE LOWER(type)='expense' GROUP BY LOWER(category)",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                map.put(cursor.getString(0), cursor.getFloat(1));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return map;
    }

    public Cursor getDailyExpenses() {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT date, SUM(amount) as total FROM transactions " +
                        "WHERE type='expense' GROUP BY date", null
        );
    }

    public HashMap<String, Float> getDailyExpense() {

        HashMap<String, Float> map = new HashMap<>();
        Cursor cursor = getDailyExpenses();

        if (cursor.moveToFirst()) {
            do {
                map.put(cursor.getString(0), cursor.getFloat(1));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return map;
    }
}
