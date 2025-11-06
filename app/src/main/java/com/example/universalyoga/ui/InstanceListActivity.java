package com.example.universalyoga.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;
import com.example.universalyoga.sync.FirestoreSyncManager;

public class InstanceListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private FirestoreSyncManager syncManager;
    private ListView listViewInstances;
    private TextView textEmptyInstances;
    private Button buttonAddInstance;

    private int courseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instance_list);

        dbHelper = DatabaseHelper.getInstance(this);
        syncManager = new FirestoreSyncManager(this);

        listViewInstances = findViewById(R.id.listViewInstances);
        textEmptyInstances = findViewById(R.id.textEmptyInstances);
        buttonAddInstance = findViewById(R.id.buttonAddInstance);

        // Get course ID from intent
        courseId = getIntent().getIntExtra("EXTRA_COURSE_ID", -1);

        // Load instances for the selected course
        loadInstances(courseId);

        // Add Instance button
        buttonAddInstance.setOnClickListener(v -> {
            Intent intent = new Intent(InstanceListActivity.this, AddInstanceActivity.class);
            intent.putExtra("EXTRA_COURSE_ID", courseId);
            startActivity(intent);
        });

        // Click on instance → edit
        listViewInstances.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            Intent intent = new Intent(InstanceListActivity.this, EditInstanceActivity.class);
            intent.putExtra("EXTRA_INSTANCE_ID", (int) id);
            intent.putExtra("EXTRA_COURSE_ID", courseId);
            startActivity(intent);
        });

        // Long click on instance → delete
        listViewInstances.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(InstanceListActivity.this)
                    .setTitle("Delete Instance")
                    .setMessage("Are you sure you want to delete this class session?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Delete from local DB
                        dbHelper.deleteInstance((int) id);

                        // Delete from Firestore too
                        if (syncManager != null) {
                            syncManager.deleteInstanceFromCloud((int) id);
                        }

                        Toast.makeText(this, "Instance deleted.", Toast.LENGTH_SHORT).show();

                        // Refresh the list
                        loadInstances(courseId);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true; // consume the long click
        });


        // Background sync
        syncManager.startAutomaticSync();
    }

    private void loadInstances(int courseId) {
        Cursor cursor = dbHelper.getInstancesForCourse(courseId);
        if (cursor == null || cursor.getCount() == 0) {
            listViewInstances.setVisibility(View.GONE);
            textEmptyInstances.setVisibility(View.VISIBLE);
            return;
        }

        String[] fromColumns = {"date", "teacher", "comment"};
        int[] toViews = {R.id.textInstanceDate, R.id.textInstanceTeacher, R.id.textInstanceComment};

        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                R.layout.item_instance,
                cursor,
                fromColumns,
                toViews,
                0
        );

        listViewInstances.setAdapter(adapter);
        textEmptyInstances.setVisibility(View.GONE);
        listViewInstances.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInstances(courseId); // reload after add/edit
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (syncManager != null) syncManager.close();
    }
}
