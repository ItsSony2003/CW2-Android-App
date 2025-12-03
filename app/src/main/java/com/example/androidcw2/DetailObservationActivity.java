package com.example.androidcw2;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class DetailObservationActivity extends AppCompatActivity {

    TextView txtObsDate, txtObsComment;
    MaterialButton btnViewObservationCardButton, // from card, will hide
            btnEditObservation, btnDeleteObservation, btnGoBackObservation;

    HikeDatabase db;
    int observationId;
    Observation observation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_observation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainObsDetail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new HikeDatabase(this);
        observationId = getIntent().getIntExtra("observation_id", -1);

        // Bind views from included card
        txtObsDate = findViewById(R.id.txtObsDate);
        txtObsComment = findViewById(R.id.txtObsComment);
        btnViewObservationCardButton = findViewById(R.id.btnViewObservation);

        // Hide "View Observation" since we ARE already in detail
        btnViewObservationCardButton.setVisibility(android.view.View.GONE);

        // Bottom buttons
        btnEditObservation = findViewById(R.id.btnEditObservation);
        btnDeleteObservation = findViewById(R.id.btnDeleteObservation);
        btnGoBackObservation = findViewById(R.id.btnGoBackObservation);

        btnGoBackObservation.setOnClickListener(v -> finish());

        btnEditObservation.setOnClickListener(v -> {
            Intent intent = new Intent(DetailObservationActivity.this, UpdateObservationActivity.class);
            intent.putExtra("observation_id", observationId);
            startActivity(intent);
        });

        btnDeleteObservation.setOnClickListener(v -> {
            new AlertDialog.Builder(DetailObservationActivity.this)
                    .setTitle("Delete Observation")
                    .setMessage("Do you want to delete this observation?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        boolean success = db.deleteObservation(observationId);
                        if (success) {
                            Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        observation = db.getObservationById(observationId);
        if (observation != null) {
            txtObsDate.setText(observation.date);
            txtObsComment.setText(
                    observation.comment == null || observation.comment.trim().isEmpty()
                            ? "No comment provided."
                            : observation.comment
            );
        }
    }
}