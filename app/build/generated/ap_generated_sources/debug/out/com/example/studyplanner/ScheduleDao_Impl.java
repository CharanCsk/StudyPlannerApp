package com.example.studyplanner;

import android.database.Cursor;
import androidx.annotation.NonNull;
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
public final class ScheduleDao_Impl implements ScheduleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ScheduledStudySession> __insertionAdapterOfScheduledStudySession;

  private final EntityInsertionAdapter<ScheduledStudySession> __insertionAdapterOfScheduledStudySession_1;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllSessions;

  public ScheduleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfScheduledStudySession = new EntityInsertionAdapter<ScheduledStudySession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `scheduled_sessions` (`id`,`taskId`,`day`,`startTime`,`endTime`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ScheduledStudySession entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.taskId);
        if (entity.day == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.day);
        }
        if (entity.startTime == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.startTime);
        }
        if (entity.endTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.endTime);
        }
      }
    };
    this.__insertionAdapterOfScheduledStudySession_1 = new EntityInsertionAdapter<ScheduledStudySession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `scheduled_sessions` (`id`,`taskId`,`day`,`startTime`,`endTime`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ScheduledStudySession entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.taskId);
        if (entity.day == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.day);
        }
        if (entity.startTime == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.startTime);
        }
        if (entity.endTime == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.endTime);
        }
      }
    };
    this.__preparedStmtOfDeleteAllSessions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM scheduled_sessions";
        return _query;
      }
    };
  }

  @Override
  public void insert(final ScheduledStudySession session) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfScheduledStudySession.insert(session);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<ScheduledStudySession> sessions) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfScheduledStudySession_1.insert(sessions);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteAllSessions() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllSessions.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteAllSessions.release(_stmt);
    }
  }

  @Override
  public List<ScheduledStudySession> getAllScheduledSessions() {
    final String _sql = "SELECT * FROM scheduled_sessions ORDER BY day, startTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTaskId = CursorUtil.getColumnIndexOrThrow(_cursor, "taskId");
      final int _cursorIndexOfDay = CursorUtil.getColumnIndexOrThrow(_cursor, "day");
      final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
      final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
      final List<ScheduledStudySession> _result = new ArrayList<ScheduledStudySession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ScheduledStudySession _item;
        _item = new ScheduledStudySession();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _item.taskId = _cursor.getLong(_cursorIndexOfTaskId);
        if (_cursor.isNull(_cursorIndexOfDay)) {
          _item.day = null;
        } else {
          _item.day = _cursor.getString(_cursorIndexOfDay);
        }
        if (_cursor.isNull(_cursorIndexOfStartTime)) {
          _item.startTime = null;
        } else {
          _item.startTime = _cursor.getString(_cursorIndexOfStartTime);
        }
        if (_cursor.isNull(_cursorIndexOfEndTime)) {
          _item.endTime = null;
        } else {
          _item.endTime = _cursor.getString(_cursorIndexOfEndTime);
        }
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
