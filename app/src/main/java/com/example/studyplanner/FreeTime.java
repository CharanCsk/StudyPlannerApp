package com.example.studyplanner;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "free_time_slots")
public class FreeTime {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String fromTime;
    public String toTime;
    public String dayOfWeek;

    public FreeTime(String fromTime, String toTime, String dayOfWeek) {
        this.fromTime = fromTime;
        this.toTime = toTime;
        this.dayOfWeek = dayOfWeek;
    }
}
