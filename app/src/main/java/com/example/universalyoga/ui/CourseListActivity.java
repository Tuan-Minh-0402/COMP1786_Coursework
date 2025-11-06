package com.example.universalyoga.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import android.app.AlertDialog;



import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;
import com.example.universalyoga.sync.FirestoreSyncManager;

public class CourseListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private FirestoreSyncManager syncManager;
    private ListView listViewCourses;
    private Button buttonAddCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        dbHelper = DatabaseHelper.getInstance(this);
        syncManager = new FirestoreSyncManager(this);

        listViewCourses = findViewById(R.id.listViewCourses);
        buttonAddCourse = findViewById(R.id.buttonAddCourse);

        // Automatically sync when viewing the list
        syncManager.startAutomaticSync();

        // Load course list
        loadCourses();

        // Add Course button → go to AddCourseActivity
        buttonAddCourse.setOnClickListener(v ->
                startActivity(new Intent(CourseListActivity.this, AddCourseActivity.class)));

        // On course tap → open instance list for that course
        listViewCourses.setOnItemClickListener((AdapterView<?> parent, android.view.View view, int position, long id) -> {
            Intent intent = new Intent(CourseListActivity.this, InstanceListActivity.class);
            intent.putExtra("EXTRA_COURSE_ID", (int) id);
            startActivity(intent);
        });

        listViewCourses.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(CourseListActivity.this)
                    .setTitle("Delete Course")
                    .setMessage("Are you sure you want to delete this course?\nAll related class instances will also be deleted.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Delete from local DB
                        dbHelper.deleteCourse((int) id);

                        // Delete from Firestore too
                        if (syncManager != null) {
                            syncManager.deleteCourseFromCloud((int) id);
                        }

                        Toast.makeText(this, "Course deleted.", Toast.LENGTH_SHORT).show();

                        // Refresh the list
                        loadCourses();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true; // consume the long click
        });

    }

    private void loadCourses() {
        Cursor cursor = dbHelper.getAllCourses();
        if (cursor == null || cursor.getCount() == 0) {
            Toast.makeText(this, "No courses found. Please add one.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] fromColumns = {"type", "dayOfWeek", "time"};
        int[] toViews = {R.id.textCourseType, R.id.textCourseDay, R.id.textCourseTime};

        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                R.layout.item_course,
                cursor,
                fromColumns,
                toViews,
                0
        );

        listViewCourses.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourses(); // refresh list after returning
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (syncManager != null) syncManager.close();
    }
}
