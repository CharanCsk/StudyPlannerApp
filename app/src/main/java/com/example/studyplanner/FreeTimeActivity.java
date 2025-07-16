package com.example.studyplanner;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FreeTimeActivity extends AppCompatActivity {

    private static final String TAG = "FreeTimeActivity";
    private EditText editTextFromTime, editTextToTime;
    private Spinner spinnerDayOfWeek;
    private Button buttonAddFreeSlot, buttonDeleteAllFreeSlots;
    private RecyclerView recyclerViewFreeSlots;
    private FreeTimeAdapter freeTimeAdapter;

    private AppDatabase db;
    private ExecutorService databaseExecutor;
    private Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    private final String[] daysOfWeek = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_free_time);

        db = AppDatabase.getInstance(getApplicationContext());
        databaseExecutor = Executors.newSingleThreadExecutor();

        editTextFromTime = findViewById(R.id.editTextFromTime);
        editTextToTime = findViewById(R.id.editTextToTime);
        spinnerDayOfWeek = findViewById(R.id.spinnerDayOfWeek);
        buttonAddFreeSlot = findViewById(R.id.buttonAddFreeSlot);
        buttonDeleteAllFreeSlots = findViewById(R.id.buttonDeleteAllFreeSlots); // new button
        recyclerViewFreeSlots = findViewById(R.id.recyclerViewFreeSlots);

        setupSpinner();
        setupRecyclerView();
        setupTimePickers();

        buttonAddFreeSlot.setOnClickListener(v -> addFreeTimeSlot());
        buttonDeleteAllFreeSlots.setOnClickListener(v -> deleteAllFreeTimeSlots()); // handle click

        loadFreeSlots();
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, daysOfWeek);
        spinnerDayOfWeek.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        freeTimeAdapter = new FreeTimeAdapter(this, new ArrayList<>());
        recyclerViewFreeSlots.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFreeSlots.setAdapter(freeTimeAdapter);
    }

    private void setupTimePickers() {
        editTextFromTime.setOnClickListener(v -> showTimePickerDialog(editTextFromTime));
        editTextToTime.setOnClickListener(v -> showTimePickerDialog(editTextToTime));
    }

    private void showTimePickerDialog(final EditText timeEditText) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteOfHour) -> {
                    String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                    timeEditText.setText(formattedTime);
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void addFreeTimeSlot() {
        String fromTime = editTextFromTime.getText().toString().trim();
        String toTime = editTextToTime.getText().toString().trim();
        String day = spinnerDayOfWeek.getSelectedItem().toString();

        if (TextUtils.isEmpty(fromTime) || TextUtils.isEmpty(toTime)) {
            Toast.makeText(this, "Please select both from and to times", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isTimeOrderValid(fromTime, toTime)) {
            Toast.makeText(this, "To time must be after From time", Toast.LENGTH_SHORT).show();
            return;
        }

        FreeTime freeTimeSlot = new FreeTime(fromTime, toTime, day);
        databaseExecutor.execute(() -> {
            db.freeTimeDao().insert(freeTimeSlot);
            mainThreadHandler.post(() -> {
                Toast.makeText(FreeTimeActivity.this, "Free slot added!", Toast.LENGTH_SHORT).show();
                editTextFromTime.setText("");
                editTextToTime.setText("");
                loadFreeSlots();
            });
        });
    }

    private boolean isTimeOrderValid(String fromTimeStr, String toTimeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date fromDate = sdf.parse(fromTimeStr);
            Date toDate = sdf.parse(toTimeStr);
            return toDate != null && fromDate != null && toDate.after(fromDate);
        } catch (ParseException e) {
            Log.e(TAG, "Time parsing error", e);
            return false;
        }
    }

    private void loadFreeSlots() {
        databaseExecutor.execute(() -> {
            List<FreeTime> slots = db.freeTimeDao().getAll();
            mainThreadHandler.post(() -> {
                if (slots != null) {
                    freeTimeAdapter.updateData(slots);
                }
            });
        });
    }

    private void deleteAllFreeTimeSlots() {
        databaseExecutor.execute(() -> {
            db.freeTimeDao().deleteAll();
            mainThreadHandler.post(() -> {
                Toast.makeText(this, "All free time slots deleted", Toast.LENGTH_SHORT).show();
                loadFreeSlots();
            });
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
