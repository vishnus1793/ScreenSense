package com.screensense.presentation.export;

import com.screensense.data.export.ExportManager;
import com.screensense.data.local.dao.ExportRecordDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ExportHistoryViewModel_Factory implements Factory<ExportHistoryViewModel> {
  private final Provider<ExportRecordDao> daoProvider;

  private final Provider<ExportManager> managerProvider;

  public ExportHistoryViewModel_Factory(Provider<ExportRecordDao> daoProvider,
      Provider<ExportManager> managerProvider) {
    this.daoProvider = daoProvider;
    this.managerProvider = managerProvider;
  }

  @Override
  public ExportHistoryViewModel get() {
    return newInstance(daoProvider.get(), managerProvider.get());
  }

  public static ExportHistoryViewModel_Factory create(Provider<ExportRecordDao> daoProvider,
      Provider<ExportManager> managerProvider) {
    return new ExportHistoryViewModel_Factory(daoProvider, managerProvider);
  }

  public static ExportHistoryViewModel newInstance(ExportRecordDao dao, ExportManager manager) {
    return new ExportHistoryViewModel(dao, manager);
  }
}
