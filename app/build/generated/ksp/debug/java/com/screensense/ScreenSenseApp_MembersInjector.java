package com.screensense;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ScreenSenseApp_MembersInjector implements MembersInjector<ScreenSenseApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public ScreenSenseApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<ScreenSenseApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new ScreenSenseApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(ScreenSenseApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.screensense.ScreenSenseApp.workerFactory")
  public static void injectWorkerFactory(ScreenSenseApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
