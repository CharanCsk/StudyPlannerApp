package com.example.studyplanner;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {
    private static final String TAG = "ReminderWorker";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Log.d(TAG, "ReminderWorker executing in background");

            String taskTitle = getInputData().getString("taskTitle");
            long taskId = getInputData().getLong("taskId", -1);

            if (taskTitle == null) {
                Log.e(TAG, "Task title is null");
                return Result.failure();
            }

            Log.d(TAG, "Processing reminder for task: " + taskTitle + " (ID: " + taskId + ")");

            // Check if task still exists and is not completed
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                if (taskId != -1) {
                    Task task = db.taskDao().getTaskById(taskId);
                    if (task != null && task.isCompleted) {
                        Log.d(TAG, "Task is completed, skipping notification");
                        return Result.success();
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Could not check task status, showing notification anyway", e);
            }

            // Create and show notification
            showNotification(taskTitle);

            Log.d(TAG, "Notification displayed successfully for task: " + taskTitle);
            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Error in ReminderWorker", e);
            return Result.retry();
        }
    }

    private void showNotification(String taskTitle) {
        try {
            NotificationManager manager = (NotificationManager) getApplicationContext()
                    .getSystemService(Context.NOTIFICATION_SERVICE);

            String channelId = "study_reminders";

            // Create notification channel with enhanced settings for background execution
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        channelId,
                        "Study Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Daily reminders for your study tasks");
                channel.enableLights(true);
                channel.enableVibration(true);
                channel.setLightColor(Color.BLUE);
                channel.setVibrationPattern(new long[]{0, 1000, 500, 1000});
                channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);
                channel.setBypassDnd(true);
                manager.createNotificationChannel(channel);
            }

            // Create intent to open app when notification is tapped
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    getApplicationContext(),
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Build notification with enhanced settings for background execution
            NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), channelId)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("Study Reminder")
                    .setContentText("Don't forget to study: " + taskTitle)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setOnlyAlertOnce(false)
                    .setWhen(System.currentTimeMillis())
                    .setShowWhen(true);

            // Use current time for notification ID to avoid conflicts
            int notificationId = (int) System.currentTimeMillis();
            manager.notify(notificationId, builder.build());

            Log.d(TAG, "Notification created with ID: " + notificationId);

        } catch (Exception e) {
            Log.e(TAG, "Error showing notification", e);
        }
    }
}