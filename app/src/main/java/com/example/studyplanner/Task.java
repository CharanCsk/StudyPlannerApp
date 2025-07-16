package com.example.studyplanner;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String subject;

    @ColumnInfo(name = "dueDate")
    public String dueDate;

    @ColumnInfo(name = "dueTime")  // ✅ NEW FIELD for time only (e.g., 08:00)
    public String dueTime;

    public boolean isCompleted;

    public int durationMinutes;
    public boolean isScheduled;
}
