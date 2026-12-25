package ru.oreluniver.otkrytochka.data.network

import java.time.LocalDate
import ru.oreluniver.otkrytochka.data.model.Holiday

/** Сервер отдаёт каникулы отдельными днями, поздравлять с каждым из них незачем. */
private const val WINTER_BREAK = "New Year holiday"

fun List<HolidayDto>.toHolidays(): List<Holiday> =
    filter { it.name != WINTER_BREAK }
        .map { Holiday(name = it.localName, date = LocalDate.parse(it.date)) }
        .distinctBy { it.name }
