package com.example.lostandfound;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportLostItemActivity extends AppCompatActivity {

    private EditText etItemName;
    private EditText etCategory;
    private EditText etLocation;
    private EditText etDate;
    private EditText etDescription;
    private Button btnSubmitReport;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_lost_item);

        databaseHelper = new DatabaseHelper(this);

        etItemName = findViewById(R.id.etItemName);
        etCategory = findViewById(R.id.etCategory);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);

        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        etDate.setText(currentDate);

        btnSubmitReport.setOnClickListener(v -> {
            String itemName = etItemName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (itemName.isEmpty() || category.isEmpty() || location.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String reportId = "L" + String.format("%06d", (int)(Math.random() * 900000) + 100000);
            databaseHelper.addItem(reportId, itemName, "Lost", date, "LOST");

            Toast.makeText(this, "Lost item reported successfully!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
