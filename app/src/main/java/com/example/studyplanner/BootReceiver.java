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

            rescheduleAllReminders(context);
        }
    }

    private void rescheduleAllReminders(Context context) {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(context);

                List<Task> activeTasks = database.taskDao().getActiveTasksWithDueDates();

                Log.d(TAG, "Found " + activeTasks.size() + " active tasks to reschedule");

                for (Task task : activeTasks) {
                    if (task.dueDate != null && !task.isCompleted) {
                        AlarmReminderUtils.scheduleAlarmReminder(
                                context,
                                task,
                                8,
                                0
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
