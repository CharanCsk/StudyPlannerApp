package com.example.studyplanner;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class AlarmReminderReceiver extends BroadcastReceiver {
    private static final String TAG = "AlarmReminderReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String taskTitle = intent.getStringExtra("taskTitle");
        long taskId = intent.getLongExtra("taskId", -1);

        Log.d(TAG, "Alarm triggered for task: " + taskTitle + " (ID: " + taskId + ")");

        if (taskTitle == null) {
            Log.e(TAG, "Task title is null, cannot show notification");
            return;
        }

        // Check if task is still active in background thread
        new Thread(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);
                Task task = db.taskDao().getTaskById(taskId);

                if (task != null && !task.isCompleted) {
                    // Show notification directly
                    NotificationHelper.showTaskReminder(context, taskTitle, taskId);
                    Log.d(TAG, "Notification shown for active task: " + taskTitle);
                } else {
                    Log.d(TAG, "Task is completed or not found, skipping notification for: " + taskTitle);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error checking task status for: " + taskTitle, e);
                // Show notification anyway if database check fails
                NotificationHelper.showTaskReminder(context, taskTitle, taskId);
            }
        }).start();
    }
}