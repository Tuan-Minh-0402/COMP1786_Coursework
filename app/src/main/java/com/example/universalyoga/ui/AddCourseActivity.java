package com.example.universalyoga.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;
import com.example.universalyoga.sync.FirestoreSyncManager;

public class AddCourseActivity extends AppCompatActivity {

    private EditText editTextDay, editTextTime, editTextCapacity, editTextDuration,
            editTextPrice, editTextDescription, editTextExtraNote;
    private Spinner spinnerType;
    private Button buttonSubmit;

    private DatabaseHelper dbHelper;
    private FirestoreSyncManager syncManager;

    private final String[] classTypes = {"Flow Yoga", "Aerial Yoga", "Family Yoga"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        // Initialize database and Firestore
        dbHelper = DatabaseHelper.getInstance(getApplicationContext());
        syncManager = new FirestoreSyncManager(getApplicationContext());

        // Bind views
        editTextDay = findViewById(R.id.editTextDay);
        editTextTime = findViewById(R.id.editTextTime);
        editTextCapacity = findViewById(R.id.editTextCapacity);
        editTextDuration = findViewById(R.id.editTextDuration);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextExtraNote = findViewById(R.id.editTextExtraNote);
        spinnerType = findViewById(R.id.spinnerType);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        // Setup spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, classTypes
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        // Button listener
        buttonSubmit.setOnClickListener(v -> saveCourse());
    }

    private void saveCourse() {
        String day = editTextDay.getText().toString().trim();
        String time = editTextTime.getText().toString().trim();
        String capacityStr = editTextCapacity.getText().toString().trim();
        String durationStr = editTextDuration.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();
        String description = editTextDescription.getText().toString().trim();
        String extraNote = editTextExtraNote.getText().toString().trim();

        if (day.isEmpty() || time.isEmpty() || capacityStr.isEmpty()
                || durationStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityStr);
            int duration = Integer.parseInt(durationStr);
            double price = Double.parseDouble(priceStr);

            long rowId = dbHelper.insertCourse(day, time, capacity, duration, price, type, description, extraNote);

            if (rowId != -1) {
                Toast.makeText(this, "Course saved locally!", Toast.LENGTH_SHORT).show();

                // Optional: Upload to Firebase
                syncManager.uploadAllCourses();

                clearForm();
            } else {
                Toast.makeText(this, "Error saving course.", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for capacity, duration, and price.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editTextDay.setText("");
        editTextTime.setText("");
        editTextCapacity.setText("");
        editTextDuration.setText("");
        editTextPrice.setText("");
        editTextDescription.setText("");
        editTextExtraNote.setText("");
        spinnerType.setSelection(0);
    }
}
