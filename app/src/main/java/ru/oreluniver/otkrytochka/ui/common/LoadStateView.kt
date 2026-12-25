package ru.oreluniver.otkrytochka.ui.common

import androidx.core.view.isVisible
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.network.LoadError
import ru.oreluniver.otkrytochka.data.network.LoadState
import ru.oreluniver.otkrytochka.databinding.ViewLoadStateBinding

/** Показывает кружок загрузки или текст ошибки с кнопкой «Повторить». */
fun ViewLoadStateBinding.show(state: LoadState<*>) {
    root.isVisible = state !is LoadState.Content
    progress.isVisible = state is LoadState.Loading
    errorGroup.isVisible = state is LoadState.Error
    if (state is LoadState.Error) {
        errorText.setText(
            when (state.reason) {
                LoadError.NO_INTERNET -> R.string.error_no_internet
                LoadError.SERVER -> R.string.error_server
            }
        )
    }
}
