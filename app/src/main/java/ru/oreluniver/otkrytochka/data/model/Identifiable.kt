package ru.oreluniver.otkrytochka.data.model

/** Общее свойство всех сущностей: по id видно, новая запись (0) или уже сохранённая. */
interface Identifiable {
    val id: Long
}
