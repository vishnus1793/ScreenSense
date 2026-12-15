package com.screensense.di;

import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.AppCategoryDao;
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
public final class DatabaseModule_CategoriesFactory implements Factory<AppCategoryDao> {
  private final Provider<ScreenSenseDatabase> dProvider;

  public DatabaseModule_CategoriesFactory(Provider<ScreenSenseDatabase> dProvider) {
    this.dProvider = dProvider;
  }

  @Override
  public AppCategoryDao get() {
    return categories(dProvider.get());
  }

  public static DatabaseModule_CategoriesFactory create(Provider<ScreenSenseDatabase> dProvider) {
    return new DatabaseModule_CategoriesFactory(dProvider);
  }

  public static AppCategoryDao categories(ScreenSenseDatabase d) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.categories(d));
  }
}
