package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        View llHome = findViewById(R.id.llHome);
        View llLost = findViewById(R.id.llLost);
        View llFound = findViewById(R.id.llFound);
        View llReport = findViewById(R.id.llReport);

        if (llHome != null) {
            llHome.setOnClickListener(v -> {
                // Already on Dashboard
            });
        }

        if (llLost != null) {
            llLost.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, LostItemsActivity.class);
                startActivity(intent);
            });
        }

        if (llFound != null) {
            llFound.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, FoundItemsActivity.class);
                startActivity(intent);
            });
        }

        if (llReport != null) {
            llReport.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, ReportLostItemActivity.class);
                startActivity(intent);
            });
        }
    }
}
