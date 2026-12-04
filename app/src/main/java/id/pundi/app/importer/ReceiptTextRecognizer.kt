package id.pundi.app.importer

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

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
