package com.example.studyplanner;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "scheduled_sessions",
        foreignKeys = @ForeignKey(entity = Task.class,
                parentColumns = "id",
                childColumns = "taskId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index(value = "taskId")})
public class ScheduledStudySession {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public long taskId;
    public String day;
    public String startTime;
    public String endTime;

    public ScheduledStudySession(long taskId, String day, String startTime, String endTime) {
        this.taskId = taskId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public ScheduledStudySession() {}
}
