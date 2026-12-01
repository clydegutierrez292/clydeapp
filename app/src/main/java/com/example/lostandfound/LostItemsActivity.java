package com.example.lostandfound;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LostItemsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView rvLostItems;
    private ItemAdapter itemAdapter;
    private List<ItemModel> lostItemsList;
    private EditText etSearchLost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lost_items);

        databaseHelper = new DatabaseHelper(this);

        rvLostItems = findViewById(R.id.rvLostItems);
        rvLostItems.setLayoutManager(new LinearLayoutManager(this));

        lostItemsList = databaseHelper.getItemsByType("LOST");
        itemAdapter = new ItemAdapter(lostItemsList, (item, position) -> {
            databaseHelper.deleteItem(item.getId());
            lostItemsList.remove(position);
            itemAdapter.notifyItemRemoved(position);
            Toast.makeText(this, "Item marked as found and removed!", Toast.LENGTH_SHORT).show();
        });
        rvLostItems.setAdapter(itemAdapter);

        etSearchLost = findViewById(R.id.etSearchLost);
        etSearchLost.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                List<ItemModel> currentList = databaseHelper.getItemsByType("LOST");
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
        lostItemsList = databaseHelper.getItemsByType("LOST");
        itemAdapter.updateList(lostItemsList);
    }
}
