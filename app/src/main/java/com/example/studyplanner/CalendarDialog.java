package com.example.studyplanner;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Calendar;
import java.util.List;

public class CalendarDialog extends Dialog implements CalendarAdapter.OnDateSelectedListener {
    private static final String TAG = "CalendarDialog";

    private RecyclerView calendarRecyclerView;
    private CalendarAdapter calendarAdapter;
    private TextView tvCurrentMonth;
    private Button btnPrevMonth, btnNextMonth, btnClose;
    private Calendar currentCalendar;
    private List<Task> allTasks;

    // Selected date task display
    private LinearLayout selectedDateSection;
    private TextView tvSelectedDate;
    private RecyclerView selectedDateTasksRecyclerView;
    private TaskDetailsAdapter taskDetailsAdapter;

    public CalendarDialog(Context context, List<Task> tasks) {
        super(context);
        this.allTasks = tasks;
        Log.d(TAG, "CalendarDialog created with " + tasks.size() + " tasks");
        setupDialog();
    }

    private void setupDialog() {
        Log.d(TAG, "Setting up dialog...");

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_calendar);

        // Make dialog wider and responsive
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.95);
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(params);
            Log.d(TAG, "Dialog window configured");
        }

        initializeViews();
        setupCalendar();
        setupButtons();
        updateCalendarDisplay();

        Log.d(TAG, "Dialog setup complete");
    }

    private void initializeViews() {
        Log.d(TAG, "Initializing views...");

        try {
            calendarRecyclerView = findViewById(R.id.calendarRecyclerView);
            tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
            btnPrevMonth = findViewById(R.id.btnPrevMonth);
            btnNextMonth = findViewById(R.id.btnNextMonth);
            btnClose = findViewById(R.id.btnClose);
            selectedDateSection = findViewById(R.id.selectedDateSection);
            tvSelectedDate = findViewById(R.id.tvSelectedDate);
            selectedDateTasksRecyclerView = findViewById(R.id.selectedDateTasksRecyclerView);

            Log.d(TAG, "All views found successfully");

            // Check if any views are null
            if (calendarRecyclerView == null) Log.e(TAG, "calendarRecyclerView is null!");
            if (tvCurrentMonth == null) Log.e(TAG, "tvCurrentMonth is null!");
            if (btnPrevMonth == null) Log.e(TAG, "btnPrevMonth is null!");
            if (btnNextMonth == null) Log.e(TAG, "btnNextMonth is null!");
            if (btnClose == null) Log.e(TAG, "btnClose is null!");
            if (selectedDateSection == null) Log.e(TAG, "selectedDateSection is null!");
            if (tvSelectedDate == null) Log.e(TAG, "tvSelectedDate is null!");
            if (selectedDateTasksRecyclerView == null) Log.e(TAG, "selectedDateTasksRecyclerView is null!");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
        }
    }

    private void setupCalendar() {
        Log.d(TAG, "Setting up calendar...");

        currentCalendar = Calendar.getInstance();
        Log.d(TAG, "Current calendar: " + CalendarUtils.getMonthYearString(currentCalendar));

        // Setup calendar grid (7 columns for days of week)
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 7));
        calendarAdapter = new CalendarAdapter(getContext(), this);
        calendarRecyclerView.setAdapter(calendarAdapter);
        Log.d(TAG, "Calendar RecyclerView setup complete");

        // Setup task details recycler
        selectedDateTasksRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        taskDetailsAdapter = new TaskDetailsAdapter(getContext());
        selectedDateTasksRecyclerView.setAdapter(taskDetailsAdapter);
        Log.d(TAG, "Task details RecyclerView setup complete");
    }

    private void setupButtons() {
        Log.d(TAG, "Setting up buttons...");

        btnPrevMonth.setOnClickListener(v -> {
            Log.d(TAG, "Previous month button clicked");
            currentCalendar.add(Calendar.MONTH, -1);
            Log.d(TAG, "Changed to: " + CalendarUtils.getMonthYearString(currentCalendar));
            updateCalendarDisplay();
        });

        btnNextMonth.setOnClickListener(v -> {
            Log.d(TAG, "Next month button clicked");
            currentCalendar.add(Calendar.MONTH, 1);
            Log.d(TAG, "Changed to: " + CalendarUtils.getMonthYearString(currentCalendar));
            updateCalendarDisplay();
        });

        btnClose.setOnClickListener(v -> {
            Log.d(TAG, "Close button clicked");
            dismiss();
        });

        Log.d(TAG, "Button listeners set");
    }

    private void updateCalendarDisplay() {
        Log.d(TAG, "Updating calendar display...");

        try {
            String monthYear = CalendarUtils.getMonthYearString(currentCalendar);
            tvCurrentMonth.setText("📅 " + monthYear);
            Log.d(TAG, "Month header updated to: " + monthYear);

            calendarAdapter.updateCalendar(currentCalendar, allTasks);
            Log.d(TAG, "Calendar adapter updated");

            // Hide selected date section when month changes
            selectedDateSection.setVisibility(View.GONE);
            Log.d(TAG, "Selected date section hidden");

        } catch (Exception e) {
            Log.e(TAG, "Error updating calendar display", e);
        }
    }

    @Override
    public void onDateSelected(Calendar selectedDate) {
        Log.d(TAG, "Date selected: " + CalendarUtils.getDisplayDateString(selectedDate));

        try {
            String dateString = CalendarUtils.getDisplayDateString(selectedDate);
            tvSelectedDate.setText("📋 Tasks for " + dateString);

            List<Task> tasksForDate = CalendarUtils.getTasksForDate(allTasks, selectedDate);
            Log.d(TAG, "Found " + tasksForDate.size() + " tasks for selected date");

            taskDetailsAdapter.updateTasks(tasksForDate);

            if (tasksForDate.isEmpty()) {
                selectedDateSection.setVisibility(View.GONE);
                Log.d(TAG, "No tasks found, hiding section");
            } else {
                selectedDateSection.setVisibility(View.VISIBLE);
                Log.d(TAG, "Tasks found, showing section");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling date selection", e);
        }
    }
}