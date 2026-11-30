package id.pundi.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.usecase.RestoreTransaction
import javax.inject.Inject
import kotlinx.coroutines.launch

/** Dipakai di level aplikasi: Undo harus tetap berjalan setelah layar Detail (dan ViewModel-nya) ditutup. */
@HiltViewModel
class UndoDeleteViewModel @Inject constructor(
    private val restoreTransaction: RestoreTransaction,
) : ViewModel() {
    fun undo(id: String) {
        viewModelScope.launch { restoreTransaction(id) }
    }
}
