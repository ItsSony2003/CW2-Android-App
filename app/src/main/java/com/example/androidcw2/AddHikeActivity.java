package com.example.androidcw2;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;

public class AddHikeActivity extends AppCompatActivity {

    TextInputEditText nameInput, locationInput, dateInput, lengthInput;
    TextInputEditText descriptionInput, durationInput;
    Spinner difficultySpinner, weatherSpinner;
    RadioGroup parkingGroup;
    Button btnSave, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_hike);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Text inputs
        nameInput = findViewById(R.id.inputName);
        locationInput = findViewById(R.id.inputLocation);
        dateInput = findViewById(R.id.inputDate);
        lengthInput = findViewById(R.id.inputLength);
        descriptionInput = findViewById(R.id.inputDescription);
        durationInput = findViewById(R.id.inputDuration);

        // Spinner + RadioGroup
        difficultySpinner = findViewById(R.id.spinnerDifficulty);
        weatherSpinner = findViewById(R.id.spinnerWeather);
        parkingGroup = findViewById(R.id.radioParking);

        // Buttons
        btnSave = findViewById(R.id.btnSaveHike);
        btnCancel = findViewById(R.id.btnCancel);

        setupDifficultySpinner();
        setupWeatherSpinner();
        setupDatePicker();

        // Example: handle save click later
        btnSave.setOnClickListener(v -> saveHike());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupDifficultySpinner() {
        // You can put these in strings.xml later if you want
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
                    AddHikeActivity.this,
                    (view, y, m, d) -> {
                        // Month is 0-based → add 1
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

    private void saveHike() {
        String name = nameInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String length = lengthInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String duration = durationInput.getText().toString().trim();

        String difficulty = difficultySpinner.getSelectedItem().toString();
        String weather = weatherSpinner.getSelectedItem().toString();

        int selectedId = parkingGroup.getCheckedRadioButtonId();
        String parking = "";
        if (selectedId != -1) {
            AppCompatRadioButton rb = findViewById(selectedId);
            parking = rb.getText().toString();
        }

        // Validation
        if (name.isEmpty() || location.isEmpty() || date.isEmpty() ||
                parking.isEmpty() || length.isEmpty() || difficulty.isEmpty() ||
                weather.isEmpty() || duration.isEmpty()) {

            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Use your existing DB class
        HikeDatabase db = new HikeDatabase(this);
        db.addHike(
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

        // HikeDatabase already shows success Toast internally
        finish();
    }
}