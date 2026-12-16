package com.screensense;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.screensense.data.export.ExportManager;
import com.screensense.data.export.ReportLoader;
import com.screensense.data.local.ScreenSenseDatabase;
import com.screensense.data.local.dao.ExportRecordDao;
import com.screensense.data.settings.SettingsRepository;
import com.screensense.data.usage.CategoryClassifier;
import com.screensense.data.usage.NotificationAccess;
import com.screensense.data.usage.SystemAppDetector;
import com.screensense.data.usage.UsageAccessChecker;
import com.screensense.data.usage.UsageCollector;
import com.screensense.di.DatabaseModule_DbFactory;
import com.screensense.di.DatabaseModule_ExportRecordsFactory;
import com.screensense.presentation.RootViewModel;
import com.screensense.presentation.RootViewModel_HiltModules;
import com.screensense.presentation.calibration.CalibrationViewModel;
import com.screensense.presentation.calibration.CalibrationViewModel_HiltModules;
import com.screensense.presentation.export.ExportHistoryViewModel;
import com.screensense.presentation.export.ExportHistoryViewModel_HiltModules;
import com.screensense.presentation.export.ExportViewModel;
import com.screensense.presentation.export.ExportViewModel_HiltModules;
import com.screensense.presentation.home.HomeViewModel;
import com.screensense.presentation.home.HomeViewModel_HiltModules;
import com.screensense.presentation.onboarding.OnboardingViewModel;
import com.screensense.presentation.onboarding.OnboardingViewModel_HiltModules;
import com.screensense.presentation.permission.PermissionViewModel;
import com.screensense.presentation.permission.PermissionViewModel_HiltModules;
import com.screensense.presentation.types.UsageTypesViewModel;
import com.screensense.presentation.types.UsageTypesViewModel_HiltModules;
import com.screensense.worker.UsageCollectionWorker;
import com.screensense.worker.UsageCollectionWorker_AssistedFactory;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerScreenSenseApp_HiltComponents_SingletonC {
  private DaggerScreenSenseApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public ScreenSenseApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements ScreenSenseApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements ScreenSenseApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements ScreenSenseApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements ScreenSenseApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements ScreenSenseApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements ScreenSenseApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements ScreenSenseApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public ScreenSenseApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends ScreenSenseApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends ScreenSenseApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends ScreenSenseApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends ScreenSenseApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(8).put(LazyClassKeyProvider.com_screensense_presentation_calibration_CalibrationViewModel, CalibrationViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_export_ExportHistoryViewModel, ExportHistoryViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_export_ExportViewModel, ExportViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_home_HomeViewModel, HomeViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_onboarding_OnboardingViewModel, OnboardingViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_permission_PermissionViewModel, PermissionViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_RootViewModel, RootViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_screensense_presentation_types_UsageTypesViewModel, UsageTypesViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_screensense_presentation_home_HomeViewModel = "com.screensense.presentation.home.HomeViewModel";

      static String com_screensense_presentation_permission_PermissionViewModel = "com.screensense.presentation.permission.PermissionViewModel";

      static String com_screensense_presentation_export_ExportHistoryViewModel = "com.screensense.presentation.export.ExportHistoryViewModel";

      static String com_screensense_presentation_types_UsageTypesViewModel = "com.screensense.presentation.types.UsageTypesViewModel";

      static String com_screensense_presentation_onboarding_OnboardingViewModel = "com.screensense.presentation.onboarding.OnboardingViewModel";

      static String com_screensense_presentation_RootViewModel = "com.screensense.presentation.RootViewModel";

      static String com_screensense_presentation_calibration_CalibrationViewModel = "com.screensense.presentation.calibration.CalibrationViewModel";

      static String com_screensense_presentation_export_ExportViewModel = "com.screensense.presentation.export.ExportViewModel";

      @KeepFieldType
      HomeViewModel com_screensense_presentation_home_HomeViewModel2;

      @KeepFieldType
      PermissionViewModel com_screensense_presentation_permission_PermissionViewModel2;

      @KeepFieldType
      ExportHistoryViewModel com_screensense_presentation_export_ExportHistoryViewModel2;

      @KeepFieldType
      UsageTypesViewModel com_screensense_presentation_types_UsageTypesViewModel2;

      @KeepFieldType
      OnboardingViewModel com_screensense_presentation_onboarding_OnboardingViewModel2;

      @KeepFieldType
      RootViewModel com_screensense_presentation_RootViewModel2;

      @KeepFieldType
      CalibrationViewModel com_screensense_presentation_calibration_CalibrationViewModel2;

      @KeepFieldType
      ExportViewModel com_screensense_presentation_export_ExportViewModel2;
    }
  }

  private static final class ViewModelCImpl extends ScreenSenseApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<CalibrationViewModel> calibrationViewModelProvider;

    private Provider<ExportHistoryViewModel> exportHistoryViewModelProvider;

    private Provider<ExportViewModel> exportViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<OnboardingViewModel> onboardingViewModelProvider;

    private Provider<PermissionViewModel> permissionViewModelProvider;

    private Provider<RootViewModel> rootViewModelProvider;

    private Provider<UsageTypesViewModel> usageTypesViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.calibrationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.exportHistoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.exportViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.permissionViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.rootViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.usageTypesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(8).put(LazyClassKeyProvider.com_screensense_presentation_calibration_CalibrationViewModel, ((Provider) calibrationViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_export_ExportHistoryViewModel, ((Provider) exportHistoryViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_export_ExportViewModel, ((Provider) exportViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_home_HomeViewModel, ((Provider) homeViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_onboarding_OnboardingViewModel, ((Provider) onboardingViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_permission_PermissionViewModel, ((Provider) permissionViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_RootViewModel, ((Provider) rootViewModelProvider)).put(LazyClassKeyProvider.com_screensense_presentation_types_UsageTypesViewModel, ((Provider) usageTypesViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_screensense_presentation_onboarding_OnboardingViewModel = "com.screensense.presentation.onboarding.OnboardingViewModel";

      static String com_screensense_presentation_export_ExportHistoryViewModel = "com.screensense.presentation.export.ExportHistoryViewModel";

      static String com_screensense_presentation_home_HomeViewModel = "com.screensense.presentation.home.HomeViewModel";

      static String com_screensense_presentation_permission_PermissionViewModel = "com.screensense.presentation.permission.PermissionViewModel";

      static String com_screensense_presentation_RootViewModel = "com.screensense.presentation.RootViewModel";

      static String com_screensense_presentation_types_UsageTypesViewModel = "com.screensense.presentation.types.UsageTypesViewModel";

      static String com_screensense_presentation_export_ExportViewModel = "com.screensense.presentation.export.ExportViewModel";

      static String com_screensense_presentation_calibration_CalibrationViewModel = "com.screensense.presentation.calibration.CalibrationViewModel";

      @KeepFieldType
      OnboardingViewModel com_screensense_presentation_onboarding_OnboardingViewModel2;

      @KeepFieldType
      ExportHistoryViewModel com_screensense_presentation_export_ExportHistoryViewModel2;

      @KeepFieldType
      HomeViewModel com_screensense_presentation_home_HomeViewModel2;

      @KeepFieldType
      PermissionViewModel com_screensense_presentation_permission_PermissionViewModel2;

      @KeepFieldType
      RootViewModel com_screensense_presentation_RootViewModel2;

      @KeepFieldType
      UsageTypesViewModel com_screensense_presentation_types_UsageTypesViewModel2;

      @KeepFieldType
      ExportViewModel com_screensense_presentation_export_ExportViewModel2;

      @KeepFieldType
      CalibrationViewModel com_screensense_presentation_calibration_CalibrationViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.screensense.presentation.calibration.CalibrationViewModel 
          return (T) new CalibrationViewModel(singletonCImpl.dbProvider.get(), singletonCImpl.usageCollectorProvider.get());

          case 1: // com.screensense.presentation.export.ExportHistoryViewModel 
          return (T) new ExportHistoryViewModel(singletonCImpl.exportRecordDao(), singletonCImpl.exportManagerProvider.get());

          case 2: // com.screensense.presentation.export.ExportViewModel 
          return (T) new ExportViewModel(singletonCImpl.exportManagerProvider.get(), ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.screensense.presentation.home.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.reportLoaderProvider.get(), singletonCImpl.usageAccessCheckerProvider.get());

          case 4: // com.screensense.presentation.onboarding.OnboardingViewModel 
          return (T) new OnboardingViewModel(singletonCImpl.settingsRepositoryProvider.get());

          case 5: // com.screensense.presentation.permission.PermissionViewModel 
          return (T) new PermissionViewModel(singletonCImpl.usageAccessCheckerProvider.get(), singletonCImpl.notificationAccessProvider.get(), singletonCImpl.settingsRepositoryProvider.get());

          case 6: // com.screensense.presentation.RootViewModel 
          return (T) new RootViewModel(singletonCImpl.settingsRepositoryProvider.get(), singletonCImpl.usageAccessCheckerProvider.get());

          case 7: // com.screensense.presentation.types.UsageTypesViewModel 
          return (T) new UsageTypesViewModel(singletonCImpl.reportLoaderProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends ScreenSenseApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends ScreenSenseApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends ScreenSenseApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<ScreenSenseDatabase> dbProvider;

    private Provider<UsageAccessChecker> usageAccessCheckerProvider;

    private Provider<UsageCollector> usageCollectorProvider;

    private Provider<SettingsRepository> settingsRepositoryProvider;

    private Provider<UsageCollectionWorker_AssistedFactory> usageCollectionWorker_AssistedFactoryProvider;

    private Provider<ReportLoader> reportLoaderProvider;

    private Provider<ExportManager> exportManagerProvider;

    private Provider<NotificationAccess> notificationAccessProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private CategoryClassifier categoryClassifier() {
      return new CategoryClassifier(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule));
    }

    private SystemAppDetector systemAppDetector() {
      return new SystemAppDetector(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule));
    }

    private Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return Collections.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>singletonMap("com.screensense.worker.UsageCollectionWorker", ((Provider) usageCollectionWorker_AssistedFactoryProvider));
    }

    private HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    private ExportRecordDao exportRecordDao() {
      return DatabaseModule_ExportRecordsFactory.exportRecords(dbProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.dbProvider = DoubleCheck.provider(new SwitchingProvider<ScreenSenseDatabase>(singletonCImpl, 2));
      this.usageAccessCheckerProvider = DoubleCheck.provider(new SwitchingProvider<UsageAccessChecker>(singletonCImpl, 3));
      this.usageCollectorProvider = DoubleCheck.provider(new SwitchingProvider<UsageCollector>(singletonCImpl, 1));
      this.settingsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepository>(singletonCImpl, 4));
      this.usageCollectionWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<UsageCollectionWorker_AssistedFactory>(singletonCImpl, 0));
      this.reportLoaderProvider = DoubleCheck.provider(new SwitchingProvider<ReportLoader>(singletonCImpl, 6));
      this.exportManagerProvider = DoubleCheck.provider(new SwitchingProvider<ExportManager>(singletonCImpl, 5));
      this.notificationAccessProvider = DoubleCheck.provider(new SwitchingProvider<NotificationAccess>(singletonCImpl, 7));
    }

    @Override
    public void injectScreenSenseApp(ScreenSenseApp screenSenseApp) {
      injectScreenSenseApp2(screenSenseApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private ScreenSenseApp injectScreenSenseApp2(ScreenSenseApp instance) {
      ScreenSenseApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.screensense.worker.UsageCollectionWorker_AssistedFactory 
          return (T) new UsageCollectionWorker_AssistedFactory() {
            @Override
            public UsageCollectionWorker create(Context ctx, WorkerParameters params) {
              return new UsageCollectionWorker(ctx, params, singletonCImpl.usageCollectorProvider.get(), singletonCImpl.usageAccessCheckerProvider.get(), singletonCImpl.settingsRepositoryProvider.get());
            }
          };

          case 1: // com.screensense.data.usage.UsageCollector 
          return (T) new UsageCollector(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.dbProvider.get(), singletonCImpl.usageAccessCheckerProvider.get(), singletonCImpl.categoryClassifier(), singletonCImpl.systemAppDetector());

          case 2: // com.screensense.data.local.ScreenSenseDatabase 
          return (T) DatabaseModule_DbFactory.db(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.screensense.data.usage.UsageAccessChecker 
          return (T) new UsageAccessChecker(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.screensense.data.settings.SettingsRepository 
          return (T) new SettingsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 5: // com.screensense.data.export.ExportManager 
          return (T) new ExportManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.reportLoaderProvider.get(), singletonCImpl.exportRecordDao());

          case 6: // com.screensense.data.export.ReportLoader 
          return (T) new ReportLoader(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.dbProvider.get(), singletonCImpl.usageCollectorProvider.get());

          case 7: // com.screensense.data.usage.NotificationAccess 
          return (T) new NotificationAccess(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
