package ru.oreluniver.otkrytochka.ui.common

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.reminders.HolidayNotifier

/**
 * Запрашивает у пользователя разрешение на уведомления (нужно с Android 13).
 * Создавать вместе с фрагментом, до того как он появится на экране.
 */
class NotificationPermission(private val fragment: Fragment) {

    private var onGranted: () -> Unit = {}

    private val launcher =
        fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (isGranted()) onGranted() else explain()
        }

    fun isGranted(): Boolean = HolidayNotifier(fragment.requireContext()).canNotify()

    fun request(onGranted: () -> Unit = {}) {
        this.onGranted = onGranted
        when {
            isGranted() -> onGranted()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> explain()
        }
    }

    /** Если уведомления запрещены, подсказывает, где их включить. */
    private fun explain() {
        val view = fragment.view ?: return
        Snackbar.make(view, R.string.notifications_denied, Snackbar.LENGTH_LONG)
            .setAction(R.string.notifications_open_settings) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, view.context.packageName)
                fragment.startActivity(intent)
            }
            .show()
    }
}
