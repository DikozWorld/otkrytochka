package ru.oreluniver.otkrytochka.ui.holidays

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Holiday
import ru.oreluniver.otkrytochka.data.settings.AppSettings
import ru.oreluniver.otkrytochka.databinding.FragmentListBinding
import ru.oreluniver.otkrytochka.ui.common.CrudListFragment
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.NotificationPermission
import ru.oreluniver.otkrytochka.ui.common.Row
import ru.oreluniver.otkrytochka.ui.common.dayAndMonth

/** Список праздников с напоминаниями. */
class HolidaysFragment : CrudListFragment<Holiday>(
    intro = R.string.holidays_intro,
    addLabel = R.string.holidays_add,
    editScreen = R.id.holidayEditFragment
) {

    override val viewModel: CrudViewModel<Holiday> by viewModels {
        CrudViewModel.factory { it.holidayDao() }
    }

    private val notificationPermission = NotificationPermission(this)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentListBinding.bind(view)
        binding.importButton.isVisible = true
        binding.importButton.setOnClickListener {
            findNavController().navigate(R.id.holidayImportFragment)
        }
        // Спрашиваем один раз и здесь, где понятно, зачем нужны уведомления
        val settings = AppSettings(requireContext())
        if (settings.remindersEnabled && !settings.permissionAsked) {
            settings.permissionAsked = true
            notificationPermission.request()
        }
    }

    override fun toRow(item: Holiday) = Row(
        id = item.id,
        title = item.name,
        subtitle = getString(
            R.string.holiday_subtitle,
            item.date.format(dayAndMonth),
            reminderText(item.remindDaysBefore)
        ),
        image = R.drawable.ic_holidays
    )

    private fun reminderText(days: Int): String = when (days) {
        1 -> getString(R.string.remind_day)
        3 -> getString(R.string.remind_three_days)
        7 -> getString(R.string.remind_week)
        else -> getString(R.string.remind_days, days)
    }
}
