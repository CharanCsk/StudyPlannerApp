package com.example.studyplanner;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleGenerator {

    private static final String TAG = "ScheduleGenerator";
    private AppDatabase db;
    private Context context;
    private ExecutorService databaseExecutor;
    private Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private static final int DEFAULT_TASK_DURATION = 60;

    public ScheduleGenerator(Context context) {
        this.context = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.context);
        this.databaseExecutor = Executors.newSingleThreadExecutor();
    }

    public void generateSchedule(final OnScheduleGeneratedListener listener) {
        databaseExecutor.execute(() -> {
            Log.d(TAG, "=== Starting Schedule Generation ===");

            db.scheduleDao().deleteAllSessions();

            // ✅ RESET ALL TASKS' isScheduled FLAG
            List<Task> allTasks = db.taskDao().getAllTasks();

// ADD THESE DEBUG LINES:
            Log.d(TAG, "=== ALL TASKS DEBUG ===");
            Log.d(TAG, "Total tasks in database: " + allTasks.size());
            for (Task task : allTasks) {
                Log.d(TAG, "Task: '" + task.title + "', Duration: " + task.durationMinutes + ", isScheduled: " + task.isScheduled);
            }
            for (Task task : allTasks) {
                task.isScheduled = false;
                if (task.durationMinutes <= 0) {
                    task.durationMinutes = DEFAULT_TASK_DURATION;
                }
                db.taskDao().update(task);
            }

            // ✅ NOW FETCH UNSCHEDULED TASKS PROPERLY
            List<Task> unscheduledTasks = db.taskDao().getUnscheduledTasksSortedByDeadline();
            Log.d(TAG, "Tasks found with durationMinutes > 0: " + unscheduledTasks.size());

            List<FreeTime> allFreeSlots = db.freeTimeDao().getAll();

            Log.d(TAG, "Free slots available: " + allFreeSlots.size());
            Log.d(TAG, "Unscheduled tasks: " + unscheduledTasks.size());

            for (FreeTime slot : allFreeSlots) {
                Log.d(TAG, "Free slot: " + slot.dayOfWeek + " " + slot.fromTime + " - " + slot.toTime);
            }

            for (Task task : unscheduledTasks) {
                Log.d(TAG, "Task to schedule: " + task.title + " (Duration: " + task.durationMinutes + " mins)");
            }

            if (allFreeSlots.isEmpty()) {
                Log.w(TAG, "No free time slots available! Please add free time slots first.");
                mainThreadHandler.post(() -> {
                    Toast.makeText(context, "No free time slots available! Please add free time slots first.", Toast.LENGTH_LONG).show();
                    if (listener != null) listener.onGenerated();
                });
                return;
            }

            if (unscheduledTasks.isEmpty()) {
                Log.w(TAG, "No tasks to schedule!");
                mainThreadHandler.post(() -> {
                    Toast.makeText(context, "No tasks to schedule!", Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onGenerated();
                });
                return;
            }

            Collections.sort(allFreeSlots, Comparator.comparing(fs -> fs.dayOfWeek + fs.fromTime));
            int totalScheduledTasks = 0;

            for (FreeTime slot : allFreeSlots) {
                int availableMinutesInSlot = getMinutesBetween(slot.fromTime, slot.toTime);
                if (availableMinutesInSlot <= 0) {
                    Log.w(TAG, "Invalid time slot: " + slot.dayOfWeek + " " + slot.fromTime + "-" + slot.toTime);
                    continue;
                }

                String currentStartTimeInSlot = slot.fromTime;

                for (Task task : new ArrayList<>(unscheduledTasks)) {
                    if (task.durationMinutes <= availableMinutesInSlot) {
                        String taskEndTime = addMinutesToTime(currentStartTimeInSlot, task.durationMinutes);

                        ScheduledStudySession session = new ScheduledStudySession(
                                task.id,
                                slot.dayOfWeek,
                                currentStartTimeInSlot,
                                taskEndTime
                        );

                        try {
                            db.scheduleDao().insert(session);
                            task.isScheduled = true;
                            db.taskDao().update(task);
                            totalScheduledTasks++;

                            Log.i(TAG, "✓ Scheduled: Task '" + task.title + "' on " + session.day +
                                    " from " + session.startTime + " to " + session.endTime);

                            availableMinutesInSlot -= task.durationMinutes;
                            currentStartTimeInSlot = taskEndTime;
                            unscheduledTasks.remove(task);

                            if (availableMinutesInSlot <= 0) break;

                        } catch (Exception e) {
                            Log.e(TAG, "Error inserting scheduled session", e);
                        }
                    }
                }

                if (unscheduledTasks.isEmpty()) {
                    Log.i(TAG, "All tasks have been scheduled!");
                    break;
                }
            }

            final int finalScheduledCount = totalScheduledTasks;
            final int remainingTasks = unscheduledTasks.size();

            Log.d(TAG, "Scheduled tasks: " + finalScheduledCount);
            Log.d(TAG, "Remaining unscheduled: " + remainingTasks);

            mainThreadHandler.post(() -> {
                String message;
                if (finalScheduledCount > 0) {
                    message = "Schedule Generated! " + finalScheduledCount + " tasks scheduled.";
                    if (remainingTasks > 0) {
                        message += " " + remainingTasks + " tasks couldn't fit.";
                    }
                } else {
                    message = "No tasks could be scheduled. Check if tasks fit in available time slots.";
                }

                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                if (listener != null) listener.onGenerated();
            });
        });
    }

    private int getMinutesBetween(String startTimeStr, String endTimeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date startDate = sdf.parse(startTimeStr);
            Date endDate = sdf.parse(endTimeStr);
            if (startDate == null || endDate == null || endDate.before(startDate)) return 0;
            return (int) ((endDate.getTime() - startDate.getTime()) / (1000 * 60));
        } catch (ParseException e) {
            Log.e(TAG, "Error parsing time", e);
            return 0;
        }
    }

    private String addMinutesToTime(String timeStr, int minutesToAdd) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Calendar calendar = Calendar.getInstance();
            Date timeDate = sdf.parse(timeStr);
            if (timeDate == null) return timeStr;
            calendar.setTime(timeDate);
            calendar.add(Calendar.MINUTE, minutesToAdd);
            return sdf.format(calendar.getTime());
        } catch (ParseException e) {
            Log.e(TAG, "Error adding minutes", e);
            return timeStr;
        }
    }

    public interface OnScheduleGeneratedListener {
        void onGenerated();
    }

    public void shutdown() {
        if (databaseExecutor != null && !databaseExecutor.isShutdown()) {
            databaseExecutor.shutdown();
        }
    }
}
