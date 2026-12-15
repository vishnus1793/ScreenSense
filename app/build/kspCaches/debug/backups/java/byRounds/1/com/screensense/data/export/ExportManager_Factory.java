package com.screensense.data.export;

import android.content.Context;
import com.screensense.data.local.dao.ExportRecordDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ExportManager_Factory implements Factory<ExportManager> {
  private final Provider<Context> ctxProvider;

  private final Provider<ReportLoader> loaderProvider;

  private final Provider<ExportRecordDao> recordsProvider;

  public ExportManager_Factory(Provider<Context> ctxProvider, Provider<ReportLoader> loaderProvider,
      Provider<ExportRecordDao> recordsProvider) {
    this.ctxProvider = ctxProvider;
    this.loaderProvider = loaderProvider;
    this.recordsProvider = recordsProvider;
  }

  @Override
  public ExportManager get() {
    return newInstance(ctxProvider.get(), loaderProvider.get(), recordsProvider.get());
  }

  public static ExportManager_Factory create(Provider<Context> ctxProvider,
      Provider<ReportLoader> loaderProvider, Provider<ExportRecordDao> recordsProvider) {
    return new ExportManager_Factory(ctxProvider, loaderProvider, recordsProvider);
  }

  public static ExportManager newInstance(Context ctx, ReportLoader loader,
      ExportRecordDao records) {
    return new ExportManager(ctx, loader, records);
  }
}
