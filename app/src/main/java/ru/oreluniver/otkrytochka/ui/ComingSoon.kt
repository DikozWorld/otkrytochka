package ru.oreluniver.otkrytochka.ui

import android.view.View
import com.google.android.material.snackbar.Snackbar
import ru.oreluniver.otkrytochka.R

/** Временный ответ кнопок, логика которых появится в следующих лабораторных. */
fun View.showComingSoon() {
    Snackbar.make(this, R.string.coming_soon, Snackbar.LENGTH_SHORT).show()
}
