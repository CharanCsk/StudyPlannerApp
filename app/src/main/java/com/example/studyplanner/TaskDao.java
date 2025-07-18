package com.example.studyplanner;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {
    @Query("SELECT * FROM tasks")
    List<Task> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskById(long taskId);

    @Insert
    void insert(Task task);

    @Insert
    long insertAndReturnId(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks WHERE isScheduled = 0 AND durationMinutes > 0 ORDER BY dueDate ASC")
    List<Task> getUnscheduledTasksSortedByDeadline();

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND dueDate IS NOT NULL")
    List<Task> getActiveTasksWithDueDates();

    @Query("DELETE FROM scheduled_sessions WHERE taskId = :taskId")
    void deleteScheduledSessionsForTask(long taskId);

    @Transaction
    default void deleteTaskAndScheduledSessions(Task task) {
        deleteScheduledSessionsForTask(task.id);
        delete(task);
    }
}
