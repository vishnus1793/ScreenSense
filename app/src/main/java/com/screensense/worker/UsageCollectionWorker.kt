package com.screensense.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.screensense.data.settings.SettingsRepository
import com.screensense.data.usage.UsageAccessChecker
import com.screensense.data.usage.UsageCollector
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class UsageCollectionWorker @AssistedInject constructor(
    @Assisted ctx: Context, @Assisted params: WorkerParameters,
    private val collector: UsageCollector, private val access: UsageAccessChecker, private val settings: SettingsRepository,
) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        if (!access.hasAccess()) return Result.success()      // nothing to do until user grants access
        return try {
            val backfilled = settings.backfillDone()
            collector.collectRecent(if (backfilled) 3 else 7)  // Android only keeps ~7-10 days of events
            if (!backfilled) settings.setBackfillDone()
            Result.success()
        } catch (e: Exception) { Result.retry() }
    }

    companion object {
        private const val NAME = "usage_collection"
        /** Periodic (battery-friendly) collection. Android's history is read in batches, not second-by-second. */
        fun schedule(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<UsageCollectionWorker>(30, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build()).build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
