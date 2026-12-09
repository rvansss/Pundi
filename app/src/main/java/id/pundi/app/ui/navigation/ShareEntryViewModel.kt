package id.pundi.app.ui.navigation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.importer.PendingShare
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Memberi tahu [PundiApp] bahwa ada bukti yang baru dibagikan dan menunggu dibaca; isinya tidak diteruskan ke UI. */
@HiltViewModel
class ShareEntryViewModel @Inject constructor(pendingShare: PendingShare) : ViewModel() {
    val hasPendingShare: Flow<Boolean> = pendingShare.text.map { it != null }
}
