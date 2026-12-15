package com.screensense.data.export;

import android.content.Context;
import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.usage.UsageCollector;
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
public final class ReportLoader_Factory implements Factory<ReportLoader> {
  private final Provider<Context> ctxProvider;

  private final Provider<ScreenSenseDatabase> dbProvider;

  private final Provider<UsageCollector> collectorProvider;

  public ReportLoader_Factory(Provider<Context> ctxProvider,
      Provider<ScreenSenseDatabase> dbProvider, Provider<UsageCollector> collectorProvider) {
    this.ctxProvider = ctxProvider;
    this.dbProvider = dbProvider;
    this.collectorProvider = collectorProvider;
  }

  @Override
  public ReportLoader get() {
    return newInstance(ctxProvider.get(), dbProvider.get(), collectorProvider.get());
  }

  public static ReportLoader_Factory create(Provider<Context> ctxProvider,
      Provider<ScreenSenseDatabase> dbProvider, Provider<UsageCollector> collectorProvider) {
    return new ReportLoader_Factory(ctxProvider, dbProvider, collectorProvider);
  }

  public static ReportLoader newInstance(Context ctx, ScreenSenseDatabase db,
      UsageCollector collector) {
    return new ReportLoader(ctx, db, collector);
  }
}
