package ru.oreluniver.otkrytochka

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.data.db.AppDatabase
import ru.oreluniver.otkrytochka.data.db.fillWithInitialData

/** Живёт всё время работы приложения, поэтому база данных создаётся здесь в одном экземпляре. */
class OtkrytochkaApp : Application() {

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
}
