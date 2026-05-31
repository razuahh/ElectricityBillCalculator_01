package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    DatabaseHelper db;

    ArrayList<String> historyList;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.listView);

        db = new DatabaseHelper(this);

        historyList = new ArrayList<>();
        idList = new ArrayList<>();

        Cursor cursor = db.getAllData();

        while (cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            idList.add(id);

            historyList.add(
                    month + "    RM " +
                            String.format("%.2f", finalCost)
            );
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        historyList
                );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, itemId) -> {

            Intent intent =
                    new Intent(
                            HistoryActivity.this,
                            DetailActivity.class);

            intent.putExtra(
                    "id",
                    idList.get(position));

            startActivity(intent);
        });
    }
}