package ru.oreluniver.otkrytochka.ui.holidays

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import java.time.LocalDate
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Holiday
import ru.oreluniver.otkrytochka.databinding.FragmentHolidayEditBinding
import ru.oreluniver.otkrytochka.ui.common.ARG_ID
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.preferRussianKeyboard

/** Добавление и изменение праздника. */
class HolidayEditFragment : Fragment(R.layout.fragment_holiday_edit) {

    private val viewModel: CrudViewModel<Holiday> by viewModels {
        CrudViewModel.factory { it.holidayDao() }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentHolidayEditBinding.bind(view)
        val id = requireArguments().getLong(ARG_ID)
        preferRussianKeyboard(binding.nameInput)

        // После поворота поля восстановит сама система, второй раз заполнять их нельзя
        if (id != 0L && savedInstanceState == null) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.getById(id)?.let { fill(binding, it) }
            }
        }
        binding.saveButton.setOnClickListener { save(binding, id) }
    }

    private fun fill(binding: FragmentHolidayEditBinding, item: Holiday) {
        binding.nameInput.setText(item.name)
        // В DatePicker месяцы считаются с нуля
        binding.datePicker.updateDate(item.date.year, item.date.monthValue - 1, item.date.dayOfMonth)
        binding.remindGroup.check(
            when (item.remindDaysBefore) {
                3 -> R.id.chip_three_days
                7 -> R.id.chip_week
                else -> R.id.chip_day
            }
        )
    }

    private fun save(binding: FragmentHolidayEditBinding, id: Long) {
        val name = binding.nameInput.text.toString().trim()
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name)
            return
        }
        val item = Holiday(
            id = id,
            name = name,
            date = with(binding.datePicker) { LocalDate.of(year, month + 1, dayOfMonth) },
            remindDaysBefore = when (binding.remindGroup.checkedChipId) {
                R.id.chip_three_days -> 3
                R.id.chip_week -> 7
                else -> 1
            }
        )
        binding.saveButton.isEnabled = false // защита от двойного нажатия
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.save(item)
            findNavController().popBackStack()
        }
    }
}
