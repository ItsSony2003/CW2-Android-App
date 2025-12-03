package com.example.androidcw2;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class UpdateHikeActivity extends AppCompatActivity {

    TextInputEditText nameInput, locationInput, dateInput, lengthInput;
    TextInputEditText descriptionInput, durationInput;
    RadioGroup parkingGroup;
    android.widget.Spinner difficultySpinner, weatherSpinner;
    MaterialButton btnUpdate, btnCancel;

    HikeDatabase db;
    int hikeId;
    Hike currentHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_hike);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Bind views
        nameInput = findViewById(R.id.inputName);
        locationInput = findViewById(R.id.inputLocation);
        dateInput = findViewById(R.id.inputDate);
        lengthInput = findViewById(R.id.inputLength);
        descriptionInput = findViewById(R.id.inputDescription);
        durationInput = findViewById(R.id.inputDuration);

        parkingGroup = findViewById(R.id.radioParking);
        difficultySpinner = findViewById(R.id.spinnerDifficulty);
        weatherSpinner = findViewById(R.id.spinnerWeather);

        btnUpdate = findViewById(R.id.btnUpdateHike);
        btnCancel = findViewById(R.id.btnCancel);

        db = new HikeDatabase(this);

        // 2. Setup spinners + date picker
        setupDifficultySpinner();
        setupWeatherSpinner();
        setupDatePicker();

        // 3. Get ID from Intent
        hikeId = getIntent().getIntExtra("hike_id", -1);

        // 4. Load hike from DB and pre-fill form
        currentHike = db.viewHikeById(hikeId);
        if (currentHike != null) {
            populateFields(currentHike);
        }

        // 5. Update
        btnUpdate.setOnClickListener(v -> saveUpdatedHike());

        // 6. Cancel
        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupDifficultySpinner() {
        String[] difficultyOptions = {"Easy", "Moderate", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                difficultyOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(adapter);
    }

    private void setupWeatherSpinner() {
        String[] weatherOptions = {"Sunny", "Cloudy", "Rainy", "Foggy", "Windy"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                weatherOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        weatherSpinner.setAdapter(adapter);
    }

    private void setupDatePicker() {
        dateInput.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dpd = new DatePickerDialog(
                    UpdateHikeActivity.this,
                    (view, y, m, d) -> {
                        String dateStr = y + "-" +
                                String.format("%02d", (m + 1)) + "-" +
                                String.format("%02d", d);
                        dateInput.setText(dateStr);
                    },
                    year, month, day
            );
            dpd.show();
        });
    }

    private void populateFields(Hike hike) {
        nameInput.setText(hike.name);
        locationInput.setText(hike.location);
        dateInput.setText(hike.date);
        lengthInput.setText(hike.length);
        descriptionInput.setText(hike.description);
        durationInput.setText(hike.duration);

        // Parking radios
        if ("Yes".equalsIgnoreCase(hike.parking)) {
            parkingGroup.check(R.id.parkingYes);
        } else if ("No".equalsIgnoreCase(hike.parking)) {
            parkingGroup.check(R.id.parkingNo);
        }

        setSpinnerSelection(difficultySpinner, hike.difficulty);
        setSpinnerSelection(weatherSpinner, hike.weather);
    }

    private void setSpinnerSelection(android.widget.Spinner spinner, String value) {
        if (value == null) return;
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter == null) return;

        int position = adapter.getPosition(value);
        if (position >= 0) {
            spinner.setSelection(position);
        }
    }

    private void saveUpdatedHike() {
        String name = nameInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String length = lengthInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String duration = durationInput.getText().toString().trim();
        String difficulty = (String) difficultySpinner.getSelectedItem();
        String weather = (String) weatherSpinner.getSelectedItem();

        int selectedId = parkingGroup.getCheckedRadioButtonId();
        String parking = "";
        if (selectedId != -1) {
            AppCompatRadioButton rb = findViewById(selectedId);
            parking = rb.getText().toString();
        }

        if (name.isEmpty() || location.isEmpty() || date.isEmpty()
                || parking.isEmpty() || length.isEmpty()
                || difficulty.isEmpty() || weather.isEmpty()
                || duration.isEmpty()) {

            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.updateHike(
                hikeId,
                name,
                location,
                date,
                parking,
                length,
                difficulty,
                description,
                weather,
                duration
        );

        if (success) {
            Toast.makeText(this, "Hike updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update hike", Toast.LENGTH_SHORT).show();
        }

        finish(); // back to details
    }
}
