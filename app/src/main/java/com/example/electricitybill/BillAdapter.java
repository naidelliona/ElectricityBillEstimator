package com.example.electricitybill;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Locale;

public class BillAdapter extends ArrayAdapter<Bill> {

    public BillAdapter(Context context, List<Bill> bills) {
        super(context, R.layout.item_bill, bills);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
        }
        Bill bill = getItem(position);
        TextView textBadge = convertView.findViewById(R.id.textItemBadge);
        TextView textMonth = convertView.findViewById(R.id.textItemMonth);
        TextView textFinal = convertView.findViewById(R.id.textItemFinal);
        if (bill != null) {
            String shortMonth = bill.month.length() >= 3 ? bill.month.substring(0, 3) : bill.month;
            textBadge.setText(shortMonth.toUpperCase(Locale.US));
            textMonth.setText(bill.month);
            textFinal.setText(BillCalculator.rm(bill.finalCost));
        }
        return convertView;
    }
}
