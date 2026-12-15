package com.screensense.presentation.onboarding;

import com.screensense.data.settings.SettingsRepository;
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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<SettingsRepository> settingsProvider;

  public OnboardingViewModel_Factory(Provider<SettingsRepository> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(settingsProvider.get());
  }

  public static OnboardingViewModel_Factory create(Provider<SettingsRepository> settingsProvider) {
    return new OnboardingViewModel_Factory(settingsProvider);
  }

  public static OnboardingViewModel newInstance(SettingsRepository settings) {
    return new OnboardingViewModel(settings);
  }
}
