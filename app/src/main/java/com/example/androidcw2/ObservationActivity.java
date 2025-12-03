package com.example.androidcw2;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ObservationActivity extends AppCompatActivity {

    RecyclerView recyclerObservations;
    TextView txtEmptyObservation;
    MaterialButton btnAddObservation, btnGoBack;

    HikeDatabase db;
    int hikeId;
    ArrayList<Observation> observationList;
    ObservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_observation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainObservation), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerObservations = findViewById(R.id.recyclerObservations);
        txtEmptyObservation = findViewById(R.id.txtEmptyObservation);
        btnAddObservation = findViewById(R.id.btnAddObservation);
        btnGoBack = findViewById(R.id.btnGoBackObs);

        db = new HikeDatabase(this);
        hikeId = getIntent().getIntExtra("hike_id", -1);

        observationList = new ArrayList<>();
        adapter = new ObservationAdapter(this, observationList);

        recyclerObservations.setLayoutManager(new LinearLayoutManager(this));
        recyclerObservations.setAdapter(adapter);

        btnAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(ObservationActivity.this, AddObservationActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivity(intent);
        });

        btnGoBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservations();
    }

    private void loadObservations() {
        observationList.clear();

        Cursor cursor = db.readObservationsForHike(hikeId);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int obsId = cursor.getInt(0);
                int obsHikeId = cursor.getInt(1);
                String date = cursor.getString(2);
                String comment = cursor.getString(3);

                observationList.add(new Observation(obsId, obsHikeId, date, comment));
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (observationList.isEmpty()) {
            txtEmptyObservation.setVisibility(View.VISIBLE);
            recyclerObservations.setVisibility(View.GONE);
        } else {
            txtEmptyObservation.setVisibility(View.GONE);
            recyclerObservations.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }
}