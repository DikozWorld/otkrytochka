package ru.oreluniver.otkrytochka.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavDeepLinkBuilder
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Holiday

/** Создаёт канал уведомлений и показывает напоминания о праздниках. */
class HolidayNotifier(private val context: Context) {

    /** Без канала уведомления на Android 8 и новее не показываются. Повторный вызов безвреден. */
    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = context.getString(R.string.channel_description)
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    /** Возвращает false, если пользователь запретил уведомления. */
    @SuppressLint("MissingPermission") // разрешение проверяет canNotify()
    fun show(holiday: Holiday, daysLeft: Int): Boolean {
        if (!canNotify()) return false

        // Нажатие на уведомление сразу открывает редактор
        val openEditor = NavDeepLinkBuilder(context)
            .setGraph(R.navigation.nav_graph)
            .setDestination(R.id.editorFragment)
            .createPendingIntent()
        val text = when (daysLeft) {
            0 -> context.getString(R.string.reminder_today)
            1 -> context.getString(R.string.reminder_tomorrow)
            else -> context.getString(R.string.reminder_days, daysLeft)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.reminder_title, holiday.name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setColor(ContextCompat.getColor(context, R.color.raspberry))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openEditor)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(holiday.id.toInt(), notification)
        return true
    }

    fun canNotify(): Boolean {
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return allowed && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private companion object {
        const val CHANNEL_ID = "holiday_reminders"
    }
}
