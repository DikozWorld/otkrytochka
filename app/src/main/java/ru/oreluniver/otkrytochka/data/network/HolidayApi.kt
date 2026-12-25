package ru.oreluniver.otkrytochka.data.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Праздник в том виде, в каком его присылает сервер. */
@Serializable
data class HolidayDto(
    val date: String,
    val localName: String,
    val name: String
)

/** Государственные праздники России. Открытый сервис date.nager.at, ключ не нужен. */
interface HolidayApi {

    @GET("api/v3/NextPublicHolidays/RU")
    suspend fun nextHolidays(): List<HolidayDto>

    companion object {
        const val BASE_URL = "https://date.nager.at/"
    }
}
