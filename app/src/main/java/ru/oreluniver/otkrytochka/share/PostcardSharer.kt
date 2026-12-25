package ru.oreluniver.otkrytochka.share

import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.view.View
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withScale
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard

/** Превращает открытку в картинку и готовит намерение (Intent) для отправки. */
class PostcardSharer(private val context: Context) {

    /** Рисует [view] на картинке шириной [IMAGE_WIDTH] точек. Вызывать в главном потоке. */
    fun render(view: View): Bitmap {
        val scale = IMAGE_WIDTH.toFloat() / view.width
        val bitmap = createBitmap(IMAGE_WIDTH, (view.height * scale).toInt())
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        canvas.withScale(scale, scale) { view.draw(this) }
        return bitmap
    }

    /** Сохраняет картинку во временную папку и возвращает адрес, понятный другим приложениям. */
    @Throws(IOException::class)
    suspend fun save(bitmap: Bitmap, postcardId: Long): Uri = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(folder, "postcard_$postcardId.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileProvider.getUriForFile(context, "${context.packageName}.photos", file)
    }

    /** Системное окно «Поделиться»: в нём пользователь сам выбирает мессенджер или почту. */
    fun createIntent(image: Uri, postcard: Postcard): Intent {
        val send = Intent(Intent.ACTION_SEND)
            .setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, image)
            .putExtra(Intent.EXTRA_TEXT, postcard.text)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        send.clipData = ClipData.newRawUri(null, image) // нужно для превью в окне выбора

        // Система сообщит нам, когда пользователь выберет приложение, и мы отметим отправку
        val callback = PendingIntent.getBroadcast(
            context,
            postcard.id.toInt(),
            Intent(context, PostcardSentReceiver::class.java)
                .putExtra(PostcardSentReceiver.EXTRA_ID, postcard.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val title = context.getString(R.string.send_chooser_title)
        return Intent.createChooser(send, title, callback.intentSender)
    }

    private companion object {
        const val IMAGE_WIDTH = 1080
    }
}
