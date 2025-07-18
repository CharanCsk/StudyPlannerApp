package com.example.studyplanner;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FreeTimeDao {
    @Insert
    void insert(FreeTime freeTime);

    @Query("SELECT * FROM free_time_slots ORDER BY dayOfWeek, fromTime ASC")
    List<FreeTime> getAll();

    @Query("DELETE FROM free_time_slots")
    void deleteAll();

    @Delete
    void delete(FreeTime freeTime);
}
