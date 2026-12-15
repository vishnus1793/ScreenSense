package com.screensense.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.screensense.data.local.entity.DailySummaryEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailySummaryDao_Impl implements DailySummaryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailySummaryEntity> __insertionAdapterOfDailySummaryEntity;

  public DailySummaryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailySummaryEntity = new EntityInsertionAdapter<DailySummaryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_summary` (`id`,`date`,`totalScreenTime`,`productiveTime`,`entertainmentTime`,`appLaunchCount`,`sessionCount`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailySummaryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDate());
        statement.bindLong(3, entity.getTotalScreenTime());
        statement.bindLong(4, entity.getProductiveTime());
        statement.bindLong(5, entity.getEntertainmentTime());
        statement.bindLong(6, entity.getAppLaunchCount());
        statement.bindLong(7, entity.getSessionCount());
      }
    };
  }

  @Override
  public Object upsert(final DailySummaryEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailySummaryEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<DailySummaryEntity> observe(final String date) {
    final String _sql = "SELECT * FROM daily_summary WHERE date = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summary"}, new Callable<DailySummaryEntity>() {
      @Override
      @Nullable
      public DailySummaryEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalScreenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenTime");
          final int _cursorIndexOfProductiveTime = CursorUtil.getColumnIndexOrThrow(_cursor, "productiveTime");
          final int _cursorIndexOfEntertainmentTime = CursorUtil.getColumnIndexOrThrow(_cursor, "entertainmentTime");
          final int _cursorIndexOfAppLaunchCount = CursorUtil.getColumnIndexOrThrow(_cursor, "appLaunchCount");
          final int _cursorIndexOfSessionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionCount");
          final DailySummaryEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpTotalScreenTime;
            _tmpTotalScreenTime = _cursor.getLong(_cursorIndexOfTotalScreenTime);
            final long _tmpProductiveTime;
            _tmpProductiveTime = _cursor.getLong(_cursorIndexOfProductiveTime);
            final long _tmpEntertainmentTime;
            _tmpEntertainmentTime = _cursor.getLong(_cursorIndexOfEntertainmentTime);
            final int _tmpAppLaunchCount;
            _tmpAppLaunchCount = _cursor.getInt(_cursorIndexOfAppLaunchCount);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            _result = new DailySummaryEntity(_tmpId,_tmpDate,_tmpTotalScreenTime,_tmpProductiveTime,_tmpEntertainmentTime,_tmpAppLaunchCount,_tmpSessionCount);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object range(final String from, final String to,
      final Continuation<? super List<DailySummaryEntity>> $completion) {
    final String _sql = "SELECT * FROM daily_summary WHERE date BETWEEN ? AND ? ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, from);
    _argIndex = 2;
    _statement.bindString(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DailySummaryEntity>>() {
      @Override
      @NonNull
      public List<DailySummaryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfTotalScreenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScreenTime");
          final int _cursorIndexOfProductiveTime = CursorUtil.getColumnIndexOrThrow(_cursor, "productiveTime");
          final int _cursorIndexOfEntertainmentTime = CursorUtil.getColumnIndexOrThrow(_cursor, "entertainmentTime");
          final int _cursorIndexOfAppLaunchCount = CursorUtil.getColumnIndexOrThrow(_cursor, "appLaunchCount");
          final int _cursorIndexOfSessionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionCount");
          final List<DailySummaryEntity> _result = new ArrayList<DailySummaryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailySummaryEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final long _tmpTotalScreenTime;
            _tmpTotalScreenTime = _cursor.getLong(_cursorIndexOfTotalScreenTime);
            final long _tmpProductiveTime;
            _tmpProductiveTime = _cursor.getLong(_cursorIndexOfProductiveTime);
            final long _tmpEntertainmentTime;
            _tmpEntertainmentTime = _cursor.getLong(_cursorIndexOfEntertainmentTime);
            final int _tmpAppLaunchCount;
            _tmpAppLaunchCount = _cursor.getInt(_cursorIndexOfAppLaunchCount);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            _item = new DailySummaryEntity(_tmpId,_tmpDate,_tmpTotalScreenTime,_tmpProductiveTime,_tmpEntertainmentTime,_tmpAppLaunchCount,_tmpSessionCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
