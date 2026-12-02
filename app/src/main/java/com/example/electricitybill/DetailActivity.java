package com.example.electricitybill;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DetailActivity extends AppCompatActivity {

    TextInputLayout tilMonth, tilUnits;
    MaterialAutoCompleteTextView inputMonth;
    TextInputEditText inputUnits;
    Slider sliderRebate;
    TextView textRebate, textMonthLabel, textFinal, textTotal;
    MaterialButton btnUpdate, btnDelete;

    DBHelper dbHelper;
    long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiHelper.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        UiHelper.setupToolbar(this, true);

        tilMonth = findViewById(R.id.tilDetailMonth);
        tilUnits = findViewById(R.id.tilDetailUnits);
        inputMonth = findViewById(R.id.inputDetailMonth);
        inputUnits = findViewById(R.id.inputDetailUnits);
        sliderRebate = findViewById(R.id.sliderDetailRebate);
        textRebate = findViewById(R.id.textDetailRebate);
        textMonthLabel = findViewById(R.id.textDetailMonth);
        textFinal = findViewById(R.id.textDetailFinal);
        textTotal = findViewById(R.id.textDetailTotal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        dbHelper = new DBHelper(this);

        billId = getIntent().getLongExtra("bill_id", -1);
        Bill bill = dbHelper.getBill(billId);
        if (bill == null) {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        inputMonth.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.months)));
        inputMonth.setText(bill.month, false);
        inputUnits.setText(String.valueOf(bill.units));
        sliderRebate.setValue(bill.rebate);
        sliderRebate.setLabelFormatter(value -> (int) value + "%");
        textRebate.setText(bill.rebate + "%");
        showTotals();

        inputMonth.setOnItemClickListener((parent, view, position, id) -> showTotals());
        sliderRebate.addOnChangeListener((slider, value, fromUser) -> {
            textRebate.setText((int) value + "%");
            showTotals();
        });
        inputUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                tilUnits.setError(null);
                showTotals();
            }
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    // Returns the units (1 to 1000), or -1 if the input is not valid.
    private int readUnits() {
        try {
            String text = inputUnits.getText() == null ? "" : inputUnits.getText().toString().trim();
            int units = Integer.parseInt(text);
            return (units >= 1 && units <= 1000) ? units : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showTotals() {
        textMonthLabel.setText("Final cost for " + inputMonth.getText().toString());
        int units = readUnits();
        if (units == -1) {
            textFinal.setText("RM -");
            textTotal.setText("Enter 1 to 1000 kWh");
            return;
        }
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, (int) sliderRebate.getValue());
        textFinal.setText(BillCalculator.rm(finalCost));
        textTotal.setText(units + " kWh  •  Total charges " + BillCalculator.rm(total));
    }

    private void updateRecord() {
        String month = inputMonth.getText().toString().trim();
        if (month.isEmpty()) {
            tilMonth.setError("Please select a month");
            return;
        }
        int units = readUnits();
        if (units == -1) {
            tilUnits.setError("Units must be between 1 and 1000 kWh");
            inputUnits.requestFocus();
            return;
        }
        int rebate = (int) sliderRebate.getValue();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);

        if (dbHelper.updateBill(billId, month, units, total, rebate, finalCost) > 0) {
            Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete this bill?")
                .setMessage("This record will be removed permanently.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
