package dev.hermeskotlin.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The user's own picture for the app's mark (the summit on an empty chat), or null to draw the summit itself.
 * Kept per device: the gateway has no picture for the person signed in.
 */
val LocalAppMarkImage = staticCompositionLocalOf<ByteArray?> { null }
