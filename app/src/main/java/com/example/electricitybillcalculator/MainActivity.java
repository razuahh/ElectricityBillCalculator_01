package com.example.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spMonth;
    EditText etUnit, etRebate;

    TextView tvTotalCharge, tvFinalCost;

    Button btnCalculate;
    Button btnSave;
    Button btnHistory;
    Button btnAbout;

    DatabaseHelper db;

    double totalCharge = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        etRebate = findViewById(R.id.etRebate);

        tvTotalCharge = findViewById(R.id.tvTotalCharge);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        db = new DatabaseHelper(this);

        String[] months = {
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMonth.setAdapter(adapter);

        // CALCULATE BUTTON
        btnCalculate.setOnClickListener(v -> {

            if(etUnit.getText().toString().isEmpty())
            {
                etUnit.setError("Please enter unit used");
                etUnit.requestFocus();
                return;
            }

            if(etRebate.getText().toString().isEmpty())
            {
                etRebate.setError("Please enter rebate");
                etRebate.requestFocus();
                return;
            }

            int unit = Integer.parseInt(
                    etUnit.getText().toString());

            double rebate = Double.parseDouble(
                    etRebate.getText().toString());

            if(rebate < 0 || rebate > 5)
            {
                etRebate.setError(
                        "Rebate must be between 0 and 5%");
                etRebate.requestFocus();
                return;
            }

            totalCharge = calculateCharge(unit);

            finalCost =
                    totalCharge -
                            (totalCharge * rebate / 100);

            tvTotalCharge.setText(
                    "Total Charge : RM "
                            + String.format("%.2f", totalCharge));

            tvFinalCost.setText(
                    "Final Cost : RM "
                            + String.format("%.2f", finalCost));

            Toast.makeText(
                    MainActivity.this,
                    "Calculation completed",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // SAVE BUTTON
        btnSave.setOnClickListener(v -> {

            String month =
                    spMonth.getSelectedItem().toString();

            if(etUnit.getText().toString().isEmpty() ||
                    etRebate.getText().toString().isEmpty())
            {
                Toast.makeText(
                        MainActivity.this,
                        "Please calculate first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            int unit = Integer.parseInt(
                    etUnit.getText().toString());

            double rebate = Double.parseDouble(
                    etRebate.getText().toString());

            boolean result =
                    db.insertData(
                            month,
                            unit,
                            rebate,
                            totalCharge,
                            finalCost);

            if(result)
            {
                Toast.makeText(
                        MainActivity.this,
                        "Record saved successfully",
                        Toast.LENGTH_SHORT
                ).show();
            }
            else
            {
                Toast.makeText(
                        MainActivity.this,
                        "Save Failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // HISTORY BUTTON
        btnHistory.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            HistoryActivity.class);

            startActivity(intent);
        });

        // ABOUT BUTTON
        btnAbout.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            AboutActivity.class);

            startActivity(intent);
        });
    }

    private double calculateCharge(int unit) {

        double total = 0;

        if(unit <= 200)
        {
            total = unit * 0.218;
        }
        else if(unit <= 300)
        {
            total =
                    (200 * 0.218)
                            + ((unit - 200) * 0.334);
        }
        else if(unit <= 600)
        {
            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + ((unit - 300) * 0.516);
        }
        else
        {
            total =
                    (200 * 0.218)
                            + (100 * 0.334)
                            + (300 * 0.516)
                            + ((unit - 600) * 0.546);
        }

        return total;
    }
}