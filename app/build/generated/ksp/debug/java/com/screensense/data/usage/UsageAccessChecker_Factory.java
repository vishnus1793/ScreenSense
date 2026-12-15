package com.screensense.data.usage;

import android.content.Context;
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
public final class UsageAccessChecker_Factory implements Factory<UsageAccessChecker> {
  private final Provider<Context> ctxProvider;

  public UsageAccessChecker_Factory(Provider<Context> ctxProvider) {
    this.ctxProvider = ctxProvider;
  }

  @Override
  public UsageAccessChecker get() {
    return newInstance(ctxProvider.get());
  }

  public static UsageAccessChecker_Factory create(Provider<Context> ctxProvider) {
    return new UsageAccessChecker_Factory(ctxProvider);
  }

  public static UsageAccessChecker newInstance(Context ctx) {
    return new UsageAccessChecker(ctx);
  }
}
