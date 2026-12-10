package id.pundi.app.importer

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Teks bukti yang baru dibagikan pengguna dan belum diproses. Hanya di memori: tidak pernah ditulis ke
 * disk, log, atau intent lanjutan (teks bisa memuat data keuangan). Hilang saat proses berhenti.
 */
@Singleton
class PendingShare @Inject constructor() {
    private val _text = MutableStateFlow<String?>(null)
    val text: StateFlow<String?> = _text

    fun offer(text: String) {
        _text.value = text
    }

    /** Mengambil teks lalu mengosongkannya; null bila tidak ada. */
    fun consume(): String? {
        val current = _text.value
        _text.value = null
        return current
    }
}
