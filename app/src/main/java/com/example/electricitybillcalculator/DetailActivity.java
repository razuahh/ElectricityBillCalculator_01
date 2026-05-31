package com.example.electricitybillcalculator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    EditText etMonth;
    EditText etUnit;
    EditText etRebate;
    EditText etTotalCharge;
    EditText etFinalCost;

    Button btnUpdate;
    Button btnDelete;

    DatabaseHelper db;

    int recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        etMonth = findViewById(R.id.etMonth);
        etUnit = findViewById(R.id.etUnit);
        etRebate = findViewById(R.id.etRebate);
        etTotalCharge = findViewById(R.id.etTotalCharge);
        etFinalCost = findViewById(R.id.etFinalCost);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        db = new DatabaseHelper(this);

        // Optional: prevent editing these fields
        etMonth.setEnabled(false);
        etTotalCharge.setEnabled(false);
        etFinalCost.setEnabled(false);

        recordId = getIntent().getIntExtra("id", -1);

        Cursor cursor = db.getRecordById(recordId);

        if (cursor.moveToFirst()) {

            etMonth.setText(cursor.getString(1));
            etUnit.setText(cursor.getString(2));
            etRebate.setText(cursor.getString(3));
            etTotalCharge.setText(cursor.getString(4));
            etFinalCost.setText(cursor.getString(5));
        }

        btnUpdate.setOnClickListener(v -> {

            int unit =
                    Integer.parseInt(
                            etUnit.getText().toString());

            double rebate =
                    Double.parseDouble(
                            etRebate.getText().toString());

            double totalCharge =
                    calculateCharge(unit);

            double finalCost =
                    totalCharge -
                            (totalCharge * rebate / 100);

            etTotalCharge.setText(
                    String.format("%.2f", totalCharge));

            etFinalCost.setText(
                    String.format("%.2f", finalCost));

            boolean result = db.updateData(
                    recordId,
                    etMonth.getText().toString(),
                    unit,
                    rebate,
                    totalCharge,
                    finalCost
            );

            if (result) {

                Toast.makeText(
                        DetailActivity.this,
                        "Record Updated",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        DetailActivity.this,
                        "Update Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnDelete.setOnClickListener(v -> {

            db.deleteData(recordId);

            Toast.makeText(
                    DetailActivity.this,
                    "Record Deleted",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        });
    }

    private double calculateCharge(int unit) {

        double total = 0;

        if (unit <= 200) {

            total = unit * 0.218;

        } else if (unit <= 300) {

            total =
                    (200 * 0.218)
                            + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + ((unit - 300) * 0.516);

        } else {

            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + (300 * 0.516)
                            + ((unit - 600) * 0.546);
        }

        return total;
    }
}