package id.pundi.app.importer

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Membaca teks dari gambar bukti. Seluruhnya di perangkat; gambar tidak disalin dan tidak dikirim ke mana pun. */
interface ReceiptTextRecognizer {
    /** Teks hasil OCR, atau null bila gambar tidak terbaca atau kosong. */
    suspend fun recognize(uri: Uri): String?
}

/** ML Kit Latin, model terbundel (tanpa unduhan dan tanpa jaringan). Isi hasil tidak dicatat di log. */
class MlKitReceiptTextRecognizer @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReceiptTextRecognizer {
    override suspend fun recognize(uri: Uri): String? {
        if (!isAcceptableImageUri(context, uri)) return null
        return withTimeoutOrNull(OCR_TIMEOUT_MS) { read(uri) }
    }

    private suspend fun read(uri: Uri): String? {
        val image = runCatching { InputImage.fromFilePath(context, uri) }.getOrNull() ?: return null
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            suspendCancellableCoroutine { cont ->
                recognizer.process(image)
                    .addOnSuccessListener { cont.resume(it.text.trim().takeIf { t -> t.isNotEmpty() }) }
                    .addOnFailureListener { cont.resume(null) }
            }
        } finally {
            recognizer.close()
        }
    }
}

const val MAX_IMAGE_BYTES = 15L * 1024 * 1024
private const val OCR_TIMEOUT_MS = 20_000L

/** URI dari aplikasi lain tidak tepercaya: hanya `content://` (bukan file://), dan ukuran berkas dibatasi. */
internal fun isAcceptableImageUri(context: Context, uri: Uri): Boolean {
    if (uri.scheme != ContentResolver.SCHEME_CONTENT) return false
    val size = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use {
            if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else null
        }
    }.getOrNull()
    return size == null || size in 1..MAX_IMAGE_BYTES
}
