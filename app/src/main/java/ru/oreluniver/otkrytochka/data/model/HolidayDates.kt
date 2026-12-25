package ru.oreluniver.otkrytochka.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Праздник повторяется каждый год: возвращает ближайшую дату, начиная с [today]. */
fun Holiday.nextDate(today: LocalDate): LocalDate {
    val thisYear = date.withYear(today.year)
    return if (thisYear.isBefore(today)) date.withYear(today.year + 1) else thisYear
}

fun Holiday.daysLeft(today: LocalDate): Int =
    ChronoUnit.DAYS.between(today, nextDate(today)).toInt()

/** Пора ли напоминать. Если телефон был выключен, напомним и позже, вплоть до самого праздника. */
fun Holiday.isReminderTime(today: LocalDate): Boolean = daysLeft(today) <= remindDaysBefore

fun Holiday.isSameDay(other: Holiday): Boolean =
    date.month == other.date.month && date.dayOfMonth == other.date.dayOfMonth
