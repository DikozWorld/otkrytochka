package ru.oreluniver.otkrytochka.ui.holidays

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.databinding.FragmentHolidaysBinding
import ru.oreluniver.otkrytochka.databinding.ItemHolidayBinding
import ru.oreluniver.otkrytochka.ui.showComingSoon

/** Список праздников с датами. Пока примеры, позже данные придут из базы и сети. */
class HolidaysFragment : Fragment(R.layout.fragment_holidays) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentHolidaysBinding.bind(view)

        val holidays = listOf(
            R.string.holiday_new_year to R.string.holiday_new_year_date,
            R.string.holiday_womens_day to R.string.holiday_womens_day_date,
            R.string.holiday_victory_day to R.string.holiday_victory_day_date
        )
        for ((name, date) in holidays) {
            val item = ItemHolidayBinding.inflate(layoutInflater, binding.holidayList, true)
            item.holidayName.setText(name)
            item.holidayDate.setText(date)
        }
        binding.addButton.setOnClickListener { it.showComingSoon() }
    }
}
