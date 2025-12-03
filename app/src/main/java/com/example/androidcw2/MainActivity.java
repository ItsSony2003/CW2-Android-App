package com.example.androidcw2;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private HikeDatabase myDb;
    private ArrayList<Hike> hikeList;
    private RecyclerView recyclerView;
    private HikeAdapter adapter;

    MaterialButton addHikeButton, btnSearch, deleteAllBtn;

    EditText inputSearchName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recycleView);
        addHikeButton = findViewById(R.id.addHikeBtn);
        deleteAllBtn = findViewById(R.id.btnDeleteAll);
        btnSearch = findViewById(R.id.btnSearch);
        inputSearchName = findViewById(R.id.inputSearchName);

        myDb = new HikeDatabase(this);
        hikeList = new ArrayList<>();

        // Initial load: all hikes
        loadAllHikesFromDb();

        adapter = new HikeAdapter(MainActivity.this, hikeList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addHikeButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(intent);
        });

        // Search button logic
        btnSearch.setOnClickListener(v -> runSearch());

        deleteAllBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete All Data")
                    .setMessage("This will delete all hikes and all observations. Continue?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        boolean success = myDb.deleteAllHikesAndObservations();

                        if (success) {
                            Toast.makeText(MainActivity.this,
                                    "All hikes and observations deleted",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "No hikes to delete",
                                    Toast.LENGTH_SHORT).show();
                        }

                        // clear list and refresh UI
                        hikeList.clear();
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // If search box is empty, refresh full list
        if (inputSearchName == null ||
                inputSearchName.getText() == null ||
                inputSearchName.getText().toString().trim().isEmpty()) {

            hikeList.clear();
            loadAllHikesFromDb();
            adapter.notifyDataSetChanged();
        } else {
            // If user had a search term, re-run search so detail/update/delete stay in sync
            runSearch();
        }
    }

    private void loadAllHikesFromDb() {
        Cursor cursor = myDb.readAllHikeData();
        if (cursor == null) return;

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);            // hike_id
                String name = cursor.getString(1);    // hike_name
                String location = cursor.getString(2);
                String date = cursor.getString(3);
                String parking = cursor.getString(4);
                String length = cursor.getString(5);
                String difficulty = cursor.getString(6);
                String description = cursor.getString(7);
                String weather = cursor.getString(8);
                String duration = cursor.getString(9);

                hikeList.add(new Hike(
                        id, name, location, date,
                        parking, length, difficulty,
                        description, weather, duration
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
    }

    private void runSearch() {
        String term = "";
        if (inputSearchName != null && inputSearchName.getText() != null) {
            term = inputSearchName.getText().toString().trim();
        }

        hikeList.clear();

        if (term.isEmpty()) {
            // no search term → show everything
            loadAllHikesFromDb();
        } else {
            Cursor cursor = myDb.searchHikesByName(term);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(0);
                    String name = cursor.getString(1);
                    String location = cursor.getString(2);
                    String date = cursor.getString(3);
                    String parking = cursor.getString(4);
                    String length = cursor.getString(5);
                    String difficulty = cursor.getString(6);
                    String description = cursor.getString(7);
                    String weather = cursor.getString(8);
                    String duration = cursor.getString(9);

                    hikeList.add(new Hike(
                            id, name, location, date,
                            parking, length, difficulty,
                            description, weather, duration
                    ));
                } while (cursor.moveToNext());
                cursor.close();
            }
        }

        adapter.notifyDataSetChanged();
    }
}