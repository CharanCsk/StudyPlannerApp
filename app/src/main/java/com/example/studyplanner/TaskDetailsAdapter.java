package com.example.studyplanner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TaskDetailsAdapter extends RecyclerView.Adapter<TaskDetailsAdapter.TaskDetailViewHolder> {

    private List<Task> tasks = new ArrayList<>();
    private Context context;

    public TaskDetailsAdapter(Context context) {
        this.context = context;
    }

    public static class TaskDetailViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle, taskSubject, taskTime, taskDuration, taskStatus;

        public TaskDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.taskDetailTitle);
            taskSubject = itemView.findViewById(R.id.taskDetailSubject);
            taskTime = itemView.findViewById(R.id.taskDetailTime);
            taskDuration = itemView.findViewById(R.id.taskDetailDuration);
            taskStatus = itemView.findViewById(R.id.taskDetailStatus);
        }
    }

    @NonNull
    @Override
    public TaskDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task_detail, parent, false);
        return new TaskDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskDetailViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.taskTitle.setText("📝 " + task.title);
        holder.taskSubject.setText("📚 " + task.subject);

        // Extract time from dueDate (format: "yyyy-MM-dd HH:mm" or just "yyyy-MM-dd")
        String timeOnly = "No time set";
        if (task.dueDate != null && task.dueDate.contains(" ")) {
            String[] parts = task.dueDate.split(" ");
            if (parts.length >= 2) {
                timeOnly = parts[1];
            }
        } else if (task.dueTime != null && !task.dueTime.isEmpty()) {
            // Use dueTime field if available
            timeOnly = task.dueTime;
        }
        holder.taskTime.setText("⏰ Due: " + timeOnly);

        holder.taskDuration.setText("🕒 Duration: " + task.durationMinutes + " minutes");

        // Status indicator
        if (task.isCompleted) {
            holder.taskStatus.setText("✅ Completed");
            holder.taskStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.taskStatus.setText("⏳ Pending");
            holder.taskStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks.clear();
        this.tasks.addAll(newTasks);
        notifyDataSetChanged();
    }
}