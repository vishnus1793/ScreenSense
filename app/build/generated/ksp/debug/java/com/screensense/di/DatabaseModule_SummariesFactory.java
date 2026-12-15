package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.DailySummaryDao;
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
public final class DatabaseModule_SummariesFactory implements Factory<DailySummaryDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_SummariesFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public DailySummaryDao get() {
    return summaries(dProvider.get());
  }

  public static DatabaseModule_SummariesFactory create(Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_SummariesFactory(dProvider);
  }

  public static DailySummaryDao summaries(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.summaries(d));
  }
}
