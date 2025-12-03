package com.example.androidcw2;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Calendar;

public class AddObservationActivity extends AppCompatActivity {

    EditText inputObsDate, inputObsComment;
    MaterialButton btnSaveObservation, btnCancelObservation;
    int hikeId;
    HikeDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_observation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainAddObs), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputObsDate = findViewById(R.id.inputObsDate);
        inputObsComment = findViewById(R.id.inputObsComment);
        btnSaveObservation = findViewById(R.id.btnSaveObservation);
        btnCancelObservation = findViewById(R.id.btnCancelObservation);

        db = new HikeDatabase(this);
        hikeId = getIntent().getIntExtra("hike_id", -1);

        setupDateTimePicker();

        btnSaveObservation.setOnClickListener(v -> saveObservation());
        btnCancelObservation.setOnClickListener(v -> finish());
    }

    private void setupDateTimePicker() {
        inputObsDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // First: date picker
            new DatePickerDialog(
                    AddObservationActivity.this,
                    (view, y, m, d) -> {

                        // After user picks date, open time picker
                        Calendar t = Calendar.getInstance();
                        int hour = t.get(Calendar.HOUR_OF_DAY);
                        int minute = t.get(Calendar.MINUTE);

                        new TimePickerDialog(
                                AddObservationActivity.this,
                                (timeView, h, min) -> {

                                    // Format to 12h with AM/PM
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
                                false // use 12h mode
                        ).show();

                    },
                    year, month, day
            ).show();
        });
    }

    private void saveObservation() {
        String date = inputObsDate.getText().toString().trim();
        String comment = inputObsComment.getText().toString().trim();

        if (date.isEmpty() || comment.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.addObservation(hikeId, date, comment);

        if (success) {
            Toast.makeText(this, "Observation added", Toast.LENGTH_SHORT).show();
            finish();   // go back to the observation list
        } else {
            Toast.makeText(this, "Failed to add observation", Toast.LENGTH_SHORT).show();
        }
    }
}