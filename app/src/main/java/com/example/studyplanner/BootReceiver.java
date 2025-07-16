// BootReceiver.java
package com.example.studyplanner;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(action) ||
                "android.intent.action.LOCKED_BOOT_COMPLETED".equals(action)) {

            Log.d(TAG, "Boot completed (" + action + "), rescheduling alarm reminders");

            // Re-schedule all active task reminders
            rescheduleAllReminders(context);
        }
    }

    private void rescheduleAllReminders(Context context) {
        new Thread(() -> {
            try {
                // Get your database instance
                AppDatabase database = AppDatabase.getInstance(context);

                // Get all active tasks (not completed) with due dates
                List<Task> activeTasks = database.taskDao().getActiveTasksWithDueDates();

                Log.d(TAG, "Found " + activeTasks.size() + " active tasks to reschedule");

                // Reschedule reminders for each active task
                for (Task task : activeTasks) {
                    if (task.dueDate != null && !task.isCompleted) {
                        // Use AlarmManager instead of WorkManager
                        AlarmReminderUtils.scheduleAlarmReminder(
                                context,
                                task, // Pass the entire task object
                                8,    // Default hour (8 AM)
                                0     // Default minute
                        );
                        Log.d(TAG, "Rescheduled alarm reminder for task: " + task.title);
                    }
                }

                Log.d(TAG, "All reminders rescheduled successfully");

            } catch (Exception e) {
                Log.e(TAG, "Error rescheduling reminders", e);
            }
        }).start();
    }
}