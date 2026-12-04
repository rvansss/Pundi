package id.pundi.app.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Snackbar dengan aksi Urungkan yang hilang tepat setelah [timeoutMillis] (bawaan Material hanya 4 atau 10 detik).
 * Mengembalikan true bila pengguna menekan aksinya.
 */
suspend fun SnackbarHostState.showUndo(message: String, actionLabel: String, timeoutMillis: Long = 5_000): Boolean =
    coroutineScope {
        val timer = launch {
            delay(timeoutMillis)
            currentSnackbarData?.dismiss()
        }
        val result = showSnackbar(message, actionLabel, withDismissAction = false, duration = SnackbarDuration.Indefinite)
        timer.cancel()
        result == SnackbarResult.ActionPerformed
    }
