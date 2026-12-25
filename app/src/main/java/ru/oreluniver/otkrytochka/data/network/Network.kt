package ru.oreluniver.otkrytochka.data.network

import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Создаёт клиент Retrofit: он сам отправляет запрос и превращает JSON в data-классы. */
inline fun <reified T> createApi(baseUrl: String): T {
    val json = Json { ignoreUnknownKeys = true }
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(T::class.java)
}

/** Три состояния экрана, который загружает данные из сети. */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Content<T>(val data: T) : LoadState<T>
    data class Error(val reason: LoadError) : LoadState<Nothing>
}

enum class LoadError { NO_INTERNET, SERVER }

/** Выполняет запрос и вместо падения приложения возвращает [LoadState.Error]. */
suspend fun <T> load(request: suspend () -> T): LoadState<T> = try {
    LoadState.Content(request())
} catch (_: IOException) {
    LoadState.Error(LoadError.NO_INTERNET)
} catch (_: HttpException) {
    LoadState.Error(LoadError.SERVER)
} catch (_: SerializationException) {
    LoadState.Error(LoadError.SERVER)
}
