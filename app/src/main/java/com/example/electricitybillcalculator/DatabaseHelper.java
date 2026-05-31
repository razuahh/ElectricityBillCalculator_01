package com.example.electricitybillcalculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    public Cursor getHistoryData()
    {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT month, finalcost FROM bill",
                null
        );
    }
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bill (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "month TEXT," +
                "unit INTEGER," +
                "rebate REAL," +
                "totalcharge REAL," +
                "finalcost REAL)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bill");
        onCreate(db);
    }

    // INSERT DATA
    public boolean insertData(String month,
                              int unit,
                              double rebate,
                              double totalcharge,
                              double finalcost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();

        cv.put("month", month);
        cv.put("unit", unit);
        cv.put("rebate", rebate);
        cv.put("totalcharge", totalcharge);
        cv.put("finalcost", finalcost);

        long result = db.insert("bill", null, cv);

        return result != -1;
    }

    // READ DATA
    public Cursor getAllData()
    {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bill",
                null
        );
    }

    // UPDATE DATA
    public boolean updateData(int id,
                              String month,
                              int unit,
                              double rebate,
                              double totalcharge,
                              double finalcost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();

        cv.put("month", month);
        cv.put("unit", unit);
        cv.put("rebate", rebate);
        cv.put("totalcharge", totalcharge);
        cv.put("finalcost", finalcost);

        db.update(
                "bill",
                cv,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return true;
    }

    // DELETE DATA
    public Integer deleteData(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                "bill",
                "id=?",
                new String[]{String.valueOf(id)}
        );
    }
    public Cursor getRecordById(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bill WHERE id=?",
                new String[]{String.valueOf(id)}
        );
    }
}