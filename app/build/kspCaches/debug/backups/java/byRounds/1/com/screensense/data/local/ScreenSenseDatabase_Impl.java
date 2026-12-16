package com.screensense.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.screensense.data.local.dao.AppCategoryDao;
import com.screensense.data.local.dao.AppCategoryDao_Impl;
import com.screensense.data.local.dao.AppFilterDao;
import com.screensense.data.local.dao.AppFilterDao_Impl;
import com.screensense.data.local.dao.AppUsageDao;
import com.screensense.data.local.dao.AppUsageDao_Impl;
import com.screensense.data.local.dao.DailySummaryDao;
import com.screensense.data.local.dao.DailySummaryDao_Impl;
import com.screensense.data.local.dao.ExportRecordDao;
import com.screensense.data.local.dao.ExportRecordDao_Impl;
import com.screensense.data.local.dao.GoalDao;
import com.screensense.data.local.dao.GoalDao_Impl;
import com.screensense.data.local.dao.InsightDao;
import com.screensense.data.local.dao.InsightDao_Impl;
import com.screensense.data.local.dao.SessionDao;
import com.screensense.data.local.dao.SessionDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ScreenSenseDatabase_Impl extends ScreenSenseDatabase {
  private volatile SessionDao _sessionDao;

  private volatile AppUsageDao _appUsageDao;

  private volatile DailySummaryDao _dailySummaryDao;

  private volatile AppCategoryDao _appCategoryDao;

  private volatile InsightDao _insightDao;

  private volatile GoalDao _goalDao;

  private volatile ExportRecordDao _exportRecordDao;

  private volatile AppFilterDao _appFilterDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(3) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_usage` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `category` TEXT NOT NULL, `usageDate` TEXT NOT NULL, `totalDuration` INTEGER NOT NULL, `launchCount` INTEGER NOT NULL, `firstUsed` INTEGER NOT NULL, `lastUsed` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_app_usage_packageName_usageDate` ON `app_usage` (`packageName`, `usageDate`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_app_usage_usageDate` ON `app_usage` (`usageDate`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `usage_session` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `packageName` TEXT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER NOT NULL, `duration` INTEGER NOT NULL, `isEstimated` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usage_session_packageName_startTime` ON `usage_session` (`packageName`, `startTime`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_usage_session_startTime` ON `usage_session` (`startTime`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `daily_summary` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `totalScreenTime` INTEGER NOT NULL, `productiveTime` INTEGER NOT NULL, `entertainmentTime` INTEGER NOT NULL, `appLaunchCount` INTEGER NOT NULL, `sessionCount` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_daily_summary_date` ON `daily_summary` (`date`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `insight` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `category` TEXT NOT NULL, `generatedAt` INTEGER NOT NULL, `priority` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_insight_generatedAt` ON `insight` (`generatedAt`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_category` (`packageName` TEXT NOT NULL, `category` TEXT NOT NULL, `productivityType` TEXT NOT NULL, PRIMARY KEY(`packageName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `goal` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `goalType` TEXT NOT NULL, `targetDuration` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `isEnabled` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `export_record` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fileName` TEXT NOT NULL, `format` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `periodStart` TEXT NOT NULL, `periodEnd` TEXT NOT NULL, `sizeBytes` INTEGER NOT NULL, `status` TEXT NOT NULL, `filePath` TEXT NOT NULL, `configJson` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_export_record_createdAt` ON `export_record` (`createdAt`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_filter` (`packageName` TEXT NOT NULL, `ignored` INTEGER NOT NULL, `auto` INTEGER NOT NULL, PRIMARY KEY(`packageName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '45ed2f0db4887c43d6db4cca1ba729ba')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `app_usage`");
        db.execSQL("DROP TABLE IF EXISTS `usage_session`");
        db.execSQL("DROP TABLE IF EXISTS `daily_summary`");
        db.execSQL("DROP TABLE IF EXISTS `insight`");
        db.execSQL("DROP TABLE IF EXISTS `app_category`");
        db.execSQL("DROP TABLE IF EXISTS `goal`");
        db.execSQL("DROP TABLE IF EXISTS `export_record`");
        db.execSQL("DROP TABLE IF EXISTS `app_filter`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsAppUsage = new HashMap<String, TableInfo.Column>(9);
        _columnsAppUsage.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("usageDate", new TableInfo.Column("usageDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("totalDuration", new TableInfo.Column("totalDuration", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("launchCount", new TableInfo.Column("launchCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("firstUsed", new TableInfo.Column("firstUsed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppUsage.put("lastUsed", new TableInfo.Column("lastUsed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppUsage = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppUsage = new HashSet<TableInfo.Index>(2);
        _indicesAppUsage.add(new TableInfo.Index("index_app_usage_packageName_usageDate", true, Arrays.asList("packageName", "usageDate"), Arrays.asList("ASC", "ASC")));
        _indicesAppUsage.add(new TableInfo.Index("index_app_usage_usageDate", false, Arrays.asList("usageDate"), Arrays.asList("ASC")));
        final TableInfo _infoAppUsage = new TableInfo("app_usage", _columnsAppUsage, _foreignKeysAppUsage, _indicesAppUsage);
        final TableInfo _existingAppUsage = TableInfo.read(db, "app_usage");
        if (!_infoAppUsage.equals(_existingAppUsage)) {
          return new RoomOpenHelper.ValidationResult(false, "app_usage(com.screensense.data.local.entity.AppUsageEntity).\n"
                  + " Expected:\n" + _infoAppUsage + "\n"
                  + " Found:\n" + _existingAppUsage);
        }
        final HashMap<String, TableInfo.Column> _columnsUsageSession = new HashMap<String, TableInfo.Column>(6);
        _columnsUsageSession.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsageSession.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsageSession.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsageSession.put("endTime", new TableInfo.Column("endTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsageSession.put("duration", new TableInfo.Column("duration", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsageSession.put("isEstimated", new TableInfo.Column("isEstimated", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUsageSession = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUsageSession = new HashSet<TableInfo.Index>(2);
        _indicesUsageSession.add(new TableInfo.Index("index_usage_session_packageName_startTime", true, Arrays.asList("packageName", "startTime"), Arrays.asList("ASC", "ASC")));
        _indicesUsageSession.add(new TableInfo.Index("index_usage_session_startTime", false, Arrays.asList("startTime"), Arrays.asList("ASC")));
        final TableInfo _infoUsageSession = new TableInfo("usage_session", _columnsUsageSession, _foreignKeysUsageSession, _indicesUsageSession);
        final TableInfo _existingUsageSession = TableInfo.read(db, "usage_session");
        if (!_infoUsageSession.equals(_existingUsageSession)) {
          return new RoomOpenHelper.ValidationResult(false, "usage_session(com.screensense.data.local.entity.UsageSessionEntity).\n"
                  + " Expected:\n" + _infoUsageSession + "\n"
                  + " Found:\n" + _existingUsageSession);
        }
        final HashMap<String, TableInfo.Column> _columnsDailySummary = new HashMap<String, TableInfo.Column>(7);
        _columnsDailySummary.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("totalScreenTime", new TableInfo.Column("totalScreenTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("productiveTime", new TableInfo.Column("productiveTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("entertainmentTime", new TableInfo.Column("entertainmentTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("appLaunchCount", new TableInfo.Column("appLaunchCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummary.put("sessionCount", new TableInfo.Column("sessionCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDailySummary = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDailySummary = new HashSet<TableInfo.Index>(1);
        _indicesDailySummary.add(new TableInfo.Index("index_daily_summary_date", true, Arrays.asList("date"), Arrays.asList("ASC")));
        final TableInfo _infoDailySummary = new TableInfo("daily_summary", _columnsDailySummary, _foreignKeysDailySummary, _indicesDailySummary);
        final TableInfo _existingDailySummary = TableInfo.read(db, "daily_summary");
        if (!_infoDailySummary.equals(_existingDailySummary)) {
          return new RoomOpenHelper.ValidationResult(false, "daily_summary(com.screensense.data.local.entity.DailySummaryEntity).\n"
                  + " Expected:\n" + _infoDailySummary + "\n"
                  + " Found:\n" + _existingDailySummary);
        }
        final HashMap<String, TableInfo.Column> _columnsInsight = new HashMap<String, TableInfo.Column>(6);
        _columnsInsight.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInsight.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInsight.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInsight.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInsight.put("generatedAt", new TableInfo.Column("generatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInsight.put("priority", new TableInfo.Column("priority", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInsight = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInsight = new HashSet<TableInfo.Index>(1);
        _indicesInsight.add(new TableInfo.Index("index_insight_generatedAt", false, Arrays.asList("generatedAt"), Arrays.asList("ASC")));
        final TableInfo _infoInsight = new TableInfo("insight", _columnsInsight, _foreignKeysInsight, _indicesInsight);
        final TableInfo _existingInsight = TableInfo.read(db, "insight");
        if (!_infoInsight.equals(_existingInsight)) {
          return new RoomOpenHelper.ValidationResult(false, "insight(com.screensense.data.local.entity.InsightEntity).\n"
                  + " Expected:\n" + _infoInsight + "\n"
                  + " Found:\n" + _existingInsight);
        }
        final HashMap<String, TableInfo.Column> _columnsAppCategory = new HashMap<String, TableInfo.Column>(3);
        _columnsAppCategory.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppCategory.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppCategory.put("productivityType", new TableInfo.Column("productivityType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppCategory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppCategory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppCategory = new TableInfo("app_category", _columnsAppCategory, _foreignKeysAppCategory, _indicesAppCategory);
        final TableInfo _existingAppCategory = TableInfo.read(db, "app_category");
        if (!_infoAppCategory.equals(_existingAppCategory)) {
          return new RoomOpenHelper.ValidationResult(false, "app_category(com.screensense.data.local.entity.AppCategoryEntity).\n"
                  + " Expected:\n" + _infoAppCategory + "\n"
                  + " Found:\n" + _existingAppCategory);
        }
        final HashMap<String, TableInfo.Column> _columnsGoal = new HashMap<String, TableInfo.Column>(5);
        _columnsGoal.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGoal.put("goalType", new TableInfo.Column("goalType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGoal.put("targetDuration", new TableInfo.Column("targetDuration", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGoal.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGoal.put("isEnabled", new TableInfo.Column("isEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysGoal = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesGoal = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoGoal = new TableInfo("goal", _columnsGoal, _foreignKeysGoal, _indicesGoal);
        final TableInfo _existingGoal = TableInfo.read(db, "goal");
        if (!_infoGoal.equals(_existingGoal)) {
          return new RoomOpenHelper.ValidationResult(false, "goal(com.screensense.data.local.entity.GoalEntity).\n"
                  + " Expected:\n" + _infoGoal + "\n"
                  + " Found:\n" + _existingGoal);
        }
        final HashMap<String, TableInfo.Column> _columnsExportRecord = new HashMap<String, TableInfo.Column>(10);
        _columnsExportRecord.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("fileName", new TableInfo.Column("fileName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("format", new TableInfo.Column("format", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("periodStart", new TableInfo.Column("periodStart", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("periodEnd", new TableInfo.Column("periodEnd", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("sizeBytes", new TableInfo.Column("sizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("filePath", new TableInfo.Column("filePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsExportRecord.put("configJson", new TableInfo.Column("configJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysExportRecord = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesExportRecord = new HashSet<TableInfo.Index>(1);
        _indicesExportRecord.add(new TableInfo.Index("index_export_record_createdAt", false, Arrays.asList("createdAt"), Arrays.asList("ASC")));
        final TableInfo _infoExportRecord = new TableInfo("export_record", _columnsExportRecord, _foreignKeysExportRecord, _indicesExportRecord);
        final TableInfo _existingExportRecord = TableInfo.read(db, "export_record");
        if (!_infoExportRecord.equals(_existingExportRecord)) {
          return new RoomOpenHelper.ValidationResult(false, "export_record(com.screensense.data.local.entity.ExportRecordEntity).\n"
                  + " Expected:\n" + _infoExportRecord + "\n"
                  + " Found:\n" + _existingExportRecord);
        }
        final HashMap<String, TableInfo.Column> _columnsAppFilter = new HashMap<String, TableInfo.Column>(3);
        _columnsAppFilter.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppFilter.put("ignored", new TableInfo.Column("ignored", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppFilter.put("auto", new TableInfo.Column("auto", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppFilter = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppFilter = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppFilter = new TableInfo("app_filter", _columnsAppFilter, _foreignKeysAppFilter, _indicesAppFilter);
        final TableInfo _existingAppFilter = TableInfo.read(db, "app_filter");
        if (!_infoAppFilter.equals(_existingAppFilter)) {
          return new RoomOpenHelper.ValidationResult(false, "app_filter(com.screensense.data.local.entity.AppFilterEntity).\n"
                  + " Expected:\n" + _infoAppFilter + "\n"
                  + " Found:\n" + _existingAppFilter);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "45ed2f0db4887c43d6db4cca1ba729ba", "509aec3500aceae01e9343d600fcc603");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "app_usage","usage_session","daily_summary","insight","app_category","goal","export_record","app_filter");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `app_usage`");
      _db.execSQL("DELETE FROM `usage_session`");
      _db.execSQL("DELETE FROM `daily_summary`");
      _db.execSQL("DELETE FROM `insight`");
      _db.execSQL("DELETE FROM `app_category`");
      _db.execSQL("DELETE FROM `goal`");
      _db.execSQL("DELETE FROM `export_record`");
      _db.execSQL("DELETE FROM `app_filter`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(SessionDao.class, SessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AppUsageDao.class, AppUsageDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DailySummaryDao.class, DailySummaryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AppCategoryDao.class, AppCategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(InsightDao.class, InsightDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(GoalDao.class, GoalDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ExportRecordDao.class, ExportRecordDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AppFilterDao.class, AppFilterDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public SessionDao sessionDao() {
    if (_sessionDao != null) {
      return _sessionDao;
    } else {
      synchronized(this) {
        if(_sessionDao == null) {
          _sessionDao = new SessionDao_Impl(this);
        }
        return _sessionDao;
      }
    }
  }

  @Override
  public AppUsageDao appUsageDao() {
    if (_appUsageDao != null) {
      return _appUsageDao;
    } else {
      synchronized(this) {
        if(_appUsageDao == null) {
          _appUsageDao = new AppUsageDao_Impl(this);
        }
        return _appUsageDao;
      }
    }
  }

  @Override
  public DailySummaryDao dailySummaryDao() {
    if (_dailySummaryDao != null) {
      return _dailySummaryDao;
    } else {
      synchronized(this) {
        if(_dailySummaryDao == null) {
          _dailySummaryDao = new DailySummaryDao_Impl(this);
        }
        return _dailySummaryDao;
      }
    }
  }

  @Override
  public AppCategoryDao appCategoryDao() {
    if (_appCategoryDao != null) {
      return _appCategoryDao;
    } else {
      synchronized(this) {
        if(_appCategoryDao == null) {
          _appCategoryDao = new AppCategoryDao_Impl(this);
        }
        return _appCategoryDao;
      }
    }
  }

  @Override
  public InsightDao insightDao() {
    if (_insightDao != null) {
      return _insightDao;
    } else {
      synchronized(this) {
        if(_insightDao == null) {
          _insightDao = new InsightDao_Impl(this);
        }
        return _insightDao;
      }
    }
  }

  @Override
  public GoalDao goalDao() {
    if (_goalDao != null) {
      return _goalDao;
    } else {
      synchronized(this) {
        if(_goalDao == null) {
          _goalDao = new GoalDao_Impl(this);
        }
        return _goalDao;
      }
    }
  }

  @Override
  public ExportRecordDao exportRecordDao() {
    if (_exportRecordDao != null) {
      return _exportRecordDao;
    } else {
      synchronized(this) {
        if(_exportRecordDao == null) {
          _exportRecordDao = new ExportRecordDao_Impl(this);
        }
        return _exportRecordDao;
      }
    }
  }

  @Override
  public AppFilterDao appFilterDao() {
    if (_appFilterDao != null) {
      return _appFilterDao;
    } else {
      synchronized(this) {
        if(_appFilterDao == null) {
          _appFilterDao = new AppFilterDao_Impl(this);
        }
        return _appFilterDao;
      }
    }
  }
}
