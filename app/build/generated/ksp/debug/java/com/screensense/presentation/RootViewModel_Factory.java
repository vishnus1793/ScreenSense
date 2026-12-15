package com.screensense.presentation;

import com.screensense.data.settings.SettingsRepository;
import com.screensense.data.usage.UsageAccessChecker;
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
public final class RootViewModel_Factory implements Factory<RootViewModel> {
  private final Provider<SettingsRepository> settingsProvider;

  private final Provider<UsageAccessChecker> accessProvider;

  public RootViewModel_Factory(Provider<SettingsRepository> settingsProvider,
      Provider<UsageAccessChecker> accessProvider) {
    this.settingsProvider = settingsProvider;
    this.accessProvider = accessProvider;
  }

  @Override
  public RootViewModel get() {
    return newInstance(settingsProvider.get(), accessProvider.get());
  }

  public static RootViewModel_Factory create(Provider<SettingsRepository> settingsProvider,
      Provider<UsageAccessChecker> accessProvider) {
    return new RootViewModel_Factory(settingsProvider, accessProvider);
  }

  public static RootViewModel newInstance(SettingsRepository settings, UsageAccessChecker access) {
    return new RootViewModel(settings, access);
  }
}
