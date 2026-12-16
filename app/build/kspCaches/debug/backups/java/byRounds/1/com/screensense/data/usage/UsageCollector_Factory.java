package com.screensense.data.usage;

import android.content.Context;
import com.screensense.data.local.ScreenSenseDatabase;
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
public final class UsageCollector_Factory implements Factory<UsageCollector> {
  private final Provider<Context> ctxProvider;

  private final Provider<ScreenSenseDatabase> dbProvider;

  private final Provider<UsageAccessChecker> accessProvider;

  private final Provider<CategoryClassifier> classifierProvider;

  private final Provider<SystemAppDetector> detectorProvider;

  public UsageCollector_Factory(Provider<Context> ctxProvider,
      Provider<ScreenSenseDatabase> dbProvider, Provider<UsageAccessChecker> accessProvider,
      Provider<CategoryClassifier> classifierProvider,
      Provider<SystemAppDetector> detectorProvider) {
    this.ctxProvider = ctxProvider;
    this.dbProvider = dbProvider;
    this.accessProvider = accessProvider;
    this.classifierProvider = classifierProvider;
    this.detectorProvider = detectorProvider;
  }

  @Override
  public UsageCollector get() {
    return newInstance(ctxProvider.get(), dbProvider.get(), accessProvider.get(), classifierProvider.get(), detectorProvider.get());
  }

  public static UsageCollector_Factory create(Provider<Context> ctxProvider,
      Provider<ScreenSenseDatabase> dbProvider, Provider<UsageAccessChecker> accessProvider,
      Provider<CategoryClassifier> classifierProvider,
      Provider<SystemAppDetector> detectorProvider) {
    return new UsageCollector_Factory(ctxProvider, dbProvider, accessProvider, classifierProvider, detectorProvider);
  }

  public static UsageCollector newInstance(Context ctx, ScreenSenseDatabase db,
      UsageAccessChecker access, CategoryClassifier classifier, SystemAppDetector detector) {
    return new UsageCollector(ctx, db, access, classifier, detector);
  }
}
