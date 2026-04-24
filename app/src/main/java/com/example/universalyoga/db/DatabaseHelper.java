package com.example.universalyoga.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


/**
 * SQLite Database Helper for Universal Yoga Admin App
 * Supports both local CRUD and Firebase sync.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "UniversalYoga.db";
    public static final int DATABASE_VERSION = 2;

    // ===== TABLE: YogaCourse =====
    public static final String TABLE_COURSE = "YogaCourse";
    public static final String COLUMN_COURSE_ID = "_id";
    public static final String COLUMN_DAY = "dayOfWeek";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_CAPACITY = "capacity";
    public static final String COLUMN_DURATION = "duration";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_EXTRANOTE = "extraNote";

    // ===== TABLE: YogaClassInstance =====
    public static final String TABLE_INSTANCE = "YogaClassInstance";
    public static final String COLUMN_INSTANCE_ID = "_id"; // ✅ SQLite standard name
    public static final String COLUMN_INSTANCE_COURSE_ID = "courseId";
    public static final String COLUMN_INSTANCE_DATE = "date";
    public static final String COLUMN_INSTANCE_TEACHER = "teacher";
    public static final String COLUMN_INSTANCE_COMMENT = "comment";

    // ===== Singleton pattern =====
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Course Table
        String CREATE_COURSE_TABLE = "CREATE TABLE " + TABLE_COURSE + " (" +
                COLUMN_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_DAY + " TEXT NOT NULL, " +
                COLUMN_TIME + " TEXT NOT NULL, " +
                COLUMN_CAPACITY + " INTEGER NOT NULL, " +
                COLUMN_DURATION + " INTEGER NOT NULL, " +
                COLUMN_PRICE + " REAL NOT NULL, " +
                COLUMN_TYPE + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_EXTRANOTE + " TEXT)";
        db.execSQL(CREATE_COURSE_TABLE);

        // Create Instance Table
        String CREATE_INSTANCE_TABLE = "CREATE TABLE " + TABLE_INSTANCE + " (" +
                COLUMN_INSTANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_INSTANCE_COURSE_ID + " INTEGER NOT NULL, " +
                COLUMN_INSTANCE_DATE + " TEXT NOT NULL, " +
                COLUMN_INSTANCE_TEACHER + " TEXT NOT NULL, " +
                COLUMN_INSTANCE_COMMENT + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_INSTANCE_COURSE_ID + ") REFERENCES " +
                TABLE_COURSE + "(" + COLUMN_COURSE_ID + ") ON DELETE CASCADE)";
        db.execSQL(CREATE_INSTANCE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSTANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSE);
        onCreate(db);
    }

    // ==========================================================
    // COURSE METHODS
    // ==========================================================

    public long insertCourse(String day, String time, int capacity, int duration, double price,
                             String type, String description, String extraNote) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_DAY, day);
        v.put(COLUMN_TIME, time);
        v.put(COLUMN_CAPACITY, capacity);
        v.put(COLUMN_DURATION, duration);
        v.put(COLUMN_PRICE, price);
        v.put(COLUMN_TYPE, type);
        v.put(COLUMN_DESCRIPTION, description);
        v.put(COLUMN_EXTRANOTE, extraNote);
        long result = db.insert(TABLE_COURSE, null, v);
        db.close();
        return result;
    }

    public Cursor getAllCourses() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_COURSE, null);
    }

    public String getCourseDayOfWeekById(int courseId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_COURSE,
                new String[]{COLUMN_DAY},
                COLUMN_COURSE_ID + "=?",
                new String[]{String.valueOf(courseId)},
                null, null, null);

        String courseDay = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                courseDay = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAY));
            }
            cursor.close();
        }
        return courseDay;
    }

    public void deleteCourse(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_COURSE, COLUMN_COURSE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ==========================================================
    // INSTANCE METHODS
    // ==========================================================

    public long insertClassInstance(int courseId, String date, String teacher, String comment) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_INSTANCE_COURSE_ID, courseId);
        v.put(COLUMN_INSTANCE_DATE, date);
        v.put(COLUMN_INSTANCE_TEACHER, teacher);
        v.put(COLUMN_INSTANCE_COMMENT, comment);
        long result = db.insert(TABLE_INSTANCE, null, v);
        db.close();
        return result;
    }


    public Cursor getInstancesForCourse(int courseId) {
        SQLiteDatabase db = getReadableDatabase();
        if (courseId == -1) {
            // Used by FirestoreSyncManager for all instances
            return db.rawQuery("SELECT * FROM " + TABLE_INSTANCE, null);
        } else {
            return db.query(TABLE_INSTANCE, null,
                    COLUMN_INSTANCE_COURSE_ID + "=?",
                    new String[]{String.valueOf(courseId)},
                    null, null, COLUMN_INSTANCE_DATE + " ASC");
        }
    }


    public Cursor getInstanceById(int instanceId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_INSTANCE, null,
                COLUMN_INSTANCE_ID + "=?",
                new String[]{String.valueOf(instanceId)},
                null, null, null);
    }

    public int updateClassInstance(int instanceId, String date, String teacher, String comment) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_INSTANCE_DATE, date);
        v.put(COLUMN_INSTANCE_TEACHER, teacher);
        v.put(COLUMN_INSTANCE_COMMENT, comment);
        int result = db.update(TABLE_INSTANCE, v, COLUMN_INSTANCE_ID + "=?",
                new String[]{String.valueOf(instanceId)});
        db.close();
        return result;
    }

    public void deleteInstance(int instanceId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_INSTANCE, COLUMN_INSTANCE_ID + "=?", new String[]{String.valueOf(instanceId)});
        db.close();
    }

    // ==========================================================
    // SEARCH METHODS
    // ==========================================================

    public Cursor searchInstancesByTeacherPrefix(String prefix) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT i." + COLUMN_INSTANCE_ID + " AS _id, i." + COLUMN_INSTANCE_DATE + ", " +
                "i." + COLUMN_INSTANCE_TEACHER + ", i." + COLUMN_INSTANCE_COMMENT + ", " +
                "i." + COLUMN_INSTANCE_COURSE_ID + ", c." + COLUMN_TYPE + ", c." + COLUMN_DAY + ", c." + COLUMN_TIME +
                " FROM " + TABLE_INSTANCE + " i INNER JOIN " + TABLE_COURSE + " c" +
                " ON i." + COLUMN_INSTANCE_COURSE_ID + " = c." + COLUMN_COURSE_ID +
                " WHERE LOWER(i." + COLUMN_INSTANCE_TEACHER + ") LIKE ? " +
                " ORDER BY i." + COLUMN_INSTANCE_DATE + " ASC";
        String like = prefix == null ? "" : prefix.toLowerCase() + "%";
        return db.rawQuery(sql, new String[]{like});
    }

    public Cursor searchInstancesByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT i." + COLUMN_INSTANCE_ID + " AS _id, i." + COLUMN_INSTANCE_DATE + ", " +
                "i." + COLUMN_INSTANCE_TEACHER + ", i." + COLUMN_INSTANCE_COMMENT + ", " +
                "i." + COLUMN_INSTANCE_COURSE_ID + ", c." + COLUMN_TYPE + ", c." + COLUMN_DAY + ", c." + COLUMN_TIME +
                " FROM " + TABLE_INSTANCE + " i INNER JOIN " + TABLE_COURSE + " c" +
                " ON i." + COLUMN_INSTANCE_COURSE_ID + " = c." + COLUMN_COURSE_ID +
                " WHERE i." + COLUMN_INSTANCE_DATE + " = ? " +
                " ORDER BY i." + COLUMN_INSTANCE_DATE + " ASC";
        return db.rawQuery(sql, new String[]{date});
    }

    public Cursor searchInstancesByCourseDay(String dayOfWeek) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT i." + COLUMN_INSTANCE_ID + " AS _id, i." + COLUMN_INSTANCE_DATE + ", " +
                "i." + COLUMN_INSTANCE_TEACHER + ", i." + COLUMN_INSTANCE_COMMENT + ", " +
                "i." + COLUMN_INSTANCE_COURSE_ID + ", c." + COLUMN_TYPE + ", c." + COLUMN_DAY + ", c." + COLUMN_TIME +
                " FROM " + TABLE_INSTANCE + " i INNER JOIN " + TABLE_COURSE + " c" +
                " ON i." + COLUMN_INSTANCE_COURSE_ID + " = c." + COLUMN_COURSE_ID +
                " WHERE LOWER(c." + COLUMN_DAY + ") = ? " +
                " ORDER BY i." + COLUMN_INSTANCE_DATE + " ASC";
        return db.rawQuery(sql, new String[]{dayOfWeek == null ? "" : dayOfWeek.toLowerCase()});
    }

    // ==========================================================
    // FIREBASE UPSERT METHODS
    // ==========================================================

    public void upsertCourseFromCloud(int id, String day, String time, int capacity, int duration,
                                      double price, String type, String description, String extraNote) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_COURSE_ID, id);
        v.put(COLUMN_DAY, day);
        v.put(COLUMN_TIME, time);
        v.put(COLUMN_CAPACITY, capacity);
        v.put(COLUMN_DURATION, duration);
        v.put(COLUMN_PRICE, price);
        v.put(COLUMN_TYPE, type);
        v.put(COLUMN_DESCRIPTION, description);
        v.put(COLUMN_EXTRANOTE, extraNote);

        int rows = db.update(TABLE_COURSE, v, COLUMN_COURSE_ID + "=?",
                new String[]{String.valueOf(id)});
        if (rows == 0) db.insert(TABLE_COURSE, null, v);
        db.close();
    }

    public void upsertInstanceFromCloud(int id, int courseId, String date, String teacher, String comment) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_INSTANCE_ID, id);
        v.put(COLUMN_INSTANCE_COURSE_ID, courseId);
        v.put(COLUMN_INSTANCE_DATE, date);
        v.put(COLUMN_INSTANCE_TEACHER, teacher);
        v.put(COLUMN_INSTANCE_COMMENT, comment);

        db.insertWithOnConflict(TABLE_INSTANCE, null, v, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // ==========================================================
    // CLEANUP
    // ==========================================================
    @Override
    public synchronized void close() {
        super.close();
    }
}
