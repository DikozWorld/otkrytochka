package ru.oreluniver.otkrytochka.ui.common

import android.os.Bundle
import android.os.LocaleList
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R

/** Имя аргумента, в котором экраны редактирования получают id записи. */
const val ARG_ID = "id"

fun idArgument(id: Long): Bundle = Bundle().apply { putLong(ARG_ID, id) }

/** Просит клавиатуру сразу открыться на русском, если он в ней включён. */
fun preferRussianKeyboard(vararg fields: EditText) {
    for (field in fields) field.imeHintLocales = LocaleList.forLanguageTags("ru")
}

/** Слушает поток данных, только пока экран виден. */
fun <T> Fragment.collectWhenStarted(flow: Flow<T>, action: suspend (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect(action)
        }
    }
}

/** Сообщает об удалении и даёт его отменить. */
fun View.showDeleted(onUndo: () -> Unit) {
    Snackbar.make(this, R.string.deleted, Snackbar.LENGTH_LONG)
        .setAction(R.string.undo) { onUndo() }
        .show()
}

/** Временный ответ кнопок, логика которых появится в следующих лабораторных. */
fun View.showComingSoon() {
    Snackbar.make(this, R.string.coming_soon, Snackbar.LENGTH_SHORT).show()
}
