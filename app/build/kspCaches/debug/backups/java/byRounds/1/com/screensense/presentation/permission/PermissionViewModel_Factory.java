package com.screensense.presentation.permission;

import com.screensense.data.settings.SettingsRepository;
import com.screensense.data.usage.NotificationAccess;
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
public final class PermissionViewModel_Factory implements Factory<PermissionViewModel> {
  private final Provider<UsageAccessChecker> accessProvider;

  private final Provider<NotificationAccess> notifProvider;

  private final Provider<SettingsRepository> settingsProvider;

  public PermissionViewModel_Factory(Provider<UsageAccessChecker> accessProvider,
      Provider<NotificationAccess> notifProvider, Provider<SettingsRepository> settingsProvider) {
    this.accessProvider = accessProvider;
    this.notifProvider = notifProvider;
    this.settingsProvider = settingsProvider;
  }

  @Override
  public PermissionViewModel get() {
    return newInstance(accessProvider.get(), notifProvider.get(), settingsProvider.get());
  }

  public static PermissionViewModel_Factory create(Provider<UsageAccessChecker> accessProvider,
      Provider<NotificationAccess> notifProvider, Provider<SettingsRepository> settingsProvider) {
    return new PermissionViewModel_Factory(accessProvider, notifProvider, settingsProvider);
  }

  public static PermissionViewModel newInstance(UsageAccessChecker access, NotificationAccess notif,
      SettingsRepository settings) {
    return new PermissionViewModel(access, notif, settings);
  }
}
