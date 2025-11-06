package com.example.universalyoga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.sync.FirestoreSyncManager;
import com.example.universalyoga.ui.AddCourseActivity;
import com.example.universalyoga.ui.CourseListActivity;
import com.example.universalyoga.ui.SearchActivity;

public class MainActivity extends AppCompatActivity {

    private Button buttonAddCourse, buttonViewCourses, buttonSearch;
    private FirestoreSyncManager syncManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonAddCourse = findViewById(R.id.buttonAddCourse);
        buttonViewCourses = findViewById(R.id.buttonViewCourses);
        buttonSearch = findViewById(R.id.buttonSearch);

        // FirestoreSyncManager: auto-sync on launch
        syncManager = new FirestoreSyncManager(this);
        syncManager.startAutomaticSync();

        // Navigate to Add Course screen
        buttonAddCourse.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddCourseActivity.class)));

        // Navigate to Course List
        buttonViewCourses.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CourseListActivity.class)));

        // Navigate to Search Activity
        buttonSearch.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SearchActivity.class)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (syncManager != null) {
            syncManager.close();
        }
    }
}
