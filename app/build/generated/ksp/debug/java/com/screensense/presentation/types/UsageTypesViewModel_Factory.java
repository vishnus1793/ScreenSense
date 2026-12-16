package com.screensense.presentation.types;

import com.screensense.data.export.ReportLoader;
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
public final class UsageTypesViewModel_Factory implements Factory<UsageTypesViewModel> {
  private final Provider<ReportLoader> loaderProvider;

  public UsageTypesViewModel_Factory(Provider<ReportLoader> loaderProvider) {
    this.loaderProvider = loaderProvider;
  }

  @Override
  public UsageTypesViewModel get() {
    return newInstance(loaderProvider.get());
  }

  public static UsageTypesViewModel_Factory create(Provider<ReportLoader> loaderProvider) {
    return new UsageTypesViewModel_Factory(loaderProvider);
  }

  public static UsageTypesViewModel newInstance(ReportLoader loader) {
    return new UsageTypesViewModel(loader);
  }
}
