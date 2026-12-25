package ru.oreluniver.otkrytochka.ui.holidays

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.network.LoadState
import ru.oreluniver.otkrytochka.databinding.FragmentHolidayImportBinding
import ru.oreluniver.otkrytochka.ui.common.Row
import ru.oreluniver.otkrytochka.ui.common.RowAdapter
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.dayAndMonth
import ru.oreluniver.otkrytochka.ui.common.show

/** Загружает праздники из интернета. Нажатие на строку добавляет праздник в свой список. */
class HolidayImportFragment : Fragment(R.layout.fragment_holiday_import) {

    private val viewModel: HolidayImportViewModel by viewModels { HolidayImportViewModel.Factory }
    private var items: List<ImportItem> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentHolidayImportBinding.bind(view)
        // У загруженных праздников ещё нет id из базы, поэтому id строки — её номер
        val adapter = RowAdapter(onClick = { index ->
            items.getOrNull(index.toInt())?.let { viewModel.add(listOf(it.holiday)) }
        })
        binding.list.adapter = adapter
        binding.loadState.retryButton.setOnClickListener { viewModel.reload() }
        binding.addAllButton.setOnClickListener { viewModel.add(items.map { it.holiday }) }

        collectWhenStarted(viewModel.state) { state ->
            items = (state as? LoadState.Content)?.data.orEmpty()
            binding.loadState.show(state)
            binding.addAllButton.isVisible = items.any { !it.isAdded }
            adapter.submitList(items.mapIndexed(::toRow))
        }
    }

    private fun toRow(index: Int, item: ImportItem) = Row(
        id = index.toLong(),
        title = item.holiday.name,
        subtitle = getString(
            if (item.isAdded) R.string.import_added else R.string.import_tap,
            item.holiday.date.format(dayAndMonth)
        ),
        image = if (item.isAdded) R.drawable.ic_check else R.drawable.ic_holidays
    )
}
