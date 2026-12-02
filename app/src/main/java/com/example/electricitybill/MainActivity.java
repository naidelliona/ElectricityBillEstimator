package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekRebate;
    TextView textRebate, textTotal, textFinal, textBreakdown;
    LinearLayout layoutResult;
    Button btnCalculate, btnClear, btnSave, btnHistory;

    DBHelper dbHelper;

    // Last calculated result (saved when the user taps SAVE TO HISTORY)
    String lastMonth;
    int lastUnits, lastRebate;
    double lastTotal, lastFinal;
    boolean hasResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        textBreakdown = findViewById(R.id.textBreakdown);
        layoutResult = findViewById(R.id.layoutResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);

        // Month dropdown (Jan to Dec)
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Rebate slider (0% to 5%)
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebate.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> saveRecord());
        btnClear.setOnClickListener(v -> clearForm());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void calculate() {
        // 1) Month must be chosen
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            spinnerMonth.performClick();
            return;
        }

        // 2) Units must be a whole number from 1 to 1000
        String unitsText = editUnits.getText().toString().trim();
        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter the units used (kWh)");
            editUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            editUnits.setError("Enter a whole number only");
            editUnits.requestFocus();
            return;
        }
        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000 kWh");
            editUnits.requestFocus();
            return;
        }

        // 3) Calculate
        int rebate = seekRebate.getProgress();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);

        // 4) Show the result on the same page
        textTotal.setText("Total charges: " + BillCalculator.rm(total));
        textFinal.setText("Final cost: " + BillCalculator.rm(finalCost));
        textBreakdown.setText(BillCalculator.breakdown(units)
                + "\nRebate " + rebate + "%: - " + BillCalculator.rm(total - finalCost));
        layoutResult.setVisibility(View.VISIBLE);

        lastMonth = spinnerMonth.getSelectedItem().toString();
        lastUnits = units;
        lastRebate = rebate;
        lastTotal = total;
        lastFinal = finalCost;
        hasResult = true;
        btnSave.setEnabled(true);
    }

    private void saveRecord() {
        if (!hasResult) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }
        long id = dbHelper.insertBill(lastMonth, lastUnits, lastTotal, lastRebate, lastFinal);
        if (id != -1) {
            Toast.makeText(this, lastMonth + " bill saved to history", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false); // avoid saving the same result twice
        } else {
            Toast.makeText(this, "Save failed, please try again", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        spinnerMonth.setSelection(0);
        editUnits.setText("");
        editUnits.setError(null);
        seekRebate.setProgress(0);
        layoutResult.setVisibility(View.GONE);
        hasResult = false;
    }

    // Title bar menu: History and About
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (item.getItemId() == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
