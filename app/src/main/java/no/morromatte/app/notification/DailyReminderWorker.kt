package no.morromatte.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * WorkManager-jobb som sender daglig påminnelse kl. 17:00.
 * Brukes ikke hvis brukeren aldri har gitt tillatelse til varsler.
 */
class DailyReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        NotificationHelper.sendDailyReminder(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "mattemorro_daily_reminder"

        /**
         * Planlegger daglig varsling kl. 17:00.
         * Trygt å kalle flere ganger — KEEP_EXISTING hindrer dobbeltplanlegging.
         */
        fun schedule(context: Context) {
            val now     = Calendar.getInstance()
            val target  = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 17)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                // Hvis 17:00 allerede er passert i dag → start i morgen
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val initialDelayMs = target.timeInMillis - now.timeInMillis

            val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(
                repeatInterval = 24,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            )
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /** Avbryt planlagte varsler (brukes hvis brukeren skrur av). */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
