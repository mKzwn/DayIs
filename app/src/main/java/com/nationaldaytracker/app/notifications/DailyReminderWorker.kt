package com.nationaldaytracker.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nationaldaytracker.app.data.NationalDayRepository
import com.nationaldaytracker.app.data.UserTrackingStore
import com.nationaldaytracker.app.data.model.ReminderSettings
import com.nationaldaytracker.app.domain.DateResolver
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = UserTrackingStore(applicationContext)
        val repository = NationalDayRepository(applicationContext, store)
        val builtIn = repository.loadBuiltInCatalogSync(applicationContext)
        val custom = store.customDaysFlow.first()
        val todayDays = DateResolver.daysForDate(builtIn + custom, LocalDate.now())

        if (todayDays.isNotEmpty()) {
            NotificationHelper.showTodayNotification(applicationContext, todayDays)
        }
        return Result.success()
    }
}

object ReminderScheduler {
    private const val UNIQUE_WORK_NAME = "national_day_daily_reminder"

    fun syncSchedule(context: Context, settings: ReminderSettings) {
        val workManager = WorkManager.getInstance(context)
        if (!settings.enabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val initialDelayMinutes = computeInitialDelayMinutes(settings.hour, settings.minute)
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    internal fun computeInitialDelayMinutes(
        targetHour: Int,
        targetMinute: Int,
        now: LocalDateTime = LocalDateTime.now()
    ): Long {
        var nextRun = now.withHour(targetHour).withMinute(targetMinute).withSecond(0).withNano(0)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        return Duration.between(now, nextRun).toMinutes().coerceAtLeast(1L)
    }
}
