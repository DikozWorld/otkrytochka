package ru.oreluniver.otkrytochka.share

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import ru.oreluniver.otkrytochka.OtkrytochkaApp

/** Срабатывает, когда в окне «Поделиться» выбрали приложение: отмечает открытку отправленной. */
class PostcardSentReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0)
        val app = context.applicationContext as OtkrytochkaApp
        val result = goAsync() // запись в базу идёт в фоне, просим систему подождать
        app.runInBackground {
            try {
                app.database.postcardDao().markSent(id, LocalDateTime.now())
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "postcard_id"
    }
}
