package ru.oreluniver.otkrytochka.data.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Готовое поздравление или стихотворение. */
@Serializable
data class Greeting(
    val category: String,
    val text: String
)

/** Поздравления лежат в файле api/greetings.json этого репозитория. */
interface GreetingApi {

    @GET("DikozWorld/otkrytochka/master/api/greetings.json")
    suspend fun greetings(): List<Greeting>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
