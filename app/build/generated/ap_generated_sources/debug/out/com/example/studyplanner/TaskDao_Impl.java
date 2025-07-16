package com.example.studyplanner;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class TaskDao_Impl implements TaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Task> __insertionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __deletionAdapterOfTask;

  private final EntityDeletionOrUpdateAdapter<Task> __updateAdapterOfTask;

  private final SharedSQLiteStatement __preparedStmtOfDeleteScheduledSessionsForTask;

  public TaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTask = new EntityInsertionAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `tasks` (`id`,`title`,`subject`,`dueDate`,`dueTime`,`isCompleted`,`durationMinutes`,`isScheduled`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
        if (entity.title == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.title);
        }
        if (entity.subject == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.subject);
        }
        if (entity.dueDate == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dueDate);
        }
        if (entity.dueTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.dueTime);
        }
        final int _tmp = entity.isCompleted ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.durationMinutes);
        final int _tmp_1 = entity.isScheduled ? 1 : 0;
        statement.bindLong(8, _tmp_1);
      }
    };
    this.__deletionAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tasks` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfTask = new EntityDeletionOrUpdateAdapter<Task>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`subject` = ?,`dueDate` = ?,`dueTime` = ?,`isCompleted` = ?,`durationMinutes` = ?,`isScheduled` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Task entity) {
        statement.bindLong(1, entity.id);
        if (entity.title == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.title);
        }
        if (entity.subject == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.subject);
        }
        if (entity.dueDate == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dueDate);
        }
        if (entity.dueTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.dueTime);
        }
        final int _tmp = entity.isCompleted ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.durationMinutes);
        final int _tmp_1 = entity.isScheduled ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        statement.bindLong(9, entity.id);
      }
    };
    this.__preparedStmtOfDeleteScheduledSessionsForTask = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM scheduled_sessions WHERE taskId = ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfTask.insert(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertAndReturnId(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfTask.insertAndReturnId(task);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfTask.handle(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Task task) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfTask.handle(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteTaskAndScheduledSessions(final Task task) {
    __db.beginTransaction();
    try {
      TaskDao.super.deleteTaskAndScheduledSessions(task);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteScheduledSessionsForTask(final long taskId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteScheduledSessionsForTask.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, taskId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteScheduledSessionsForTask.release(_stmt);
    }
  }

  @Override
  public List<Task> getAllTasks() {
    final String _sql = "SELECT * FROM tasks";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
      final int _cursorIndexOfIsScheduled = CursorUtil.getColumnIndexOrThrow(_cursor, "isScheduled");
      final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Task _item;
        _item = new Task();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfSubject)) {
          _item.subject = null;
        } else {
          _item.subject = _cursor.getString(_cursorIndexOfSubject);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfDueTime)) {
          _item.dueTime = null;
        } else {
          _item.dueTime = _cursor.getString(_cursorIndexOfDueTime);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _item.isCompleted = _tmp != 0;
        _item.durationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsScheduled);
        _item.isScheduled = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public Task getTaskById(final long taskId) {
    final String _sql = "SELECT * FROM tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, taskId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
      final int _cursorIndexOfIsScheduled = CursorUtil.getColumnIndexOrThrow(_cursor, "isScheduled");
      final Task _result;
      if (_cursor.moveToFirst()) {
        _result = new Task();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _result.title = null;
        } else {
          _result.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfSubject)) {
          _result.subject = null;
        } else {
          _result.subject = _cursor.getString(_cursorIndexOfSubject);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _result.dueDate = null;
        } else {
          _result.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfDueTime)) {
          _result.dueTime = null;
        } else {
          _result.dueTime = _cursor.getString(_cursorIndexOfDueTime);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _result.isCompleted = _tmp != 0;
        _result.durationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsScheduled);
        _result.isScheduled = _tmp_1 != 0;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Task> getUnscheduledTasksSortedByDeadline() {
    final String _sql = "SELECT * FROM tasks WHERE isScheduled = 0 AND durationMinutes > 0 ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
      final int _cursorIndexOfIsScheduled = CursorUtil.getColumnIndexOrThrow(_cursor, "isScheduled");
      final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Task _item;
        _item = new Task();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfSubject)) {
          _item.subject = null;
        } else {
          _item.subject = _cursor.getString(_cursorIndexOfSubject);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfDueTime)) {
          _item.dueTime = null;
        } else {
          _item.dueTime = _cursor.getString(_cursorIndexOfDueTime);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _item.isCompleted = _tmp != 0;
        _item.durationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsScheduled);
        _item.isScheduled = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Task> getActiveTasksWithDueDates() {
    final String _sql = "SELECT * FROM tasks WHERE isCompleted = 0 AND dueDate IS NOT NULL";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfDueTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dueTime");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
      final int _cursorIndexOfIsScheduled = CursorUtil.getColumnIndexOrThrow(_cursor, "isScheduled");
      final List<Task> _result = new ArrayList<Task>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Task _item;
        _item = new Task();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfSubject)) {
          _item.subject = null;
        } else {
          _item.subject = _cursor.getString(_cursorIndexOfSubject);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfDueTime)) {
          _item.dueTime = null;
        } else {
          _item.dueTime = _cursor.getString(_cursorIndexOfDueTime);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _item.isCompleted = _tmp != 0;
        _item.durationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsScheduled);
        _item.isScheduled = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
