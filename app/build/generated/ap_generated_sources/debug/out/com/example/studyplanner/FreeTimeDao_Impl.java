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
public final class FreeTimeDao_Impl implements FreeTimeDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FreeTime> __insertionAdapterOfFreeTime;

  private final EntityDeletionOrUpdateAdapter<FreeTime> __deletionAdapterOfFreeTime;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public FreeTimeDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFreeTime = new EntityInsertionAdapter<FreeTime>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `free_time_slots` (`id`,`fromTime`,`toTime`,`dayOfWeek`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final FreeTime entity) {
        statement.bindLong(1, entity.id);
        if (entity.fromTime == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.fromTime);
        }
        if (entity.toTime == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.toTime);
        }
        if (entity.dayOfWeek == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dayOfWeek);
        }
      }
    };
    this.__deletionAdapterOfFreeTime = new EntityDeletionOrUpdateAdapter<FreeTime>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `free_time_slots` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final FreeTime entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM free_time_slots";
        return _query;
      }
    };
  }

  @Override
  public void insert(final FreeTime freeTime) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfFreeTime.insert(freeTime);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final FreeTime freeTime) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfFreeTime.handle(freeTime);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteAll() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteAll.release(_stmt);
    }
  }

  @Override
  public List<FreeTime> getAll() {
    final String _sql = "SELECT * FROM free_time_slots ORDER BY dayOfWeek, fromTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfFromTime = CursorUtil.getColumnIndexOrThrow(_cursor, "fromTime");
      final int _cursorIndexOfToTime = CursorUtil.getColumnIndexOrThrow(_cursor, "toTime");
      final int _cursorIndexOfDayOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "dayOfWeek");
      final List<FreeTime> _result = new ArrayList<FreeTime>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final FreeTime _item;
        final String _tmpFromTime;
        if (_cursor.isNull(_cursorIndexOfFromTime)) {
          _tmpFromTime = null;
        } else {
          _tmpFromTime = _cursor.getString(_cursorIndexOfFromTime);
        }
        final String _tmpToTime;
        if (_cursor.isNull(_cursorIndexOfToTime)) {
          _tmpToTime = null;
        } else {
          _tmpToTime = _cursor.getString(_cursorIndexOfToTime);
        }
        final String _tmpDayOfWeek;
        if (_cursor.isNull(_cursorIndexOfDayOfWeek)) {
          _tmpDayOfWeek = null;
        } else {
          _tmpDayOfWeek = _cursor.getString(_cursorIndexOfDayOfWeek);
        }
        _item = new FreeTime(_tmpFromTime,_tmpToTime,_tmpDayOfWeek);
        _item.id = _cursor.getInt(_cursorIndexOfId);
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
