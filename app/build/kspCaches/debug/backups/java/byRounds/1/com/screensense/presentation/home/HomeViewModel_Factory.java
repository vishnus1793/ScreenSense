package com.screensense.presentation.home;

import com.screensense.data.export.ReportLoader;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<ReportLoader> loaderProvider;

  private final Provider<UsageAccessChecker> accessProvider;

  public HomeViewModel_Factory(Provider<ReportLoader> loaderProvider,
      Provider<UsageAccessChecker> accessProvider) {
    this.loaderProvider = loaderProvider;
    this.accessProvider = accessProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(loaderProvider.get(), accessProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<ReportLoader> loaderProvider,
      Provider<UsageAccessChecker> accessProvider) {
    return new HomeViewModel_Factory(loaderProvider, accessProvider);
  }

  public static HomeViewModel newInstance(ReportLoader loader, UsageAccessChecker access) {
    return new HomeViewModel(loader, access);
  }
}
