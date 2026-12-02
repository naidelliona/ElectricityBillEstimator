package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listBills;
    LinearLayout layoutEmpty;
    TextView textCount, textSum;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UiHelper.enableEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        UiHelper.setupToolbar(this, true);

        listBills = findViewById(R.id.listBills);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        textCount = findViewById(R.id.textCount);
        textSum = findViewById(R.id.textSum);
        dbHelper = new DBHelper(this);

        listBills.setOnItemClickListener((parent, view, position, id) -> {
            Bill bill = (Bill) parent.getItemAtPosition(position);
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("bill_id", bill.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        ArrayList<Bill> bills = dbHelper.getAllBills();
        listBills.setAdapter(new BillAdapter(this, bills));

        double sum = 0;
        for (Bill b : bills) {
            sum += b.finalCost;
        }
        textCount.setText(String.valueOf(bills.size()));
        textSum.setText(BillCalculator.rm(sum));

        boolean empty = bills.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        listBills.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
