package com.example.universalyoga.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;
import com.example.universalyoga.sync.FirestoreSyncManager;

import java.util.Calendar;

/**
 * Activity for adding a new Yoga class instance (linked to a course)
 */
public class AddInstanceActivity extends AppCompatActivity {

    private EditText editTextDate, editTextTeacher, editTextComment;
    private Button buttonSave, buttonCancel;

    private DatabaseHelper dbHelper;
    private FirestoreSyncManager syncManager;

    private int courseId = -1;  // Will be passed from InstanceListActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_instance);

        dbHelper = DatabaseHelper.getInstance(this);
        syncManager = new FirestoreSyncManager(this);

        editTextDate = findViewById(R.id.editTextDate);
        editTextTeacher = findViewById(R.id.editTextTeacher);
        editTextComment = findViewById(R.id.editTextComment);
        buttonSave = findViewById(R.id.buttonSaveInstance);
        buttonCancel = findViewById(R.id.buttonCancel);

        // Retrieve the selected course ID from the intent
        courseId = getIntent().getIntExtra("EXTRA_COURSE_ID", -1);
        if (courseId == -1) {
            Toast.makeText(this, "Error: Missing course information.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Setup date picker
        editTextDate.setOnClickListener(v -> showDatePicker());

        // Save new instance
        buttonSave.setOnClickListener(v -> saveInstance());

        // Cancel button
        buttonCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this,
                (DatePicker view, int selectedYear, int selectedMonth, int selectedDay) -> {
                    String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    editTextDate.setText(date);
                }, year, month, day);
        datePicker.show();
    }

    private void saveInstance() {
        String date = editTextDate.getText().toString().trim();
        String teacher = editTextTeacher.getText().toString().trim();
        String comment = editTextComment.getText().toString().trim();

        if (date.isEmpty() || teacher.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        long result = dbHelper.insertClassInstance(courseId, date, teacher, comment);
        if (result != -1) {
            Toast.makeText(this, "Instance added successfully!", Toast.LENGTH_SHORT).show();

            // Sync with Firestore cloud
            syncManager.uploadAllInstances();

            finish();
        } else {
            Toast.makeText(this, "Error saving instance.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (syncManager != null) syncManager.close();
    }
}
