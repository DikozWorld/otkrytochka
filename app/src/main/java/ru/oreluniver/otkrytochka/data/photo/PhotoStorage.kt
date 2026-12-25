package ru.oreluniver.otkrytochka.data.photo

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Хранит фотографии открыток во внутренней папке приложения, недоступной другим программам. */
class PhotoStorage(private val context: Context) {

    private val folder: File
        get() = File(context.filesDir, "photos").apply { mkdirs() }

    /** Пустой файл для будущего снимка. */
    fun createFile(): File = File(folder, "${UUID.randomUUID()}.jpg")

    /** Временный адрес файла, который можно передать приложению камеры. */
    fun cameraUri(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.photos", file)

    /**
     * Копирует выбранное фото к себе: доступ к оригиналу система даёт только на время.
     * Возвращает адрес копии или null, если прочитать фото не удалось.
     */
    suspend fun copy(source: Uri): String? = withContext(Dispatchers.IO) {
        val file = createFile()
        try {
            val input = context.contentResolver.openInputStream(source) ?: return@withContext null
            input.use { from -> file.outputStream().use { to -> from.copyTo(to) } }
            file.toUri().toString()
        } catch (_: IOException) {
            file.delete()
            null
        } catch (_: SecurityException) {
            file.delete()
            null
        }
    }

    /** Удаляет фото, которых нет ни в одной открытке. Свежие не трогает: их могут редактировать. */
    suspend fun deleteUnused(usedUris: Set<String>) = withContext(Dispatchers.IO) {
        val dayAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        folder.listFiles().orEmpty()
            .filter { it.lastModified() < dayAgo && it.toUri().toString() !in usedUris }
            .forEach { it.delete() }
    }
}
