package id.pundi.app.ui.importer

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.importer.MAX_SHARED_TEXT_LENGTH
import id.pundi.app.importer.PendingShare
import id.pundi.app.importer.ReceiptTextRecognizer
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** D2-22. "Pilih gambar lain": gambar dibaca di perangkat, hanya teks hasil OCR yang dititipkan ke [PendingShare]. */
@HiltViewModel
class UnreadableReceiptViewModel @Inject constructor(
    private val recognizer: ReceiptTextRecognizer,
    private val pendingShare: PendingShare,
) : ViewModel() {
    private val _failed = MutableStateFlow(false)

    /** Gambar pilihan juga tidak terbaca. */
    val failed: StateFlow<Boolean> = _failed

    /** [onReady] dipanggil setelah teks dititipkan, supaya layar kembali ke Membaca Bukti. */
    fun onImagePicked(uri: Uri?, onReady: () -> Unit) {
        if (uri == null) return
        viewModelScope.launch { if (handoff { recognizer.recognize(uri) }) onReady() }
    }

    /** Membaca lewat [read]; bila ada teks, dititipkan (dipotong) dan true. Terpisah dari Uri agar bisa dites di JVM. */
    internal suspend fun handoff(read: suspend () -> String?): Boolean {
        val text = runCatching { read() }.getOrNull()
        _failed.value = text == null
        text?.let { pendingShare.offer(it.take(MAX_SHARED_TEXT_LENGTH)) }
        return text != null
    }
}
