package com.example.universalyoga.ui;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;

/**
 * SearchActivity
 * Allows searching across all Yoga class instances by:
 * - Teacher prefix
 * - Date
 * - Course day
 */
public class SearchActivity extends AppCompatActivity {

    private EditText editTextSearch;
    private Button buttonSearchTeacher, buttonSearchDate, buttonSearchDay;
    private ListView listViewResults;

    private DatabaseHelper dbHelper;
    private SearchResultAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        dbHelper = DatabaseHelper.getInstance(this);

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonSearchTeacher = findViewById(R.id.buttonSearchTeacher);
        buttonSearchDate = findViewById(R.id.buttonSearchDate);
        buttonSearchDay = findViewById(R.id.buttonSearchDay);
        listViewResults = findViewById(R.id.listViewResults);

        // Use custom adapter
        adapter = new SearchResultAdapter(this, null);
        listViewResults.setAdapter(adapter);

        // Search by teacher
        buttonSearchTeacher.setOnClickListener(v -> {
            String query = editTextSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Enter teacher name", Toast.LENGTH_SHORT).show();
                return;
            }
            performSearch("teacher", query);
        });

        // Search by date (e.g., "7/11/2025")
        buttonSearchDate.setOnClickListener(v -> {
            String query = editTextSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Enter date (e.g. 7/11/2025)", Toast.LENGTH_SHORT).show();
                return;
            }
            performSearch("date", query);
        });

        // Search by course day (e.g., "Monday")
        buttonSearchDay.setOnClickListener(v -> {
            String query = editTextSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Enter weekday (e.g. Monday)", Toast.LENGTH_SHORT).show();
                return;
            }
            performSearch("day", query);
        });
    }

    private void performSearch(String type, String query) {
        Cursor cursor = null;

        switch (type) {
            case "teacher":
                cursor = dbHelper.searchInstancesByTeacherPrefix(query);
                break;
            case "date":
                cursor = dbHelper.searchInstancesByDate(query);
                break;
            case "day":
                cursor = dbHelper.searchInstancesByCourseDay(query);
                break;
        }

        if (cursor != null && cursor.getCount() > 0) {
            adapter.changeCursor(cursor);
            Toast.makeText(this, "Found " + cursor.getCount() + " result(s)", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No matches found.", Toast.LENGTH_SHORT).show();
            adapter.changeCursor(null);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter != null && adapter.getCursor() != null) {
            adapter.getCursor().close();
        }
    }
}
