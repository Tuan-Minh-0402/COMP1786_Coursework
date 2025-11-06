package com.example.universalyoga.sync;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.universalyoga.db.DatabaseHelper;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import android.os.Handler;
import android.os.Looper;


import java.util.HashMap;
import java.util.Map;

/**
 * - Uploads all courses and instances to Firestore
 * - Downloads all Firestore records to SQLite
 */
public class FirestoreSyncManager {

    private static final String TAG = "FirestoreSync";
    private final FirebaseFirestore firestore;
    private final DatabaseHelper dbHelper;
    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isAutoSyncRunning = false;


    public FirestoreSyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.firestore = FirebaseFirestore.getInstance();
        this.dbHelper = DatabaseHelper.getInstance(this.context);
    }

    // ==========================================================
    // UPLOAD METHODS
    // ==========================================================

    /** Upload a single course to Firestore */
    public void uploadCourseToCloud(int id, String dayOfWeek, String time, int capacity,
                                    int duration, double price, String type,
                                    String description, String extraNote) {

        Map<String, Object> courseData = new HashMap<>();
        courseData.put("id", id);
        courseData.put("dayOfWeek", dayOfWeek);
        courseData.put("time", time);
        courseData.put("capacity", capacity);
        courseData.put("duration", duration);
        courseData.put("price", price);
        courseData.put("type", type);
        courseData.put("description", description);
        courseData.put("extraNote", extraNote);

        firestore.collection("courses")
                .document(String.valueOf(id))
                .set(courseData)
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "uploadCourseToCloud: Course " + id + " uploaded"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "uploadCourseToCloud: " + e.getMessage()));
    }

    public void uploadAllCourses() {
        Log.d(TAG, "uploadAllCourses: scanning local DB...");
        Cursor cursor = dbHelper.getAllCourses();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                String day = cursor.getString(cursor.getColumnIndexOrThrow("dayOfWeek"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
                int duration = cursor.getInt(cursor.getColumnIndexOrThrow("duration"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                String note = cursor.getString(cursor.getColumnIndexOrThrow("extraNote"));

                uploadCourseToCloud(id, day, time, capacity, duration, price, type, desc, note);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Log.d(TAG, "uploadAllCourses: no courses found.");
        }
    }

    public void uploadInstanceToCloud(int id, int courseId, String date,
                                      String teacher, String comment) {

        Map<String, Object> instanceData = new HashMap<>();
        instanceData.put("id", id);
        instanceData.put("courseLocalId", courseId);
        instanceData.put("date", date);
        instanceData.put("teacher", teacher);
        instanceData.put("comment", comment);
        instanceData.put("updatedAt", System.currentTimeMillis());

        firestore.collection("instances")
                .document(String.valueOf(id))
                .set(instanceData)
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "uploadInstanceToCloud: Instance " + id + " uploaded"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "uploadInstanceToCloud: " + e.getMessage()));
    }


    public void uploadAllInstances() {
        Log.d(TAG, "uploadAllInstances: scanning local DB for instances...");
        Cursor cursor = dbHelper.getInstancesForCourse(-1); // custom getAllInstances() if available
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
                int courseId = cursor.getInt(cursor.getColumnIndexOrThrow("courseId"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher"));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow("comment"));

                uploadInstanceToCloud(id, courseId, date, teacher, comment);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Log.d(TAG, "uploadAllInstances: no local instances to upload.");
        }
    }

    // ==========================================================
    // DOWNLOAD METHODS
    // ==========================================================


    public void downloadAllCourses() {
        Log.d(TAG, "downloadAllCourses: fetching from Firestore...");
        CollectionReference ref = firestore.collection("courses");
        ref.get().addOnSuccessListener(query -> {
            for (var doc : query.getDocuments()) {
                try {
                    int id = doc.getLong("id").intValue();
                    String day = doc.getString("dayOfWeek");
                    String time = doc.getString("time");
                    int capacity = doc.getLong("capacity").intValue();
                    int duration = doc.getLong("duration").intValue();
                    double price = doc.getDouble("price");
                    String type = doc.getString("type");
                    String desc = doc.getString("description");
                    String note = doc.getString("extraNote");

                    dbHelper.upsertCourseFromCloud(id, day, time, capacity, duration, price, type, desc, note);
                    Log.d(TAG, "downloadAllCourses: upserted course id=" + id + " type=" + type);
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing course: " + e.getMessage());
                }
            }
            Log.d(TAG, "downloadAllCourses: complete");
        }).addOnFailureListener(e ->
                Log.e(TAG, "downloadAllCourses: " + e.getMessage()));
    }


    public void downloadAllInstances() {
        Log.d(TAG, "downloadAllInstances: fetching from Firestore...");
        firestore.collection("instances").get().addOnSuccessListener(query -> {
            for (var doc : query.getDocuments()) {
                try {
                    int id = doc.getLong("id").intValue();
                    int courseId = doc.getLong("courseLocalId").intValue();
                    String date = doc.getString("date");
                    String teacher = doc.getString("teacher");
                    String comment = doc.getString("comment");

                    dbHelper.upsertInstanceFromCloud(id, courseId, date, teacher, comment);
                    Log.d(TAG, "downloadAllInstances: upserted instance id=" + id + " courseLocalId=" + courseId);
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing instance: " + e.getMessage());
                }
            }
            Log.d(TAG, "downloadAllInstances: complete");
        }).addOnFailureListener(e ->
                Log.e(TAG, "downloadAllInstances: " + e.getMessage()));
    }

    // ==========================================================
    // DELETE METHODS
    // ==========================================================

    public void deleteCourseFromCloud(int courseId) {
        firestore.collection("courses").document(String.valueOf(courseId))
                .delete()
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "Course " + courseId + " deleted from Firestore"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "Failed to delete course: " + e.getMessage()));
    }

    public void deleteInstanceFromCloud(int instanceId) {
        firestore.collection("instances").document(String.valueOf(instanceId))
                .delete()
                .addOnSuccessListener(aVoid ->
                        Log.d(TAG, "Instance " + instanceId + " deleted from Firestore"))
                .addOnFailureListener(e ->
                        Log.e(TAG, "Failed to delete instance: " + e.getMessage()));
    }



    // ==========================================================
    // AUTO-SYNC HANDLER
    // ==========================================================

    /** Download Firestore → SQLite, then Upload SQLite → Firestore */
    /**
     * Starts periodic auto sync between Firestore and local SQLite.
     * Downloads first, then uploads, every 60 seconds.
     */
    public void startAutomaticSync() {
        if (isAutoSyncRunning) {
            Log.d(TAG, "AutoSync already running, skipping duplicate start.");
            return;
        }

        isAutoSyncRunning = true;

        Runnable syncTask = new Runnable() {
            @Override
            public void run() {
                if (!isAutoSyncRunning) return;

                Log.d(TAG, " AutoSync triggered...");
                try {
                    // Download latest courses & instances
                    downloadAllCourses();
                    downloadAllInstances();

                    // Upload any local changes
                    uploadAllCourses();
                    uploadAllInstances();

                } catch (Exception e) {
                    Log.e(TAG, " AutoSync error: " + e.getMessage());
                }

                // Schedule again after 1 minute
                handler.postDelayed(this, 60_000);
            }
        };

        // Kick off the first sync immediately
        handler.post(syncTask);
        Log.d(TAG, "AutoSync started");
    }

    /**
     * Stops automatic sync and closes any open database handles safely.
     */
    public void close() {
        isAutoSyncRunning = false;
        handler.removeCallbacksAndMessages(null);

        if (dbHelper != null) {
            try {
                dbHelper.close();
                Log.d(TAG, "Local DB closed successfully");
            } catch (Exception e) {
                Log.e(TAG, " Error closing DB: " + e.getMessage());
            }
        }

        Log.d(TAG, " FirestoreSyncManager stopped");
    }


}
