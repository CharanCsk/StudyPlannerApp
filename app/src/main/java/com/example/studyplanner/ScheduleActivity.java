package com.example.studyplanner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleActivity extends AppCompatActivity {

    private static final String TAG = "ScheduleActivity";
    private RecyclerView scheduleRecyclerView;
    private ScheduleAdapter scheduleAdapter;
    private AppDatabase db;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);
        Log.d(TAG, "onCreate: Activity started");

        db = AppDatabase.getInstance(getApplicationContext());

        scheduleRecyclerView = findViewById(R.id.scheduleRecyclerView);
        scheduleRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        scheduleAdapter = new ScheduleAdapter(this, new ArrayList<>(), new HashMap<>());
        scheduleRecyclerView.setAdapter(scheduleAdapter);
        Log.d(TAG, "onCreate: RecyclerView and Adapter initialized");

        // ✅ Use ScheduleGenerator instead of custom logic
        ScheduleGenerator generator = new ScheduleGenerator(this);
        generator.generateSchedule(() -> {
            databaseExecutor.execute(() -> {
                List<ScheduledStudySession> sessions = db.scheduleDao().getAllScheduledSessions();
                Map<Long, Task> taskMap = new HashMap<>();

                for (ScheduledStudySession session : sessions) {
                    Task task = db.taskDao().getTaskById(session.taskId);
                    if (task != null) {
                        taskMap.put(session.taskId, task);
                    }
                }

                mainThreadHandler.post(() -> {
                    scheduleAdapter.setData(sessions, taskMap);
                    Log.d(TAG, "Loaded " + sessions.size() + " scheduled sessions");
                });
            });
        });
    }

    // ✅ ADDED: Refresh schedule when returning to this activity
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Refreshing schedule data");
        // Refresh the schedule when returning to this activity
        // This will reload the scheduled sessions from the database
        loadScheduledSessions();
    }

    // ✅ ADDED: Method to reload the schedule
    private void loadScheduledSessions() {
        databaseExecutor.execute(() -> {
            try {
                List<ScheduledStudySession> sessions = db.scheduleDao().getAllScheduledSessions();

                // Build task map
                Map<Long, Task> taskMap = new HashMap<>();
                for (ScheduledStudySession session : sessions) {
                    if (!taskMap.containsKey(session.taskId)) {
                        Task task = db.taskDao().getTaskById(session.taskId);
                        if (task != null) {
                            taskMap.put(session.taskId, task);
                        } else {
                            Log.w(TAG, "Task not found for session ID: " + session.taskId);
                        }
                    }
                }

                mainThreadHandler.post(() -> {
                    if (scheduleAdapter != null) {
                        scheduleAdapter.setData(sessions, taskMap);
                        Log.d(TAG, "Schedule refreshed. Loaded " + sessions.size() + " sessions");
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading scheduled sessions: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseExecutor != null && !databaseExecutor.isShutdown()) {
            databaseExecutor.shutdown();
        }
    }
}