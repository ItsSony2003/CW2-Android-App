package com.example.androidcw2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class DetailHikeActivity extends AppCompatActivity {

    TextView txtName, txtLocation, txtDate, txtDifficulty,
            txtWeather, txtParking, txtLengthDuration, txtDescription;

    int hikeId;
    HikeDatabase db;
    MaterialButton btnGoBack, btnViewDetails, btnEdit, btnDelete, btnObservation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_hike);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainDetail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind buttons
        btnViewDetails = findViewById(R.id.btnViewDetails);
        btnGoBack = findViewById(R.id.btnGoBack);
        btnEdit = findViewById(R.id.btnEditHike);
        btnDelete = findViewById(R.id.btnDeleteHike);
        btnObservation = findViewById(R.id.btnViewObservations);

        // Bind text views from reused hike_card
        txtName = findViewById(R.id.txtHikeName);
        txtLocation = findViewById(R.id.txtLocation);
        txtDate = findViewById(R.id.txtDate);
        txtDifficulty = findViewById(R.id.txtDifficulty);
        txtWeather = findViewById(R.id.txtWeather);
        txtParking = findViewById(R.id.txtParking);
        txtLengthDuration = findViewById(R.id.txtLengthDuration);
        txtDescription = findViewById(R.id.txtDescription);

        // Get ID from Intent (adapter passed this)
        hikeId = getIntent().getIntExtra("hike_id", -1);

        // Init DB
        db = new HikeDatabase(this);

        // Hide the “View Hike Details” button from the reused card
        btnViewDetails.setVisibility(View.GONE);

        // Go back to hike list
        btnGoBack.setOnClickListener(v -> finish());

        // Go to Update page, passing the same hikeId
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailHikeActivity.this, UpdateHikeActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivity(intent);
        });

        btnObservation.setOnClickListener(v -> {
            Intent intent = new Intent(DetailHikeActivity.this, ObservationActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivity(intent);
        });

        // TODO: wire btnDelete & btnObservation later
        btnDelete.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(DetailHikeActivity.this)
                    .setTitle("Delete Hike")
                    .setMessage("Do you want to delete this item?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        boolean success = db.deleteHike(hikeId);
                        if (success) {
                            Toast.makeText(DetailHikeActivity.this,
                                    "Hike deleted successfully", Toast.LENGTH_SHORT).show();
                            finish();  // close detail screen, go back to main list
                        } else {
                            Toast.makeText(DetailHikeActivity.this,
                                    "Failed to delete hike", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Always reload current hike from DB when coming back (e.g. after Update)
        Hike hike = db.viewHikeById(hikeId);   // or db.getHikeById(hikeId) if you rename it
        bindHikeToUi(hike);
    }

    private void bindHikeToUi(Hike hike) {
        if (hike == null) return;

        txtName.setText(hike.name);
        txtLocation.setText("Location: " + hike.location);
        txtDate.setText("Date: " + hike.date);
        txtDifficulty.setText("Difficulty: " + hike.difficulty);
        txtWeather.setText("Weather: " + hike.weather);
        txtParking.setText("Parking: " + hike.parking);

        txtLengthDuration.setText(
                "Length: " + hike.length + " km - " +
                        "Duration: " + hike.duration + " hours"
        );

        if (hike.description == null || hike.description.trim().isEmpty()) {
            txtDescription.setText("Description: (none)");
        } else {
            txtDescription.setText("Description: " + hike.description);
        }
    }
}