package com.example.studyplanner;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {
    private static final String TAG = "CalendarAdapter";

    private List<CalendarDay> calendarDays = new ArrayList<>();
    private Context context;
    private OnDateSelectedListener listener;
    private Calendar selectedDate;

    public interface OnDateSelectedListener {
        void onDateSelected(Calendar selectedDate);
    }

    public CalendarAdapter(Context context, OnDateSelectedListener listener) {
        this.context = context;
        this.listener = listener;
        Log.d(TAG, "CalendarAdapter created");
    }

    public static class CalendarViewHolder extends RecyclerView.ViewHolder {
        TextView dayText;
        View taskIndicator;
        View itemView;

        public CalendarViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            dayText = itemView.findViewById(R.id.tvCalendarDay);
            taskIndicator = itemView.findViewById(R.id.taskIndicator);

            // Check if views are found
            if (dayText == null) {
                Log.e("CalendarViewHolder", "dayText (tvCalendarDay) not found in layout!");
            }
            if (taskIndicator == null) {
                Log.e("CalendarViewHolder", "taskIndicator not found in layout!");
            }
        }
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        try {
            View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
            Log.d(TAG, "Calendar day view created successfully");
            return new CalendarViewHolder(view);
        } catch (Exception e) {
            Log.e(TAG, "Error creating calendar day view", e);
            throw e;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        try {
            CalendarDay day = calendarDays.get(position);
            Log.d(TAG, "Binding day " + day.day + " at position " + position);

            // Set day number
            if (day.day == 0) {
                holder.dayText.setText("");
                holder.dayText.setEnabled(false);
                holder.taskIndicator.setVisibility(View.GONE);
                holder.itemView.setOnClickListener(null);
                holder.dayText.setBackgroundColor(Color.TRANSPARENT);
                Log.d(TAG, "Empty day at position " + position);
            } else {
                holder.dayText.setText(String.valueOf(day.day));
                holder.dayText.setEnabled(true);

                // Show task indicator if there are tasks
                if (day.taskCount > 0) {
                    holder.taskIndicator.setVisibility(View.VISIBLE);
                    Log.d(TAG, "Day " + day.day + " has " + day.taskCount + " tasks");

                    // Color code based on task types
                    if (day.hasOverdueTasks) {
                        holder.taskIndicator.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
                        Log.d(TAG, "Day " + day.day + " has overdue tasks - red indicator");
                    } else if (day.hasTodayTasks) {
                        holder.taskIndicator.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark));
                        Log.d(TAG, "Day " + day.day + " has today tasks - orange indicator");
                    } else {
                        holder.taskIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color));
                        Log.d(TAG, "Day " + day.day + " has upcoming tasks - blue indicator");
                    }
                } else {
                    holder.taskIndicator.setVisibility(View.GONE);
                }

                // Highlight today
                if (day.isToday) {
                    holder.dayText.setBackgroundResource(R.drawable.calendar_today_background);
                    holder.dayText.setTextColor(Color.WHITE);
                    Log.d(TAG, "Day " + day.day + " is today - highlighted");
                } else if (day.isSelected) {
                    holder.dayText.setBackgroundResource(R.drawable.calendar_selected_background);
                    holder.dayText.setTextColor(Color.WHITE);
                    Log.d(TAG, "Day " + day.day + " is selected - highlighted");
                } else if (day.isCurrentMonth) {
                    holder.dayText.setBackgroundResource(R.drawable.calendar_day_background);
                    holder.dayText.setTextColor(Color.BLACK);
                } else {
                    holder.dayText.setBackgroundResource(R.drawable.calendar_day_background);
                    holder.dayText.setTextColor(Color.GRAY);
                }

                // Set click listener
                holder.itemView.setOnClickListener(v -> {
                    Log.d(TAG, "Day " + day.day + " clicked!");

                    if (day.calendar != null && listener != null) {
                        Log.d(TAG, "Valid day clicked - calendar and listener available");

                        // Clear previous selection
                        clearSelection();

                        // Set new selection
                        day.isSelected = true;
                        selectedDate = day.calendar;
                        notifyDataSetChanged();

                        // Notify listener
                        listener.onDateSelected(day.calendar);
                        Log.d(TAG, "Date selected successfully: " + CalendarUtils.getDisplayDateString(day.calendar));

                    } else {
                        Log.e(TAG, "Cannot select day - calendar: " + (day.calendar != null) + ", listener: " + (listener != null));
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error binding calendar day at position " + position, e);
        }
    }

    @Override
    public int getItemCount() {
        Log.d(TAG, "Calendar has " + calendarDays.size() + " days");
        return calendarDays.size();
    }

    public void updateCalendar(Calendar month, List<Task> tasks) {
        Log.d(TAG, "Updating calendar for " + CalendarUtils.getMonthYearString(month) + " with " + tasks.size() + " tasks");

        try {
            calendarDays.clear();
            List<CalendarDay> newDays = CalendarUtils.getCalendarDays(month, tasks);
            calendarDays.addAll(newDays);

            Log.d(TAG, "Generated " + calendarDays.size() + " calendar days");

            notifyDataSetChanged();
            Log.d(TAG, "Calendar adapter notified of changes");

        } catch (Exception e) {
            Log.e(TAG, "Error updating calendar", e);
        }
    }

    private void clearSelection() {
        Log.d(TAG, "Clearing previous selection");
        for (CalendarDay day : calendarDays) {
            if (day.isSelected) {
                day.isSelected = false;
                Log.d(TAG, "Cleared selection for day " + day.day);
            }
        }
    }
}