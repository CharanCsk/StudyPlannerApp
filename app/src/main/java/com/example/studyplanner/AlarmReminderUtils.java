package com.example.studyplanner;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class AlarmReminderUtils {
    private static final String TAG = "AlarmReminderUtils";

    public static void scheduleAlarmReminder(Context context, Task task, int hour, int minute) {
        Log.d(TAG, "Scheduling alarm reminders for task: " + task.title + " at " + hour + ":" + minute);

        // Cancel existing alarms for this task
        cancelAlarmReminders(context, (int) task.id);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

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
            Log.w(TAG, "Task is already overdue!");
            return;
        }

        Log.d(TAG, "Scheduling " + (daysRemaining + 1) + " alarm reminders");

        int scheduledCount = 0;
        for (int i = 0; i <= daysRemaining; i++) {
            Calendar notifyTime = Calendar.getInstance();
            notifyTime.add(Calendar.DATE, i);
            notifyTime.set(Calendar.HOUR_OF_DAY, hour);
            notifyTime.set(Calendar.MINUTE, minute);
            notifyTime.set(Calendar.SECOND, 0);
            notifyTime.set(Calendar.MILLISECOND, 0);

            if (notifyTime.getTimeInMillis() <= System.currentTimeMillis()) {
                Log.d(TAG, "Skipping past time for day " + i);
                continue; // Skip past times
            }

            Intent intent = new Intent(context, AlarmReminderReceiver.class);
            intent.putExtra("taskTitle", task.title);
            intent.putExtra("taskId", task.id);

            int requestCode = (int) (task.id * 1000 + i); // Unique request code
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Use setExactAndAllowWhileIdle for better reliability
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            notifyTime.getTimeInMillis(),
                            pendingIntent
                    );
                } else {
                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            notifyTime.getTimeInMillis(),
                            pendingIntent
                    );
                }

                scheduledCount++;
                Log.d(TAG, "Scheduled alarm " + scheduledCount + " for " + task.title +
                        " at " + notifyTime.getTime());

            } catch (SecurityException e) {
                Log.e(TAG, "Permission denied for exact alarms", e);
                // Fallback to regular alarm
                alarmManager.set(AlarmManager.RTC_WAKEUP, notifyTime.getTimeInMillis(), pendingIntent);
                scheduledCount++;
            }
        }

        Log.d(TAG, "Total alarm reminders scheduled: " + scheduledCount);
    }

    public static void cancelAlarmReminders(Context context, int taskId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // Cancel up to 30 days worth of alarms (reasonable maximum)
        for (int i = 0; i <= 30; i++) {
            Intent intent = new Intent(context, AlarmReminderReceiver.class);
            int requestCode = taskId * 1000 + i;
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
            );

            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent);
                pendingIntent.cancel();
            }
        }

        Log.d(TAG, "Cancelled alarm reminders for task ID: " + taskId);
    }

    // Overloaded method for long taskId
    public static void cancelAlarmReminders(Context context, long taskId) {
        cancelAlarmReminders(context, (int) taskId);
    }
}