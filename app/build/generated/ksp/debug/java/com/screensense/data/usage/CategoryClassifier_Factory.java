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
public final class CategoryClassifier_Factory implements Factory<CategoryClassifier> {
  private final Provider<Context> ctxProvider;

  public CategoryClassifier_Factory(Provider<Context> ctxProvider) {
    this.ctxProvider = ctxProvider;
  }

  @Override
  public CategoryClassifier get() {
    return newInstance(ctxProvider.get());
  }

  public static CategoryClassifier_Factory create(Provider<Context> ctxProvider) {
    return new CategoryClassifier_Factory(ctxProvider);
  }

  public static CategoryClassifier newInstance(Context ctx) {
    return new CategoryClassifier(ctx);
  }
}
