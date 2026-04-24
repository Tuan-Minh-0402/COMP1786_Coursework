package com.example.universalyoga.ui;

import android.app.DatePickerDialog;
import android.database.Cursor;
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
import java.util.Date;
import java.util.Locale;
import java.text.SimpleDateFormat;
/**
 * Activity for editing an existing class instance.
 */
public class EditInstanceActivity extends AppCompatActivity {

    private EditText editTextDate, editTextTeacher, editTextComment;
    private Button buttonUpdate, buttonCancel;

    private DatabaseHelper dbHelper;
    private FirestoreSyncManager syncManager;

    private int instanceId = -1;
    private int courseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_instance);

        dbHelper = DatabaseHelper.getInstance(this);
        syncManager = new FirestoreSyncManager(this);

        editTextDate = findViewById(R.id.editTextDate);
        editTextTeacher = findViewById(R.id.editTextTeacher);
        editTextComment = findViewById(R.id.editTextComment);
        buttonUpdate = findViewById(R.id.buttonUpdateInstance);
        buttonCancel = findViewById(R.id.buttonCancel);

        // Get IDs passed from InstanceListActivity
        instanceId = getIntent().getIntExtra("EXTRA_INSTANCE_ID", -1);
        courseId = getIntent().getIntExtra("EXTRA_COURSE_ID", -1);

        // Load instance details
        loadInstanceDetails();

        // Date picker dialog
        editTextDate.setOnClickListener(v -> showDatePicker());

        // Save changes
        buttonUpdate.setOnClickListener(v -> updateInstance());

        // Cancel and go back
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

    private void loadInstanceDetails() {
        Cursor cursor = dbHelper.getInstanceById(instanceId);
        if (cursor != null && cursor.moveToFirst()) {
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            String teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher"));
            String comment = cursor.getString(cursor.getColumnIndexOrThrow("comment"));

            editTextDate.setText(date);
            editTextTeacher.setText(teacher);
            editTextComment.setText(comment);

            cursor.close();
        } else {
            Toast.makeText(this, "Instance not found!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateInstance() {
        String date = editTextDate.getText().toString().trim();
        String teacher = editTextTeacher.getText().toString().trim();
        String comment = editTextComment.getText().toString().trim();

        if (date.isEmpty() || teacher.isEmpty()) {
            Toast.makeText(this, "Please fill in date and teacher.", Toast.LENGTH_SHORT).show();
            return;
        }

        String courseDay = dbHelper.getCourseDayOfWeekById(courseId);
        if (courseDay == null || courseDay.trim().isEmpty()) {
            Toast.makeText(this, "Cannot validate date because course day was not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        String instanceWeekDay = getWeekDayFromDate(date);
        if (instanceWeekDay == null) {
            Toast.makeText(this, "Invalid date format. Please select a valid date.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!instanceWeekDay.equalsIgnoreCase(courseDay.trim())) {
            String message = "Selected date must be a " + courseDay.trim() + " because this course runs on " + courseDay.trim() + ".";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }


        int result = dbHelper.updateClassInstance(instanceId, date, teacher, comment);
        if (result > 0) {
            Toast.makeText(this, "Instance updated successfully!", Toast.LENGTH_SHORT).show();

            // Sync with Firestore
            syncManager.uploadAllInstances();

            finish();
        } else {
            Toast.makeText(this, "Error updating instance.", Toast.LENGTH_SHORT).show();
        }
    }

    private String getWeekDayFromDate(String dateString) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
            parser.setLenient(false);
            Date parsedDate = parser.parse(dateString);
            if (parsedDate == null) return null;
            SimpleDateFormat dayFormatter = new SimpleDateFormat("EEEE", Locale.ENGLISH);
            return dayFormatter.format(parsedDate);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (syncManager != null) syncManager.close();
    }
}
