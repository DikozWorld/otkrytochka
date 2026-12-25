package ru.oreluniver.otkrytochka.ui.editor

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.fragment.app.Fragment

/**
 * Получает фото из галереи или с камеры. Разрешения не нужны: выбором и съёмкой занимаются
 * системные приложения, а мы видим только один выбранный снимок, но не всю галерею.
 * Создавать вместе с фрагментом, до того как он появится на экране.
 */
class PhotoPicker(
    fragment: Fragment,
    onPicked: (Uri) -> Unit,
    onTaken: () -> Unit
) {

    // uri == null и saved == false означают, что пользователь передумал
    private val gallery = fragment.registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onPicked(uri)
    }

    private val camera = fragment.registerForActivityResult(TakePicture()) { saved ->
        if (saved) onTaken()
    }

    fun pickFromGallery() {
        gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }

    /** Возвращает false, если на устройстве нет приложения камеры. */
    fun takePhoto(target: Uri): Boolean = try {
        camera.launch(target)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
