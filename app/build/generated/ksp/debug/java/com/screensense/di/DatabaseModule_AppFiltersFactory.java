package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.AppFilterDao;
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
public final class DatabaseModule_AppFiltersFactory implements Factory<AppFilterDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_AppFiltersFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public AppFilterDao get() {
    return appFilters(dProvider.get());
  }

  public static DatabaseModule_AppFiltersFactory create(Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_AppFiltersFactory(dProvider);
  }

  public static AppFilterDao appFilters(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.appFilters(d));
  }
}
