package com.screensense.presentation.export;

import android.content.Context;
import com.screensense.data.export.ExportManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class ExportViewModel_Factory implements Factory<ExportViewModel> {
  private final Provider<ExportManager> managerProvider;

  private final Provider<Context> ctxProvider;

  public ExportViewModel_Factory(Provider<ExportManager> managerProvider,
      Provider<Context> ctxProvider) {
    this.managerProvider = managerProvider;
    this.ctxProvider = ctxProvider;
  }

  @Override
  public ExportViewModel get() {
    return newInstance(managerProvider.get(), ctxProvider.get());
  }

  public static ExportViewModel_Factory create(Provider<ExportManager> managerProvider,
      Provider<Context> ctxProvider) {
    return new ExportViewModel_Factory(managerProvider, ctxProvider);
  }

  public static ExportViewModel newInstance(ExportManager manager, Context ctx) {
    return new ExportViewModel(manager, ctx);
  }
}
