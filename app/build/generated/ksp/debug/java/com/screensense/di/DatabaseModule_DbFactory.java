package com.screensense.di;

import android.content.Context;
import com.screensense.data.local.ScreenSenseDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_DbFactory implements Factory<ScreenSenseDatabase> {
  private final Provider<Context> cProvider;

  public DatabaseModule_DbFactory(Provider<Context> cProvider) {
    this.cProvider = cProvider;
  }

  @Override
  public ScreenSenseDatabase get() {
    return db(cProvider.get());
  }

  public static DatabaseModule_DbFactory create(Provider<Context> cProvider) {
    return new DatabaseModule_DbFactory(cProvider);
  }

  public static ScreenSenseDatabase db(Context c) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.db(c));
  }
}
