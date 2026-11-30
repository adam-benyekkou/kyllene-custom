package dev.hermeskotlin.ui.bots

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import dev.hermeskotlin.ui.chat.IMAGE_EXTENSIONS
import dev.hermeskotlin.ui.chat.decodeScaled
import dev.hermeskotlin.ui.chat.fromDialog
import dev.hermeskotlin.ui.chat.jpeg
import dev.hermeskotlin.ui.chat.openFiles
import dev.hermeskotlin.ui.resources.Res
import dev.hermeskotlin.ui.resources.bots_photo_dialog_title
import dev.hermeskotlin.ui.resources.bots_photo_read_failed
import dev.hermeskotlin.ui.resources.bots_photo_too_large
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

@Composable
actual fun rememberBotPicturePicker(onPicked: (ByteArray) -> Unit, onError: (String) -> Unit): () -> Unit {
    val picked = rememberUpdatedState(onPicked)
    val failed = rememberUpdatedState(onError)
    val scope = rememberCoroutineScope()
    return remember {
        {
            scope.launch {
                val title = getString(Res.string.bots_photo_dialog_title)
                val file = fromDialog { openFiles(title, multiple = false, IMAGE_EXTENSIONS) }
                    .getOrElse { return@launch failed.value(getString(Res.string.bots_photo_read_failed)) }
                    .firstOrNull() ?: return@launch
                val bytes = withContext(Dispatchers.IO) {
                    runCatching {
                        if (file.length() > MAX_PICTURE_BYTES) {
                            error(getString(Res.string.bots_photo_too_large))
                        }
                        decodeScaled(file.readBytes(), PICTURE_EDGE)?.jpeg(PICTURE_QUALITY)
                    }.getOrNull()
                }
                if (bytes != null) picked.value(bytes) else failed.value(getString(Res.string.bots_photo_read_failed))
            }
        }
    }
}

/** The gateway's picture edge: it centre-crops uploads to 256 px (`profiles.set_asset`). */
private const val PICTURE_EDGE = 256
private const val PICTURE_QUALITY = 90

/** The gateway refuses pictures over 2 MB. */
private const val MAX_PICTURE_BYTES = 2L * 1024 * 1024
