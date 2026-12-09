package id.pundi.app.importer

import android.content.Intent
import android.os.Bundle
import android.net.Uri
import androidx.core.content.IntentCompat
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import id.pundi.app.MainActivity
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * Penerima Bagikan ke Pundi (ACTION_SEND text/plain), hanya dari aksi Bagikan yang dilakukan pengguna.
 * Tanpa UI: menyaring teks, menitipkannya ke [PendingShare] (memori saja), lalu membuka Pundi dengan
 * intent eksplisit baru. Intent masuk tidak diteruskan dan isinya tidak dicatat di log.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject lateinit var pendingShare: PendingShare
    @Inject lateinit var recognizer: ReceiptTextRecognizer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Extra dari aplikasi lain bisa rusak; gagal baca = abaikan, bukan crash.
        val text = runCatching {
            extractSharedText(intent?.action, intent?.type, intent?.getCharSequenceExtra(Intent.EXTRA_TEXT))
        }.getOrNull()
        if (text != null) {
            pendingShare.offer(text)
            openPundi()
            return
        }
        val uri = runCatching { IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java) }.getOrNull()
        if (uri == null || !isSharedImage(intent?.action, intent?.type, hasUri = true)) {
            openPundi()
            return
        }
        // Gambar dibaca di perangkat lalu dibuang; hanya teks hasil OCR yang dititipkan.
        lifecycleScope.launch {
            recognizer.recognize(uri)?.let { pendingShare.offer(it.take(MAX_SHARED_TEXT_LENGTH)) }
            openPundi()
        }
    }

    private fun openPundi() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        )
        finish()
    }
}
