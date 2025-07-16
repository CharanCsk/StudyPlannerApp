package com.example.studyplanner;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ScheduleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ScheduledStudySession session);

    @Insert
    void insertAll(List<ScheduledStudySession> sessions);

    @Query("SELECT * FROM scheduled_sessions ORDER BY day, startTime ASC")
    List<ScheduledStudySession> getAllScheduledSessions();

    @Query("DELETE FROM scheduled_sessions")
    void deleteAllSessions(); // ✅ used by ScheduleGenerator

}
