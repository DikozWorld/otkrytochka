package ru.oreluniver.otkrytochka.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.model.daysLeft
import ru.oreluniver.otkrytochka.data.model.isReminderTime
import ru.oreluniver.otkrytochka.data.model.nextDate
import ru.oreluniver.otkrytochka.data.settings.AppSettings

/** Фоновая задача: раз в день ищет в базе праздники, о которых пора напомнить. */
class HolidayReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as OtkrytochkaApp
        val settings = AppSettings(app)
        val notifier = HolidayNotifier(app)
        val today = LocalDate.now()
        val holidays = app.database.holidayDao().observeAll().first()

        if (inputData.getBoolean(KEY_PREVIEW, false)) {
            // Проверка из настроек: показываем ближайший праздник, не дожидаясь срока
            holidays.minByOrNull { it.daysLeft(today) }?.let { notifier.show(it, it.daysLeft(today)) }
            return Result.success()
        }

        for (holiday in holidays) {
            val date = holiday.nextDate(today)
            if (!holiday.isReminderTime(today) || settings.wasReminded(holiday.id, date)) continue
            if (notifier.show(holiday, holiday.daysLeft(today))) settings.markReminded(holiday.id, date)
        }
        return Result.success()
    }

    companion object {
        const val KEY_PREVIEW = "preview"
    }
}
