package dev.hermeskotlin.ui.components

import androidx.compose.runtime.Composable

/**
 * Opens the platform's photo picker for a square picture: a bot's face, or the app's own mark. The chosen image
 * arrives cropped to 256 px and encoded, ready to upload or keep; [onError] gets a sentence when it can't be read.
 * [title] names the desktop's file dialog; the phone's picker has its own.
 */
@Composable
expect fun rememberSquarePicturePicker(
    title: String,
    onPicked: (ByteArray) -> Unit,
    onError: (String) -> Unit,
): () -> Unit
