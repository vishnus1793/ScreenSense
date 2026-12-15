package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.ExportRecordDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class DatabaseModule_ExportRecordsFactory implements Factory<ExportRecordDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_ExportRecordsFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public ExportRecordDao get() {
    return exportRecords(dProvider.get());
  }

  public static DatabaseModule_ExportRecordsFactory create(
      Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_ExportRecordsFactory(dProvider);
  }

  public static ExportRecordDao exportRecords(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.exportRecords(d));
  }
}
