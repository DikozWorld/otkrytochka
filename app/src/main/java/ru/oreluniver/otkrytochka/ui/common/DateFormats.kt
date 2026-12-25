package ru.oreluniver.otkrytochka.ui.common

import java.time.format.DateTimeFormatter
import java.util.Locale

private val russian = Locale.forLanguageTag("ru")

/** Например, «8 марта». */
val dayAndMonth: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", russian)

/** Например, «25 декабря 2026». */
val fullDate: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", russian)
