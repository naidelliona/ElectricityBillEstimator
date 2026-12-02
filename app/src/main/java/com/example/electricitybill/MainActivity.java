package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    TextInputLayout tilMonth, tilUnits;
    MaterialAutoCompleteTextView inputMonth;
    TextInputEditText inputUnits;
    Slider sliderRebate;
    TextView textRebateValue, textResultMonth, textFinal, textTotal, textRebateLabel,
            textRebateAmount, textBreakdown;
    LinearLayout layoutResult;
    MaterialButton btnCalculate, btnClear, btnSave, btnHistory;

    DBHelper dbHelper;

    String lastMonth;
    int lastUnits, lastRebate;
    double lastTotal, lastFinal;
    boolean hasResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiHelper.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        UiHelper.setupToolbar(this, false);

        dbHelper = new DBHelper(this);

        tilMonth = findViewById(R.id.tilMonth);
        tilUnits = findViewById(R.id.tilUnits);
        inputMonth = findViewById(R.id.inputMonth);
        inputUnits = findViewById(R.id.inputUnits);
        sliderRebate = findViewById(R.id.sliderRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        textResultMonth = findViewById(R.id.textResultMonth);
        textFinal = findViewById(R.id.textFinal);
        textTotal = findViewById(R.id.textTotal);
        textRebateLabel = findViewById(R.id.textRebateLabel);
        textRebateAmount = findViewById(R.id.textRebateAmount);
        textBreakdown = findViewById(R.id.textBreakdown);
        layoutResult = findViewById(R.id.layoutResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);

        // Month dropdown (January to December)
        inputMonth.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.months)));
        inputMonth.setOnItemClickListener((parent, view, position, id) -> tilMonth.setError(null));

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
            }
        });

        // Rebate slider (0% to 5%)
        sliderRebate.setLabelFormatter(value -> (int) value + "%");
        sliderRebate.addOnChangeListener((slider, value, fromUser) ->
                textRebateValue.setText((int) value + "%"));

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> saveRecord());
        btnClear.setOnClickListener(v -> clearForm());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void calculate() {
        String month = inputMonth.getText().toString().trim();
        if (month.isEmpty()) {
            tilMonth.setError("Please select a month");
            return;
        }

        String unitsText = inputUnits.getText() == null ? "" : inputUnits.getText().toString().trim();
        if (unitsText.isEmpty()) {
            tilUnits.setError("Please enter the units used");
            inputUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            tilUnits.setError("Enter a whole number only");
            inputUnits.requestFocus();
            return;
        }
        if (units < 1 || units > 1000) {
            tilUnits.setError("Units must be between 1 and 1000 kWh");
            inputUnits.requestFocus();
            return;
        }

        int rebate = (int) sliderRebate.getValue();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);

        textResultMonth.setText("Final cost for " + month);
        textFinal.setText(BillCalculator.rm(finalCost));
        textTotal.setText(BillCalculator.rm(total));
        textRebateLabel.setText("Rebate (" + rebate + "%)");
        textRebateAmount.setText("- " + BillCalculator.rm(total - finalCost));
        textBreakdown.setText(BillCalculator.breakdown(units));
        layoutResult.setVisibility(View.VISIBLE);

        lastMonth = month;
        lastUnits = units;
        lastRebate = rebate;
        lastTotal = total;
        lastFinal = finalCost;
        hasResult = true;
        btnSave.setEnabled(true);
        btnSave.setText("Save to history");
    }

    private void saveRecord() {
        if (!hasResult) {
            Snackbar.make(findViewById(R.id.main), "Please calculate first", Snackbar.LENGTH_SHORT).show();
            return;
        }
        long id = dbHelper.insertBill(lastMonth, lastUnits, lastTotal, lastRebate, lastFinal);
        if (id != -1) {
            Snackbar.make(findViewById(R.id.main), lastMonth + " bill saved to history", Snackbar.LENGTH_LONG)
                    .setAction("View", v -> startActivity(new Intent(this, HistoryActivity.class)))
                    .show();
            btnSave.setEnabled(false);
            btnSave.setText("Saved");
        } else {
            Snackbar.make(findViewById(R.id.main), "Save failed, please try again", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        inputMonth.setText("", false);
        inputUnits.setText("");
        tilMonth.setError(null);
        tilUnits.setError(null);
        sliderRebate.setValue(0);
        layoutResult.setVisibility(View.GONE);
        hasResult = false;
    }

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
