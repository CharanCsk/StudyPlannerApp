package com.example.studyplanner;

import android.content.Context;
import android.util.Log;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ReminderUtils {
    private static final String TAG = "ReminderUtils";

    public static void scheduleDailyReminder(Context context, Task task, int hour, int minute) {
        Log.d(TAG, "Scheduling reminders for task: " + task.title + " at " + hour + ":" + minute);

        // Cancel any existing reminders for this task first
        cancelTaskReminders(context, (int) task.id);

        Data data = new Data.Builder()
                .putString("taskTitle", task.title)
                .putLong("taskId", task.id)
                .build();

        Calendar now = Calendar.getInstance();
        Calendar due = Calendar.getInstance();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            due.setTime(sdf.parse(task.dueDate));
            Log.d(TAG, "Parsed due date: " + due.getTime());
        } catch (Exception e) {
            Log.e(TAG, "Error parsing due date: " + task.dueDate, e);
            return;
        }

        long duration = due.getTimeInMillis() - now.getTimeInMillis();
        long daysRemaining = TimeUnit.MILLISECONDS.toDays(duration);

        if (daysRemaining < 0) {
            Log.w(TAG, "Task is already overdue! Not scheduling reminders.");
            return;
        }

        Log.d(TAG, "Scheduling " + (daysRemaining + 1) + " reminders for task: " + task.title);

        int scheduledCount = 0;
        for (int i = 0; i <= daysRemaining; i++) {
            Calendar notifyTime = Calendar.getInstance();
            notifyTime.add(Calendar.DATE, i);
            notifyTime.set(Calendar.HOUR_OF_DAY, hour);
            notifyTime.set(Calendar.MINUTE, minute);
            notifyTime.set(Calendar.SECOND, 0);
            notifyTime.set(Calendar.MILLISECOND, 0);

            long delay = notifyTime.getTimeInMillis() - System.currentTimeMillis();
            if (delay < 0) {
                Log.d(TAG, "Skipping past reminder time for day " + i);
                continue;
            }

            // Create unique work name for each reminder
            String workName = "reminder_task_" + task.id + "_day_" + i;

            // Enhanced constraints for better background execution
            Constraints constraints = new Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .setRequiresBatteryNotLow(false)
                    .setRequiresCharging(false)
                    .setRequiresDeviceIdle(false)
                    .setRequiresStorageNotLow(false)
                    .build();

            OneTimeWorkRequest reminderRequest = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .setConstraints(constraints)
                    .addTag("task_" + task.id)
                    .addTag("study_reminder")
                    .setBackoffCriteria(BackoffPolicy.LINEAR,
                            OneTimeWorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
                    .build();

            // Use unique work to avoid duplicates
            WorkManager.getInstance(context).enqueueUniqueWork(
                    workName,
                    ExistingWorkPolicy.REPLACE,
                    reminderRequest
            );

            scheduledCount++;
            Log.d(TAG, "Scheduled reminder " + scheduledCount + " for " + task.title + " in " +
                    TimeUnit.MILLISECONDS.toHours(delay) + " hours");
        }

        Log.d(TAG, "Total reminders scheduled: " + scheduledCount);

        // Log WorkManager state for debugging
        logWorkManagerState(context);
    }

    // Method to cancel all reminders for a specific task
    public static void cancelTaskReminders(Context context, long taskId) {
        WorkManager.getInstance(context).cancelAllWorkByTag("task_" + taskId);
        Log.d(TAG, "Cancelled all reminders for task ID: " + taskId);
    }

    // Overloaded method for int taskId (for compatibility)
    public static void cancelTaskReminders(Context context, int taskId) {
        WorkManager.getInstance(context).cancelAllWorkByTag("task_" + taskId);
        Log.d(TAG, "Cancelled all reminders for task ID: " + taskId);
    }

    // Overloaded method that matches what BootReceiver expects
    public static void scheduleDailyReminder(Context context, String taskTitle, String dueDate, int hour, int minute) {
        // Create a temporary task object for the existing method
        Task tempTask = new Task();
        tempTask.title = taskTitle;
        tempTask.dueDate = dueDate;
        tempTask.id = taskTitle.hashCode(); // Use title hash as ID for boot receiver

        scheduleDailyReminder(context, tempTask, hour, minute);
    }

    // Enhanced logging for debugging background execution
    private static void logWorkManagerState(Context context) {
        try {
            WorkManager workManager = WorkManager.getInstance(context);
            ListenableFuture<List<WorkInfo>> future = workManager.getWorkInfosByTag("study_reminder");
            List<WorkInfo> workInfos = future.get();

            Log.d(TAG, "=== WorkManager State ===");
            Log.d(TAG, "Total scheduled work items: " + workInfos.size());

            for (WorkInfo workInfo : workInfos) {
                Log.d(TAG, "Work ID: " + workInfo.getId() +
                        ", State: " + workInfo.getState() +
                        ", Tags: " + workInfo.getTags());
            }
            Log.d(TAG, "========================");

        } catch (Exception e) {
            Log.e(TAG, "Error checking WorkManager state", e);
        }
    }

    // Method to check if reminders are working properly
    public static void checkReminderStatus(Context context) {
        try {
            WorkManager workManager = WorkManager.getInstance(context);
            ListenableFuture<List<WorkInfo>> future = workManager.getWorkInfosByTag("study_reminder");
            List<WorkInfo> workInfos = future.get();

            int enqueued = 0, running = 0, succeeded = 0, failed = 0;

            for (WorkInfo workInfo : workInfos) {
                switch (workInfo.getState()) {
                    case ENQUEUED:
                        enqueued++;
                        break;
                    case RUNNING:
                        running++;
                        break;
                    case SUCCEEDED:
                        succeeded++;
                        break;
                    case FAILED:
                        failed++;
                        break;
                }
            }

            Log.d(TAG, "Reminder Status - Enqueued: " + enqueued +
                    ", Running: " + running +
                    ", Succeeded: " + succeeded +
                    ", Failed: " + failed);

        } catch (Exception e) {
            Log.e(TAG, "Error checking reminder status", e);
        }
    }
}