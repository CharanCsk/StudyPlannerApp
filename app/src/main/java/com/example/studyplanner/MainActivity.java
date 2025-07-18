package com.example.studyplanner;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private AppDatabase db;
    private List<Task> taskList = new ArrayList<>();
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    private Button allBtn;
    private Button completedBtn;
    private Button pendingBtn;
    private Button calendarBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupDatabase();
        setupRecyclerView();
        setupFilterButtons();
        loadTasks();
        checkBatteryOptimization();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        allBtn = findViewById(R.id.filterAll);
        completedBtn = findViewById(R.id.filterCompleted);
        pendingBtn = findViewById(R.id.filterPending);
        calendarBtn = findViewById(R.id.calendarButton);
    }

    private void setupDatabase() {
        db = AppDatabase.getInstance(getApplicationContext());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, taskList);
        recyclerView.setAdapter(adapter);
    }

    private void setupFilterButtons() {
        allBtn.setOnClickListener(v -> filterTasks(FilterType.ALL));
        completedBtn.setOnClickListener(v -> filterTasks(FilterType.COMPLETED));
        pendingBtn.setOnClickListener(v -> filterTasks(FilterType.PENDING));
        calendarBtn.setOnClickListener(v -> openCalendarDialog());
    }

    private void openCalendarDialog() {
        databaseExecutor.execute(() -> {
            List<Task> allTasks = db.taskDao().getAllTasks();
            mainThreadHandler.post(() -> {
                CalendarDialog calendarDialog = new CalendarDialog(this, allTasks);
                calendarDialog.show();
            });
        });
    }

    private enum FilterType {
        ALL, COMPLETED, PENDING
    }

    private void filterTasks(FilterType filterType) {
        databaseExecutor.execute(() -> {
            List<Task> allTasksFromDb = db.taskDao().getAllTasks();
            List<Task> filteredList = new ArrayList<>();

            switch (filterType) {
                case ALL:
                    filteredList.addAll(allTasksFromDb);
                    break;
                case COMPLETED:
                    for (Task task : allTasksFromDb) {
                        if (task.isCompleted) {
                            filteredList.add(task);
                        }
                    }
                    break;
                case PENDING:
                    for (Task task : allTasksFromDb) {
                        if (!task.isCompleted) {
                            filteredList.add(task);
                        }
                    }
                    break;
            }

            mainThreadHandler.post(() -> {
                if (adapter != null) {
                    adapter.setTasks(filteredList);
                }
            });
        });
    }

    private void loadTasks() {
        databaseExecutor.execute(() -> {
            List<Task> freshTasks = db.taskDao().getAllTasks();

            mainThreadHandler.post(() -> {
                taskList.clear();
                taskList.addAll(freshTasks);

                if (adapter != null) {
                    adapter.setTasks(taskList);
                } else {
                    adapter = new TaskAdapter(MainActivity.this, taskList);
                    recyclerView.setAdapter(adapter);
                }
            });
        });
    }

    private void checkBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            SharedPreferences prefs = getSharedPreferences("StudyPlannerPrefs", MODE_PRIVATE);
            boolean hasShownBatteryDialog = prefs.getBoolean("has_shown_battery_dialog", false);

            if (!hasShownBatteryDialog) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                String packageName = getPackageName();

                if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                    showBatteryOptimizationDialog();
                    prefs.edit().putBoolean("has_shown_battery_dialog", true).apply();
                }
            }
        }
    }

    private void showBatteryOptimizationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Enable Background Reminders")
                .setMessage("To ensure study reminders work when the app is closed, please disable battery optimization.\n\nThis helps notifications appear on time.")
                .setPositiveButton("Settings", (dialog, which) -> {
                    openBatterySettings();
                })
                .setNegativeButton("Later", null)
                .setCancelable(true)
                .show();
    }

    private void openBatterySettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            try {
                Intent intent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                startActivity(intent);
            } catch (Exception e2) {
                Toast.makeText(this, "Please go to Settings > Apps > Study Planner > Battery > Not Optimized", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    public void openAddTask(View view) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseExecutor != null && !databaseExecutor.isShutdown()) {
            databaseExecutor.shutdown();
        }
        if (db != null && db.isOpen()) {
            db.close();
        }
    }

    public void openFreeTime(View view) {
        Intent intent = new Intent(this, FreeTimeActivity.class);
        startActivity(intent);
    }

    public void generateSchedule(View view) {
        Intent intent = new Intent(this, ScheduleActivity.class);
        startActivity(intent);
    }
}
