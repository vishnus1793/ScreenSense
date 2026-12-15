package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.AppUsageDao;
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
public final class DatabaseModule_AppUsageFactory implements Factory<AppUsageDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_AppUsageFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public AppUsageDao get() {
    return appUsage(dProvider.get());
  }

  public static DatabaseModule_AppUsageFactory create(Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_AppUsageFactory(dProvider);
  }

  public static AppUsageDao appUsage(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.appUsage(d));
  }
}
