package com.example.studyplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import android.util.Log;

public class AddTaskActivity extends AppCompatActivity {

    EditText titleInput, subjectInput, dueDateInput, dueTimeInput, durationInput, reminderTimeInput;
    Button saveButton, cancelButton;
    private AppDatabase db;
    int reminderHour = -1;
    int reminderMinute = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = AppDatabase.getInstance(getApplicationContext());

        titleInput = findViewById(R.id.titleInput);
        subjectInput = findViewById(R.id.subjectInput);
        dueDateInput = findViewById(R.id.dueDateInput);
        dueTimeInput = findViewById(R.id.dueTimeInput);
        durationInput = findViewById(R.id.durationInput);
        reminderTimeInput = findViewById(R.id.reminderTimeInput);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);

        dueDateInput.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (datePicker, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedYear + "-" + String.format("%02d", (selectedMonth + 1)) + "-" + String.format("%02d", selectedDay);
                        dueDateInput.setText(selectedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });

        dueTimeInput.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view1, hourOfDay, minute1) -> {
                        String selectedTime = String.format("%02d:%02d", hourOfDay, minute1);
                        dueTimeInput.setText(selectedTime);
                    }, hour, minute, true);
            timePickerDialog.show();
        });

        reminderTimeInput.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view1, selectedHour, selectedMinute) -> {
                        reminderHour = selectedHour;
                        reminderMinute = selectedMinute;
                        String selectedTime = String.format("%02d:%02d", reminderHour, reminderMinute);
                        reminderTimeInput.setText(selectedTime);
                    }, hour, minute, true);
            timePickerDialog.show();
        });

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String subject = subjectInput.getText().toString().trim();
            String dueDate = dueDateInput.getText().toString().trim();
            String time = dueTimeInput.getText().toString().trim();
            String durationStr = durationInput.getText().toString().trim();

            Log.d("AddTaskActivity", "Title: '" + title + "'");
            Log.d("AddTaskActivity", "Subject: '" + subject + "'");
            Log.d("AddTaskActivity", "Due Date: '" + dueDate + "'");
            Log.d("AddTaskActivity", "Time: '" + time + "'");
            Log.d("AddTaskActivity", "Duration: '" + durationStr + "'");

            if (title.isEmpty() || subject.isEmpty() || dueDate.isEmpty() || time.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int duration;
            try {
                duration = Integer.parseInt(durationStr);
                if (duration <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Duration must be a valid number > 0", Toast.LENGTH_SHORT).show();
                return;
            }

            saveButton.setEnabled(false);
            saveButton.setText("Saving...");

            Task task = new Task();
            task.title = title;
            task.subject = subject;
            task.dueDate = dueDate + " " + time;
            task.durationMinutes = duration;
            task.isCompleted = false;
            task.isScheduled = false;

            Log.d("AddTaskActivity", "Task object created - Duration: " + task.durationMinutes);
            Log.d("AddTaskActivity", "Combined due date: " + task.dueDate);
            Log.d("AddTaskActivity", "Attempting to insert task into database...");

            new Thread(() -> {
                try {
                    long taskId = db.taskDao().insertAndReturnId(task);
                    task.id = (int) taskId;

                    Log.d("AddTaskActivity", "Task inserted with ID: " + taskId);

                    runOnUiThread(() -> {
                        try {
                            int reminderHourToUse = (reminderHour >= 0) ? reminderHour : 8;
                            int reminderMinuteToUse = (reminderMinute >= 0) ? reminderMinute : 0;

                            // ✅ CHANGED: Use AlarmManager instead of WorkManager
                            AlarmReminderUtils.scheduleAlarmReminder(getApplicationContext(), task, reminderHourToUse, reminderMinuteToUse);

                            Log.d("AddTaskActivity", "Alarm reminder scheduled for " +
                                    String.format("%02d:%02d", reminderHourToUse, reminderMinuteToUse));

                            String reminderMsg = (reminderHour >= 0) ?
                                    "Task saved with reminder at " + String.format("%02d:%02d", reminderHourToUse, reminderMinuteToUse) :
                                    "Task saved with default 8:00 AM reminders";

                            Toast.makeText(AddTaskActivity.this, reminderMsg, Toast.LENGTH_SHORT).show();
                            finish();
                        } catch (Exception e) {
                            Log.e("AddTaskActivity", "Error scheduling reminder", e);
                            Toast.makeText(AddTaskActivity.this, "Task saved but reminder failed", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
                } catch (Exception e) {
                    Log.e("AddTaskActivity", "Error saving task", e);
                    runOnUiThread(() -> {
                        Toast.makeText(AddTaskActivity.this, "Error saving task: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        saveButton.setEnabled(true);
                        saveButton.setText("Save Task");
                    });
                }
            }).start();
        });

        cancelButton.setOnClickListener(v -> {
            Toast.makeText(this, "Task creation cancelled", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}