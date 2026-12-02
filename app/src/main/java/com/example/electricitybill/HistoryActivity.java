package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listBills;
    TextView textEmpty;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        listBills = findViewById(R.id.listBills);
        textEmpty = findViewById(R.id.textEmpty);
        dbHelper = new DBHelper(this);

        // Tap a row -> open the detail page for that record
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
        textEmpty.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
