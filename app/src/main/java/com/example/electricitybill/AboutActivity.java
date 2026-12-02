package com.example.electricitybill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Copyright with the current year
        TextView textCopyright = findViewById(R.id.textCopyright);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        textCopyright.setText("Copyright © " + year + " " + getString(R.string.student_name)
                + ". All rights reserved.");

        // Button that opens the GitHub page in the browser
        Button btnWebsite = findViewById(R.id.btnWebsite);
        btnWebsite.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.github_url)))));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
