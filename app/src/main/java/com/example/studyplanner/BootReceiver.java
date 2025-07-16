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
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "Boot completed, rescheduling reminders");

            // Re-schedule all active task reminders
            rescheduleAllReminders(context);
        }
    }

    private void rescheduleAllReminders(Context context) {
        try {
            // Get your database instance
            AppDatabase database = AppDatabase.getInstance(context);

            // Get all active tasks (not completed) with due dates
            List<Task> activeTasks = database.taskDao().getActiveTasksWithDueDates();

            Log.d(TAG, "Found " + activeTasks.size() + " active tasks to reschedule");

            // Reschedule reminders for each active task
            for (Task task : activeTasks) {
                // ✅ Fixed: Use direct field access instead of getter methods
                if (task.dueDate != null && !task.isCompleted) {
                    // ✅ Use the Task object directly instead of individual parameters
                    ReminderUtils.scheduleDailyReminder(
                            context,
                            task, // Pass the entire task object
                            8,    // Default hour (8 AM)
                            0     // Default minute
                    );
                    Log.d(TAG, "Rescheduled reminder for task: " + task.title);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error rescheduling reminders", e);
        }
    }
}