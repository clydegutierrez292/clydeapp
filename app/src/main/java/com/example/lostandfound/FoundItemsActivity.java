package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FoundItemsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView rvReportStatus;
    private ItemAdapter itemAdapter;
    private List<ItemModel> foundItemsList;
    private EditText etSearch;
    private TextView tvSectionTitle;
    private AppCompatButton btnNavHome;
    private AppCompatButton btnNavLost;
    private AppCompatButton btnNavFound;
    private AppCompatButton btnNavReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mainscreen);

        databaseHelper = new DatabaseHelper(this);

        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        tvSectionTitle.setText("Found items");

        rvReportStatus = findViewById(R.id.rvReportStatus);
        rvReportStatus.setLayoutManager(new LinearLayoutManager(this));

        foundItemsList = databaseHelper.getItemsByType("FOUND");
        itemAdapter = new ItemAdapter(foundItemsList, (item, position) -> {
            databaseHelper.deleteItem(item.getId());
            foundItemsList.remove(position);
            itemAdapter.notifyItemRemoved(position);
            Toast.makeText(this, "Item marked as resolved and removed!", Toast.LENGTH_SHORT).show();
        });
        rvReportStatus.setAdapter(itemAdapter);

        // Active state styling for Found button
        btnNavFound = findViewById(R.id.btnNavFound);
        btnNavFound.setBackgroundResource(R.drawable.bg_nav_pill_active);
        btnNavFound.setTextColor(getResources().getColor(android.R.color.white, getTheme()));

        btnNavHome = findViewById(R.id.btnNavHome);
        btnNavLost = findViewById(R.id.btnNavLost);
        btnNavReport = findViewById(R.id.btnNavReport);

        btnNavHome.setOnClickListener(v -> {
            Intent intent = new Intent(FoundItemsActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        btnNavLost.setOnClickListener(v -> {
            Intent intent = new Intent(FoundItemsActivity.this, LostItemsActivity.class);
            startActivity(intent);
            finish();
        });

        btnNavFound.setOnClickListener(v -> {
            // Already here
        });

        btnNavReport.setOnClickListener(v -> {
            Intent intent = new Intent(FoundItemsActivity.this, ReportLostItemActivity.class);
            startActivity(intent);
        });

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                List<ItemModel> currentList = databaseHelper.getItemsByType("FOUND");
                List<ItemModel> filtered = new ArrayList<>();
                for (ItemModel item : currentList) {
                    if (item.getItemName().toLowerCase().contains(query) ||
                            item.getReportId().toLowerCase().contains(query)) {
                        filtered.add(item);
                    }
                }
                itemAdapter.updateList(filtered);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        foundItemsList = databaseHelper.getItemsByType("FOUND");
        itemAdapter.updateList(foundItemsList);
    }
}
