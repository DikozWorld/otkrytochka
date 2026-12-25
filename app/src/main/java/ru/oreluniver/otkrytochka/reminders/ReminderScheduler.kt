package ru.oreluniver.otkrytochka.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

/** Включает и выключает ежедневную проверку праздников. WorkManager помнит её и после перезагрузки. */
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context)

    fun start() {
        val request = PeriodicWorkRequestBuilder<HolidayReminderWorker>(Duration.ofDays(1))
            .setInitialDelay(untilMorning(LocalDateTime.now()))
            .build()
        // KEEP: если проверка уже запланирована, не создаём вторую
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun stop() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    /** Сразу показывает пример напоминания. */
    fun showPreview() {
        val request = OneTimeWorkRequestBuilder<HolidayReminderWorker>()
            .setInputData(workDataOf(HolidayReminderWorker.KEY_PREVIEW to true))
            .build()
        workManager.enqueue(request)
    }

    private fun untilMorning(now: LocalDateTime): Duration {
        val today = now.toLocalDate().atTime(MORNING)
        return Duration.between(now, if (now.isBefore(today)) today else today.plusDays(1))
    }

    private companion object {
        const val WORK_NAME = "holiday_reminders"
        val MORNING: LocalTime = LocalTime.of(10, 0)
    }
}
