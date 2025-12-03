package com.example.androidcw2;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class UpdateObservationActivity extends AppCompatActivity {

    TextInputEditText inputObsDate, inputObsComment;
    MaterialButton btnUpdateObservation, btnCancelObservation;

    HikeDatabase db;
    int observationId;
    Observation currentObs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_observation); // make sure name matches XML

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainAddObs), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind views
        inputObsDate = findViewById(R.id.inputObsDate);
        inputObsComment = findViewById(R.id.inputObsComment);
        btnUpdateObservation = findViewById(R.id.btnUpdateObservation);
        btnCancelObservation = findViewById(R.id.btnCancelObservation);

        db = new HikeDatabase(this);
        observationId = getIntent().getIntExtra("observation_id", -1);

        setupDateTimePicker();

        // Load existing observation and pre-fill
        currentObs = db.getObservationById(observationId);
        if (currentObs != null) {
            inputObsDate.setText(currentObs.date);
            inputObsComment.setText(currentObs.comment);
        }

        // Update button
        btnUpdateObservation.setOnClickListener(v -> saveUpdatedObservation());

        // Cancel
        btnCancelObservation.setOnClickListener(v -> finish());
    }

    private void setupDateTimePicker() {
        inputObsDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(
                    UpdateObservationActivity.this,
                    (view, y, m, d) -> {

                        Calendar t = Calendar.getInstance();
                        int hour = t.get(Calendar.HOUR_OF_DAY);
                        int minute = t.get(Calendar.MINUTE);

                        new TimePickerDialog(
                                UpdateObservationActivity.this,
                                (timeView, h, min) -> {
                                    String amPm;
                                    int displayHour;
                                    if (h == 0) {
                                        displayHour = 12;
                                        amPm = "AM";
                                    } else if (h < 12) {
                                        displayHour = h;
                                        amPm = "AM";
                                    } else if (h == 12) {
                                        displayHour = 12;
                                        amPm = "PM";
                                    } else {
                                        displayHour = h - 12;
                                        amPm = "PM";
                                    }

                                    String dateTime = String.format(
                                            "%04d-%02d-%02d %02d:%02d %s",
                                            y, (m + 1), d,
                                            displayHour, min, amPm
                                    );
                                    inputObsDate.setText(dateTime);
                                },
                                hour,
                                minute,
                                false
                        ).show();

                    },
                    year, month, day
            ).show();
        });
    }

    private void saveUpdatedObservation() {
        String date = inputObsDate.getText().toString().trim();
        String comment = inputObsComment.getText().toString().trim();

        if (date.isEmpty() || comment.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.updateObservation(observationId, date, comment);

        if (success) {
            Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update observation", Toast.LENGTH_SHORT).show();
        }

        finish();  // go back to ObservationDetailActivity
    }
}