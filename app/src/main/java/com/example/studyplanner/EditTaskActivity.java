package com.example.studyplanner;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;
import java.util.Calendar;
import android.util.Log;

public class EditTaskActivity extends AppCompatActivity {

    EditText titleInput, subjectInput, dueDateInput, dueTimeInput, durationInput, reminderTimeInput;
    Button updateButton, cancelButton;
    private AppDatabase db;
    private long taskId;
    private Task currentTask;
    int reminderHour = -1;
    int reminderMinute = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        db = AppDatabase.getInstance(getApplicationContext());

        titleInput = findViewById(R.id.editTaskTitle);
        subjectInput = findViewById(R.id.editTaskSubject);
        dueDateInput = findViewById(R.id.editTaskDueDate);
        dueTimeInput = findViewById(R.id.editTaskDueTime);
        durationInput = findViewById(R.id.editTaskDuration);
        reminderTimeInput = findViewById(R.id.editTaskReminderTime);
        updateButton = findViewById(R.id.updateButton);
        cancelButton = findViewById(R.id.cancelButton);

        taskId = getIntent().getLongExtra("TASK_ID", -1);

        new Thread(() -> {
            currentTask = db.taskDao().getTaskById(taskId);

            if (currentTask == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error: Task not found for editing.", Toast.LENGTH_LONG).show();
                    finish();
                });
                return;
            }

            runOnUiThread(() -> {
                populateFields();
            });
        }).start();

        setupClickListeners();
    }

    private void populateFields() {
        titleInput.setText(currentTask.title);
        subjectInput.setText(currentTask.subject);
        durationInput.setText(String.valueOf(currentTask.durationMinutes));

        if (currentTask.dueDate != null && currentTask.dueDate.contains(" ")) {
            String[] parts = currentTask.dueDate.split(" ");
            if (parts.length >= 2) {
                dueDateInput.setText(parts[0]);
                dueTimeInput.setText(parts[1]);
            }
        } else {
            dueDateInput.setText(currentTask.dueDate);
        }

        reminderTimeInput.setText("Tap to set reminder time");
    }

    private void setupClickListeners() {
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
                        reminderTimeInput.setText("Daily reminder at " + selectedTime);
                    }, hour, minute, true);
            timePickerDialog.show();
        });

        updateButton.setOnClickListener(v -> updateTask());
        cancelButton.setOnClickListener(v -> {
            Toast.makeText(this, "Update cancelled", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void updateTask() {
        String title = titleInput.getText().toString().trim();
        String subject = subjectInput.getText().toString().trim();
        String dueDate = dueDateInput.getText().toString().trim();
        String time = dueTimeInput.getText().toString().trim();
        String durationStr = durationInput.getText().toString().trim();

        Log.d("EditTaskActivity", "Title: '" + title + "'");
        Log.d("EditTaskActivity", "Subject: '" + subject + "'");
        Log.d("EditTaskActivity", "Due Date: '" + dueDate + "'");
        Log.d("EditTaskActivity", "Time: '" + time + "'");
        Log.d("EditTaskActivity", "Duration: '" + durationStr + "'");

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

        updateButton.setEnabled(false);
        updateButton.setText("Updating...");

        new Thread(() -> {
            try {
                currentTask.title = title;
                currentTask.subject = subject;
                currentTask.dueDate = dueDate + " " + time;
                currentTask.durationMinutes = duration;

                Log.d("EditTaskActivity", "Task object updated - Duration: " + currentTask.durationMinutes);
                Log.d("EditTaskActivity", "Attempting to update task in database...");

                db.taskDao().update(currentTask);

                Log.d("EditTaskActivity", "Task updated in database");

                runOnUiThread(() -> {
                    try {
                        // ✅ CHANGED: Use AlarmManager instead of WorkManager
                        AlarmReminderUtils.cancelAlarmReminders(getApplicationContext(), (int) currentTask.id);
                        Log.d("EditTaskActivity", "Cancelled old alarm reminders for task: " + currentTask.id);

                        if (!currentTask.isCompleted) {
                            int reminderHourToUse = (reminderHour >= 0) ? reminderHour : 8;
                            int reminderMinuteToUse = (reminderMinute >= 0) ? reminderMinute : 0;

                            // ✅ CHANGED: Use AlarmManager instead of WorkManager
                            AlarmReminderUtils.scheduleAlarmReminder(getApplicationContext(), currentTask, reminderHourToUse, reminderMinuteToUse);

                            String reminderMsg = (reminderHour >= 0) ?
                                    "Task updated with reminder at " + String.format("%02d:%02d", reminderHourToUse, reminderMinuteToUse) :
                                    "Task updated with default 8:00 AM reminders";

                            Toast.makeText(EditTaskActivity.this, reminderMsg, Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(EditTaskActivity.this, "Task updated (no reminders for completed tasks)", Toast.LENGTH_SHORT).show();
                        }

                        finish();
                    } catch (Exception e) {
                        Log.e("EditTaskActivity", "Error updating reminders", e);
                        Toast.makeText(EditTaskActivity.this, "Task updated but reminder failed", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });

            } catch (Exception e) {
                Log.e("EditTaskActivity", "Error updating task", e);
                runOnUiThread(() -> {
                    Toast.makeText(EditTaskActivity.this, "Error updating task: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    updateButton.setEnabled(true);
                    updateButton.setText("Update Task");
                });
            }
        }).start();
    }
}