package com.screensense.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.screensense.data.settings.SettingsRepository;
import com.screensense.data.usage.UsageAccessChecker;
import com.screensense.data.usage.UsageCollector;
import dagger.internal.DaggerGenerated;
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
public final class UsageCollectionWorker_Factory {
  private final Provider<UsageCollector> collectorProvider;

  private final Provider<UsageAccessChecker> accessProvider;

  private final Provider<SettingsRepository> settingsProvider;

  public UsageCollectionWorker_Factory(Provider<UsageCollector> collectorProvider,
      Provider<UsageAccessChecker> accessProvider, Provider<SettingsRepository> settingsProvider) {
    this.collectorProvider = collectorProvider;
    this.accessProvider = accessProvider;
    this.settingsProvider = settingsProvider;
  }

  public UsageCollectionWorker get(Context ctx, WorkerParameters params) {
    return newInstance(ctx, params, collectorProvider.get(), accessProvider.get(), settingsProvider.get());
  }

  public static UsageCollectionWorker_Factory create(Provider<UsageCollector> collectorProvider,
      Provider<UsageAccessChecker> accessProvider, Provider<SettingsRepository> settingsProvider) {
    return new UsageCollectionWorker_Factory(collectorProvider, accessProvider, settingsProvider);
  }

  public static UsageCollectionWorker newInstance(Context ctx, WorkerParameters params,
      UsageCollector collector, UsageAccessChecker access, SettingsRepository settings) {
    return new UsageCollectionWorker(ctx, params, collector, access, settings);
  }
}
