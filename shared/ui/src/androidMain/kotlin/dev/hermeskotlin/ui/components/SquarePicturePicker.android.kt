package dev.hermeskotlin.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import dev.hermeskotlin.ui.chat.decodeUpright
import dev.hermeskotlin.ui.chat.jpeg
import dev.hermeskotlin.ui.chat.readAtMost
import dev.hermeskotlin.ui.resources.Res
import dev.hermeskotlin.ui.resources.bots_photo_read_failed
import dev.hermeskotlin.ui.resources.bots_photo_too_large
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

@Composable
actual fun rememberSquarePicturePicker(
    title: String,
    onPicked: (ByteArray) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val picked by rememberUpdatedState(onPicked)
    val failed by rememberUpdatedState(onError)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val image = withContext(Dispatchers.IO) {
                runCatching {
                    val original = context.contentResolver.openInputStream(uri)?.use { it.readAtMost(MAX_PICTURE_BYTES) }
                        ?: error(getString(Res.string.bots_photo_too_large))
                    // The gateway keeps a 256 px picture: crop and encode here so the upload is the same size.
                    val bitmap = decodeUpright(original, PICTURE_EDGE) ?: error(getString(Res.string.bots_photo_read_failed))
                    bitmap.jpeg(PICTURE_QUALITY)
                }
            }
            image.onSuccess(picked).onFailure { failed(it.message ?: getString(Res.string.bots_photo_read_failed)) }
        }
    }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

/** The gateway's picture edge: it centre-crops uploads to 256 px (`profiles.set_asset`). */
private const val PICTURE_EDGE = 256
private const val PICTURE_QUALITY = 90

/** The gateway refuses pictures over 2 MB; read a little more so an oversized one fails here, with a sentence. */
private const val MAX_PICTURE_BYTES = 4L * 1024 * 1024
