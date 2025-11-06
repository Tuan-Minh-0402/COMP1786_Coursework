package com.example.universalyoga.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.universalyoga.R;

import java.util.List;
import java.util.Map;

/**
 * Adapter for displaying a list of Yoga courses in a ListView.
 * Compatible with item_course.xml layout.
 */
public class CourseListAdapter extends BaseAdapter {

    private final Context context;
    private final List<Map<String, String>> courseList;  // Each course is stored as a map of {type, day, time}

    public CourseListAdapter(Context context, List<Map<String, String>> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @Override
    public int getCount() {
        return courseList.size();
    }

    @Override
    public Object getItem(int position) {
        return courseList.get(position);
    }

    @Override
    public long getItemId(int position) {
        // Using position as ID since list items are not database rows
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_course, parent, false);
            holder = new ViewHolder();
            holder.textCourseType = convertView.findViewById(R.id.textCourseType);
            holder.textCourseDay = convertView.findViewById(R.id.textCourseDay);
            holder.textCourseTime = convertView.findViewById(R.id.textCourseTime);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Get course data
        Map<String, String> course = courseList.get(position);

        // Bind data to UI
        holder.textCourseType.setText(course.getOrDefault("type", "Unknown Type"));
        holder.textCourseDay.setText("Day: " + course.getOrDefault("dayOfWeek", "N/A"));
        holder.textCourseTime.setText("Time: " + course.getOrDefault("time", "N/A"));

        return convertView;
    }

    private static class ViewHolder {
        TextView textCourseType;
        TextView textCourseDay;
        TextView textCourseTime;
    }
}
