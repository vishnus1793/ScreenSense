package com.screensense.presentation.calibration;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.usage.UsageCollector;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class CalibrationViewModel_Factory implements Factory<CalibrationViewModel> {
  private final Provider<ScreenSenseDatabase> dbProvider;

  private final Provider<UsageCollector> collectorProvider;

  public CalibrationViewModel_Factory(Provider<ScreenSenseDatabase> dbProvider,
      Provider<UsageCollector> collectorProvider) {
    this.dbProvider = dbProvider;
    this.collectorProvider = collectorProvider;
  }

  @Override
  public CalibrationViewModel get() {
    return newInstance(dbProvider.get(), collectorProvider.get());
  }

  public static CalibrationViewModel_Factory create(Provider<ScreenSenseDatabase> dbProvider,
      Provider<UsageCollector> collectorProvider) {
    return new CalibrationViewModel_Factory(dbProvider, collectorProvider);
  }

  public static CalibrationViewModel newInstance(ScreenSenseDatabase db, UsageCollector collector) {
    return new CalibrationViewModel(db, collector);
  }
}
