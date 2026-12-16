package com.screensense.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.screensense.data.local.entity.AppFilterEntity;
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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppFilterDao_Impl implements AppFilterDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppFilterEntity> __insertionAdapterOfAppFilterEntity;

  private final EntityInsertionAdapter<AppFilterEntity> __insertionAdapterOfAppFilterEntity_1;

  public AppFilterDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppFilterEntity = new EntityInsertionAdapter<AppFilterEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `app_filter` (`packageName`,`ignored`,`auto`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppFilterEntity entity) {
        statement.bindString(1, entity.getPackageName());
        final int _tmp = entity.getIgnored() ? 1 : 0;
        statement.bindLong(2, _tmp);
        final int _tmp_1 = entity.getAuto() ? 1 : 0;
        statement.bindLong(3, _tmp_1);
      }
    };
    this.__insertionAdapterOfAppFilterEntity_1 = new EntityInsertionAdapter<AppFilterEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_filter` (`packageName`,`ignored`,`auto`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppFilterEntity entity) {
        statement.bindString(1, entity.getPackageName());
        final int _tmp = entity.getIgnored() ? 1 : 0;
        statement.bindLong(2, _tmp);
        final int _tmp_1 = entity.getAuto() ? 1 : 0;
        statement.bindLong(3, _tmp_1);
      }
    };
  }

  @Override
  public Object insertIfAbsent(final List<AppFilterEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppFilterEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final AppFilterEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppFilterEntity_1.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAll(final Continuation<? super List<AppFilterEntity>> $completion) {
    final String _sql = "SELECT * FROM app_filter";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppFilterEntity>>() {
      @Override
      @NonNull
      public List<AppFilterEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfIgnored = CursorUtil.getColumnIndexOrThrow(_cursor, "ignored");
          final int _cursorIndexOfAuto = CursorUtil.getColumnIndexOrThrow(_cursor, "auto");
          final List<AppFilterEntity> _result = new ArrayList<AppFilterEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppFilterEntity _item;
            final String _tmpPackageName;
            _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            final boolean _tmpIgnored;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIgnored);
            _tmpIgnored = _tmp != 0;
            final boolean _tmpAuto;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfAuto);
            _tmpAuto = _tmp_1 != 0;
            _item = new AppFilterEntity(_tmpPackageName,_tmpIgnored,_tmpAuto);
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
