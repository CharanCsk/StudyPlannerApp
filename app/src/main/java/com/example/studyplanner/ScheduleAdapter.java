package com.example.studyplanner;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private static final String TAG = "ScheduleAdapter";
    private List<ScheduledStudySession> scheduledSessions;
    private Map<Long, Task> taskMap;
    private AppDatabase db;

    public ScheduleAdapter(Context context, List<ScheduledStudySession> scheduledSessions, Map<Long, Task> taskMap) {
        this.scheduledSessions = scheduledSessions != null ? scheduledSessions : new ArrayList<>();
        this.taskMap = taskMap != null ? taskMap : new HashMap<>();
        Log.d(TAG, "Adapter created with " + this.scheduledSessions.size() + " sessions and " + this.taskMap.size() + " tasks in map.");
    }

    public ScheduleAdapter(Context context) {
        this.scheduledSessions = new ArrayList<>();
        this.taskMap = new HashMap<>();
        this.db = AppDatabase.getInstance(context);
        Log.d(TAG, "Adapter created. Will fetch tasks on demand.");
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_scheduled_session, parent, false);
        Log.d(TAG, "onCreateViewHolder: Inflated item_scheduled_session");
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        if (scheduledSessions == null || scheduledSessions.isEmpty() || position >= scheduledSessions.size()) {
            Log.w(TAG, "onBindViewHolder: scheduledSessions is null, empty, or position is out of bounds.");
            return;
        }
        ScheduledStudySession session = scheduledSessions.get(position);

        // Set day and time separately
        holder.dayTextView.setText(session.day);
        holder.timeTextView.setText(session.startTime + " - " + session.endTime);

        // Set task title
        if (taskMap != null && taskMap.containsKey(session.taskId)) {
            Task task = taskMap.get(session.taskId);
            if (task != null) {
                holder.taskTitleTextView.setText(task.title);
                Log.d(TAG, "Binding session for: " + task.title + " on " + session.day);
            } else {
                holder.taskTitleTextView.setText("Task details not found");
                Log.w(TAG, "Task with ID " + session.taskId + " is null in taskMap");
            }
        } else if (db != null) {
            new Thread(() -> {
                Task task = db.taskDao().getTaskById(session.taskId);
                holder.itemView.post(() -> {
                    if (task != null) {
                        holder.taskTitleTextView.setText(task.title);
                        Log.d(TAG, "Binding session (DB fetch) for: " + task.title + " on " + session.day);
                    } else {
                        holder.taskTitleTextView.setText("Task not found (ID: " + session.taskId + ")");
                        Log.w(TAG, "Task with ID " + session.taskId + " not found in DB");
                    }
                });
            }).start();
        } else {
            holder.taskTitleTextView.setText("Task ID: " + session.taskId);
            Log.w(TAG, "TaskMap is null or task ID " + session.taskId + " not found. DB instance also null.");
        }
    }

    @Override
    public int getItemCount() {
        int count = scheduledSessions != null ? scheduledSessions.size() : 0;
        Log.d(TAG, "getItemCount: " + count);
        return count;
    }

    public void setData(List<ScheduledStudySession> newSessions, Map<Long, Task> newTaskMap) {
        this.scheduledSessions.clear();
        if (newSessions != null) {
            this.scheduledSessions.addAll(newSessions);
        }
        if (newTaskMap != null) {
            this.taskMap = newTaskMap;
        } else {
            this.taskMap.clear();
        }
        Log.d(TAG, "setData: New data set. Sessions: " + this.scheduledSessions.size() + ", Tasks in map: " + (this.taskMap != null ? this.taskMap.size() : "null"));
        notifyDataSetChanged();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitleTextView, dayTextView, timeTextView;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitleTextView = itemView.findViewById(R.id.textViewTaskTitle);
            dayTextView = itemView.findViewById(R.id.textViewDay);
            timeTextView = itemView.findViewById(R.id.textViewTime);
        }
    }
}
