package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.TransactionRepository
import java.time.Clock
import javax.inject.Inject

/** Hapus = soft delete (deleted_at) agar Undo 5 detik bisa jalan. Mengembalikan false bila transaksi tidak ada. */
class DeleteTransaction @Inject constructor(
    private val repository: TransactionRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: String): Boolean {
        repository.get(id) ?: return false
        repository.softDelete(id, clock.millis())
        return true
    }
}

/** Undo: mengembalikan transaksi yang baru di-soft-delete. */
class RestoreTransaction @Inject constructor(
    private val repository: TransactionRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: String) = repository.restore(id, clock.millis())
}
