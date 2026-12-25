package ru.oreluniver.otkrytochka.data.db

import android.content.Context
import java.time.LocalDate
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Holiday
import ru.oreluniver.otkrytochka.data.model.PostcardBackground
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.data.model.Template

/** Начальное наполнение: чтобы при первом запуске приложение не было пустым. */
suspend fun AppDatabase.fillWithInitialData(context: Context) {
    val feelings = context.getString(R.string.sticker_category_feelings)
    val nature = context.getString(R.string.sticker_category_nature)
    val party = context.getString(R.string.sticker_category_party)

    stickerDao().insertAll(
        listOf(
            Sticker(name = context.getString(R.string.sticker_heart), imageUrl = StickerImage.HEART.url, category = feelings),
            Sticker(name = context.getString(R.string.sticker_star), imageUrl = StickerImage.STAR.url, category = feelings),
            Sticker(name = context.getString(R.string.sticker_flower), imageUrl = StickerImage.FLOWER.url, category = nature),
            Sticker(name = context.getString(R.string.sticker_sun), imageUrl = StickerImage.SUN.url, category = nature),
            Sticker(name = context.getString(R.string.sticker_balloon), imageUrl = StickerImage.BALLOON.url, category = party),
            Sticker(name = context.getString(R.string.sticker_gift), imageUrl = StickerImage.GIFT.url, category = party)
        )
    )
    templateDao().insertAll(
        listOf(
            Template(
                name = context.getString(R.string.template_birthday),
                defaultText = context.getString(R.string.template_birthday_text),
                background = PostcardBackground.YELLOW
            ),
            Template(
                name = context.getString(R.string.holiday_new_year),
                defaultText = context.getString(R.string.template_new_year_text),
                background = PostcardBackground.BLUE
            ),
            Template(
                name = context.getString(R.string.holiday_womens_day),
                defaultText = context.getString(R.string.template_womens_day_text),
                background = PostcardBackground.PINK
            )
        )
    )
    holidayDao().insertAll(
        listOf(
            Holiday(name = context.getString(R.string.holiday_new_year), date = nextDate(month = 1, day = 1)),
            Holiday(name = context.getString(R.string.holiday_defender_day), date = nextDate(month = 2, day = 23)),
            Holiday(name = context.getString(R.string.holiday_womens_day), date = nextDate(month = 3, day = 8)),
            Holiday(name = context.getString(R.string.holiday_victory_day), date = nextDate(month = 5, day = 9))
        )
    )
}

/** Ближайшая такая дата: в этом году или, если она уже прошла, в следующем. */
private fun nextDate(month: Int, day: Int): LocalDate {
    val today = LocalDate.now()
    val date = LocalDate.of(today.year, month, day)
    return if (date.isBefore(today)) date.plusYears(1) else date
}
