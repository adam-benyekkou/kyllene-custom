package dev.hermeskotlin.core.settings

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** The app's own mark: the picture the user chose to stand for it, or null to draw the summit. */
class AppMark(val image: ByteArray?)

/**
 * Holds the [AppMark], kept on the device like [SettingsStore]: null until the stored copy is read. An image is too
 * big for the key/value store, so it gets a file of its own. Changes show at once and are saved behind.
 */
class AppMarkStore(private val file: BlobFile, private val scope: CoroutineScope) {

    private val _mark = MutableStateFlow<AppMark?>(null)
    val mark: StateFlow<AppMark?> = _mark.asStateFlow()

    private val writes = Mutex()

    init {
        scope.launch {
            val stored = runCatching { file.read() }.getOrNull()
            // A change made before the read finished wins over the stored copy.
            _mark.compareAndSet(null, AppMark(stored))
        }
    }

    fun set(image: ByteArray) = change(AppMark(image))

    fun clear() = change(AppMark(null))

    private fun change(next: AppMark) {
        _mark.value = next
        scope.launch {
            writes.withLock {
                // Only the newest image matters if several writes queue up.
                if (_mark.value !== next) return@withLock
                runCatching { next.image?.let { file.write(it) } ?: file.delete() }
            }
        }
    }
}
