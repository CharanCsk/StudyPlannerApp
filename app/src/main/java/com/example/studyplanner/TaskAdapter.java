package com.example.studyplanner;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.WorkManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> taskList;
    private final AppDatabase db;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private static final String TAG = "TaskAdapter";
    private final Context context;

    public TaskAdapter(Context context, List<Task> taskList) {
        this.taskList = taskList;
        this.context = context;
        this.db = AppDatabase.getInstance(context.getApplicationContext());
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle, taskSubject, taskDue, taskCountdown;
        CheckBox taskCheckbox;
        Button deleteButton;
        Button editButton;

        public TaskViewHolder(View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.taskTitle);
            taskSubject = itemView.findViewById(R.id.taskSubject);
            taskDue = itemView.findViewById(R.id.taskDue);
            taskCountdown = itemView.findViewById(R.id.taskCountdown);
            taskCheckbox = itemView.findViewById(R.id.taskCheckbox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        final Task task = taskList.get(position);

        holder.taskTitle.setText(task.title);
        holder.taskSubject.setText(task.subject);
        holder.taskDue.setText("Due: " + task.dueDate);
        holder.taskCheckbox.setChecked(task.isCompleted);

        String countdownText = getCountdownText(task.dueDate);
        holder.taskCountdown.setText(countdownText);

        holder.taskCheckbox.setOnCheckedChangeListener(null);
        holder.taskCheckbox.setChecked(task.isCompleted);

        holder.taskCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.isCompleted = isChecked;
            databaseExecutor.execute(() -> {
                db.taskDao().update(task);
                mainThreadHandler.post(() -> notifyItemChanged(holder.getAdapterPosition()));
            });
        });

        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION && currentPosition < taskList.size()) {
                Task taskToDelete = taskList.get(currentPosition);

                Log.d(TAG, "Deleting task: " + taskToDelete.title + " (ID: " + taskToDelete.id + ")");

                databaseExecutor.execute(() -> {
                    try {
                        Log.d(TAG, "Canceling WorkManager jobs for task ID: " + taskToDelete.id);
                        WorkManager workManager = WorkManager.getInstance(context);
                        workManager.cancelAllWorkByTag("task_" + taskToDelete.id);
                        workManager.cancelAllWorkByTag("study_reminder");

                        Log.d(TAG, "Canceling alarm reminders for task ID: " + taskToDelete.id);
                        AlarmReminderUtils.cancelAlarmReminders(context, taskToDelete.id);

                        db.taskDao().deleteTaskAndScheduledSessions(taskToDelete);
                        Log.d(TAG, "Task and scheduled sessions deleted successfully");
                        Log.d(TAG, "All notifications and reminders canceled successfully");

                        mainThreadHandler.post(() -> {
                            int pos = holder.getAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION && pos < taskList.size()) {
                                taskList.remove(pos);
                                notifyItemRemoved(pos);
                                Log.d(TAG, "Task removed from adapter");
                            } else {
                                notifyDataSetChanged();
                                Log.d(TAG, "Adapter refreshed (fallback)");
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "Error deleting task: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            }
        });

        holder.editButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION && currentPosition < taskList.size()) {
                Task taskToEdit = taskList.get(currentPosition);
                Intent intent = new Intent(context, EditTaskActivity.class);

                Log.d(TAG, "Editing task: ID=" + taskToEdit.id +
                        ", Title=" + taskToEdit.title +
                        ", Subject=" + taskToEdit.subject +
                        ", DueDate=" + taskToEdit.dueDate +
                        ", Completed=" + taskToEdit.isCompleted);

                intent.putExtra("TASK_ID", taskToEdit.id);
                intent.putExtra("TASK_TITLE", taskToEdit.title);
                intent.putExtra("TASK_SUBJECT", taskToEdit.subject);
                intent.putExtra("TASK_DUE_DATE", taskToEdit.dueDate);
                intent.putExtra("TASK_COMPLETED", taskToEdit.isCompleted);

                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList != null ? taskList.size() : 0;
    }

    public void closeExecutor() {
        if (!databaseExecutor.isShutdown()) {
            databaseExecutor.shutdown();
        }
    }

    public void setTasks(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }

    private String getCountdownText(String dueDateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date dueDate = sdf.parse(dueDateStr);
            Date currentDate = new Date();
            long diff = dueDate.getTime() - currentDate.getTime();
            long daysLeft = diff / (1000 * 60 * 60 * 24);
            if (daysLeft > 1) {
                return "Days left: " + daysLeft;
            } else if (daysLeft == 1) {
                return "Due Tomorrow!";
            } else if (daysLeft == 0) {
                return "Due Today!";
            } else {
                return "Overdue!";
            }
        } catch (ParseException e) {
            return "Invalid date";
        }
    }
}
