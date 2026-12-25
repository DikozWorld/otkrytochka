package ru.oreluniver.otkrytochka.ui.settings

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.settings.AppSettings
import ru.oreluniver.otkrytochka.databinding.FragmentSettingsBinding
import ru.oreluniver.otkrytochka.reminders.ReminderScheduler
import ru.oreluniver.otkrytochka.ui.common.NotificationPermission

/** Настройки пользователя и переход к спискам наклеек и шаблонов. */
class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private val notificationPermission = NotificationPermission(this)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSettingsBinding.bind(view)
        val settings = AppSettings(requireContext())
        val scheduler = ReminderScheduler(requireContext())

        binding.remindersSwitch.isChecked = settings.remindersEnabled
        binding.remindersSwitch.setOnCheckedChangeListener { _, isChecked ->
            settings.remindersEnabled = isChecked
            if (isChecked) {
                scheduler.start()
                notificationPermission.request()
            } else {
                scheduler.stop()
            }
        }
        binding.previewButton.setOnClickListener {
            notificationPermission.request(onGranted = scheduler::showPreview)
        }
        binding.largeTextSwitch.isChecked = settings.largeText
        binding.largeTextSwitch.setOnCheckedChangeListener { _, isChecked ->
            settings.largeText = isChecked
            requireActivity().recreate() // размер текста применяется при создании Activity
        }
        binding.stickersButton.setOnClickListener {
            findNavController().navigate(R.id.stickersFragment)
        }
        binding.templatesButton.setOnClickListener {
            findNavController().navigate(R.id.templatesFragment)
        }
    }
}
