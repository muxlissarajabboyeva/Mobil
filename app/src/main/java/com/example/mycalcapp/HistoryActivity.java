package com.example.mycalcapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class HistoryActivity extends AppCompatActivity {

    private ListView historyListView;
    private Button btnBack, btnClearHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyListView = findViewById(R.id.historyListView);
        btnBack = findViewById(R.id.btnBack);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        // Ortga qaytish tugmasi
        btnBack.setOnClickListener(v -> finish());

        // Tarixni tozalash tugmasi
        btnClearHistory.setOnClickListener(v -> {
            // SharedPreferences'dan tarixni o'chirish
            SharedPreferences preferences = getSharedPreferences("calc_history", MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.remove("history");
            editor.apply();
            // ListView'ni yangilash
            updateHistory();
            Toast.makeText(this, "Tarix tozalandi", Toast.LENGTH_SHORT).show();
        });

        // Tarixni yangilash
        updateHistory();
    }

    private void updateHistory() {
        SharedPreferences preferences = getSharedPreferences("calc_history", MODE_PRIVATE);
        Set<String> historySet = preferences.getStringSet("history", new HashSet<>());
        ArrayList<String> historyList = new ArrayList<>(historySet);

        // Adapterni yangilash
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyList);
        historyListView.setAdapter(adapter);
    }
}
