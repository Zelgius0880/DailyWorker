package com.zelgius.dailyworker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.reflect.KClass
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import kotlin.time.toJavaDuration

abstract class DailyRunWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val time: LocalTime
) : CoroutineWorker(appContext, workerParams) {
    companion object {
        @OptIn(ExperimentalTime::class)
        fun schedule(
            context: Context,
            workerClass: KClass<out DailyRunWorker>,
            time: LocalTime,
        ) {
            val now = Clock.System.now()
            var next =
                now.toLocalDateTime(TimeZone.currentSystemDefault()).date.atTime(
                    hour = time.hour,
                    minute = time.minute,
                    second = time.second
                ).toInstant(
                    TimeZone.currentSystemDefault()
                )
            if (next < now) next += 1.days

            val request = OneTimeWorkRequest.Builder(workerClass.java)
                .setInitialDelay((next - now).toJavaDuration())
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10.minutes.toJavaDuration())
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(workerClass.java.name, ExistingWorkPolicy.REPLACE, request)
        }
    }

    abstract suspend fun execute(): WorkResult

    override suspend fun doWork(): Result {

        val result = execute()
        return when (result) {
            WorkResult.Success -> {
                schedule(
                    context = applicationContext,
                    workerClass = this::class,
                    time = time,
                )
                Result.success()
            }

            WorkResult.Failure -> {
                if (runAttemptCount < 3) Result.retry()
                else {
                    schedule(
                        context = applicationContext,
                        workerClass = this::class,
                        time = time,
                    )
                    Result.failure()
                }
            }
        }
    }

}

enum class WorkResult {
    Success, Failure
}
