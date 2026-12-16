package com.screensense.data.usage;

import android.content.Context;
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
public final class SystemAppDetector_Factory implements Factory<SystemAppDetector> {
  private final Provider<Context> ctxProvider;

  public SystemAppDetector_Factory(Provider<Context> ctxProvider) {
    this.ctxProvider = ctxProvider;
  }

  @Override
  public SystemAppDetector get() {
    return newInstance(ctxProvider.get());
  }

  public static SystemAppDetector_Factory create(Provider<Context> ctxProvider) {
    return new SystemAppDetector_Factory(ctxProvider);
  }

  public static SystemAppDetector newInstance(Context ctx) {
    return new SystemAppDetector(ctx);
  }
}
