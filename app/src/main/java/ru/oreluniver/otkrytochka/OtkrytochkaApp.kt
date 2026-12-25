package ru.oreluniver.otkrytochka

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.data.db.AppDatabase
import ru.oreluniver.otkrytochka.data.db.fillWithInitialData
import ru.oreluniver.otkrytochka.data.network.GreetingApi
import ru.oreluniver.otkrytochka.data.network.HolidayApi
import ru.oreluniver.otkrytochka.data.network.createApi
import ru.oreluniver.otkrytochka.data.photo.PhotoStorage
import ru.oreluniver.otkrytochka.data.settings.AppSettings
import ru.oreluniver.otkrytochka.reminders.HolidayNotifier
import ru.oreluniver.otkrytochka.reminders.ReminderScheduler

/** Живёт всё время работы приложения, поэтому база и сетевые клиенты создаются здесь в одном экземпляре. */
class OtkrytochkaApp : Application() {

    val holidayApi: HolidayApi by lazy { createApi(HolidayApi.BASE_URL) }
    val greetingApi: GreetingApi by lazy { createApi(GreetingApi.BASE_URL) }

    val photoStorage: PhotoStorage by lazy { PhotoStorage(this) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "otkrytochka.db")
            .addCallback(object : RoomDatabase.Callback() {
                // Вызывается один раз, когда файла базы ещё не было
                override fun onCreate(db: SupportSQLiteDatabase) {
                    scope.launch { database.fillWithInitialData(this@OtkrytochkaApp) }
                }
            })
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        HolidayNotifier(this).createChannel()
        scope.launch {
            val postcards = database.postcardDao().observeAll().first()
            photoStorage.deleteUnused(postcards.mapNotNull { it.photoUri }.toSet())
        }
        if (AppSettings(this).remindersEnabled) ReminderScheduler(this).start()
    }
}
