package com.example.electricitybill;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal;
    Button btnUpdate, btnDelete;

    DBHelper dbHelper;
    long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        editUnits = findViewById(R.id.editDetailUnits);
        seekRebate = findViewById(R.id.seekDetailRebate);
        textRebate = findViewById(R.id.textDetailRebate);
        textTotal = findViewById(R.id.textDetailTotal);
        textFinal = findViewById(R.id.textDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        dbHelper = new DBHelper(this);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Load the selected record
        billId = getIntent().getLongExtra("bill_id", -1);
        Bill bill = dbHelper.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        spinnerMonth.setSelection(monthAdapter.getPosition(bill.month));
        editUnits.setText(String.valueOf(bill.units));
        seekRebate.setProgress(bill.rebate);
        textRebate.setText("Rebate: " + bill.rebate + "%");
        showTotals();

        // Recalculate as soon as the user edits something
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebate.setText("Rebate: " + progress + "%");
                showTotals();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        editUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                showTotals();
            }
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    /** Returns the units (1 to 1000), or -1 if the input is not valid. */
    private int readUnits() {
        try {
            int units = Integer.parseInt(editUnits.getText().toString().trim());
            return (units >= 1 && units <= 1000) ? units : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showTotals() {
        int units = readUnits();
        if (units == -1) {
            textTotal.setText("Total charges: -");
            textFinal.setText("Final cost: -");
            return;
        }
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, seekRebate.getProgress());
        textTotal.setText("Units: " + units + " kWh\nTotal charges: " + BillCalculator.rm(total));
        textFinal.setText("Final cost: " + BillCalculator.rm(finalCost));
    }

    private void updateRecord() {
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }
        int units = readUnits();
        if (units == -1) {
            editUnits.setError("Units must be between 1 and 1000 kWh");
            editUnits.requestFocus();
            return;
        }
        int rebate = seekRebate.getProgress();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);
        String month = spinnerMonth.getSelectedItem().toString();

        if (dbHelper.updateBill(billId, month, units, total, rebate, finalCost) > 0) {
            Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete record?")
                .setMessage("This bill will be removed permanently.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
