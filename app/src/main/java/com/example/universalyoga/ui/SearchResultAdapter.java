package com.example.universalyoga.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;

import com.example.universalyoga.R;
import com.example.universalyoga.db.DatabaseHelper;

/**
 * Adapter to display search results (instances joined with course info).
 */
public class SearchResultAdapter extends CursorAdapter {

    private final LayoutInflater inflater;

    public SearchResultAdapter(Context context, Cursor c) {
        super(context, c, 0);
        inflater = LayoutInflater.from(context);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return inflater.inflate(R.layout.item_search_result, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView textDate = view.findViewById(R.id.textDate);
        TextView textTeacher = view.findViewById(R.id.textTeacher);
        TextView textComment = view.findViewById(R.id.textComment);

        // Safe column lookups (will throw if missing - that's intended so you can fix SQL)
        String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_DATE));
        String teacher = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_TEACHER));
        String comment = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_COMMENT));
        String courseType = "";
        // course type might be present as "type" or DatabaseHelper.COLUMN_TYPE
        int idxType = cursor.getColumnIndex("type");
        if (idxType == -1) idxType = cursor.getColumnIndex(DatabaseHelper.COLUMN_TYPE);
        if (idxType != -1) courseType = cursor.getString(idxType);

        // Compose a single-title line if you want: "CourseType — Teacher — Date"
        String title = courseType.isEmpty() ? (teacher + " — " + date) : (courseType + " — " + teacher + " — " + date);

        textDate.setText(date);
        textTeacher.setText(title);
        textComment.setText(comment != null ? comment : "");

        // When user taps the row, open EditInstanceActivity
        final int instanceId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_ID));
        final int courseId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_COURSE_ID));

        view.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditInstanceActivity.class);
            intent.putExtra("EXTRA_INSTANCE_ID", instanceId);
            intent.putExtra("EXTRA_COURSE_ID", courseId);
            context.startActivity(intent);
        });
    }
}
