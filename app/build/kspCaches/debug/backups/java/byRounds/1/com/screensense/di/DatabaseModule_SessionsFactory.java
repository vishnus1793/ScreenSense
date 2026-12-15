package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.SessionDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_SessionsFactory implements Factory<SessionDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_SessionsFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public SessionDao get() {
    return sessions(dProvider.get());
  }

  public static DatabaseModule_SessionsFactory create(Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_SessionsFactory(dProvider);
  }

  public static SessionDao sessions(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.sessions(d));
  }
}
