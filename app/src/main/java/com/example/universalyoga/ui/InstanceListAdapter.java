package com.example.universalyoga.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import android.widget.CursorAdapter;
import android.database.Cursor;

import com.example.universalyoga.R;

/**
 * Adapter for displaying class instances in ListView.
 */
public class InstanceListAdapter extends CursorAdapter {

    public InstanceListAdapter(Context context, Cursor cursor) {
        super(context, cursor, 0);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return LayoutInflater.from(context).inflate(R.layout.item_instance, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView textDate = view.findViewById(R.id.textInstanceDate);
        TextView textTeacher = view.findViewById(R.id.textInstanceTeacher);
        TextView textComment = view.findViewById(R.id.textInstanceComment);

        String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
        String teacher = cursor.getString(cursor.getColumnIndexOrThrow("teacher"));
        String comment = cursor.getString(cursor.getColumnIndexOrThrow("comment"));

        textDate.setText(date);
        textTeacher.setText(teacher);
        textComment.setText(comment != null ? comment : "");
    }
}
