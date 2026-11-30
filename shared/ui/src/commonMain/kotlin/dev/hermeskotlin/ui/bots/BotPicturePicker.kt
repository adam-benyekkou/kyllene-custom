package dev.hermeskotlin.ui.bots

import androidx.compose.runtime.Composable

/**
 * Opens the platform's photo picker for a bot's picture. The chosen image arrives centre-sized to the gateway's
 * 256 px and encoded, ready to upload; [onError] gets a sentence when it can't be read.
 */
@Composable
expect fun rememberBotPicturePicker(onPicked: (ByteArray) -> Unit, onError: (String) -> Unit): () -> Unit
