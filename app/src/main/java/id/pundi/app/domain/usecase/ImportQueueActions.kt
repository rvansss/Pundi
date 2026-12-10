package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.repository.ImportQueueRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Setujui item PENDING → transaksi SHARE + status CONFIRMED. Mengembalikan id transaksi, atau null tanpa efek samping. */
class ApproveImport @Inject constructor(
    private val queue: ImportQueueRepository,
    private val addTransaction: AddTransaction,
) {
    suspend operator fun invoke(id: String, categoryId: String, note: String?): String? =
        queue.saveClaimed(id, ImportStatus.CONFIRMED) { item ->
            addTransaction(item.amount, categoryId, item.occurredAt, note, source = TransactionSource.SHARE)
        }
}

/**
 * Mengklaim item PENDING → [target] secara atomik SEBELUM membuat transaksi, jadi dua panggilan bersamaan tidak bisa
 * menggandakan transaksi. Bila transaksi gagal dibuat (hasil bukan Success atau exception), item dikembalikan ke PENDING.
 * Mengembalikan id transaksi, atau null tanpa efek tersisa.
 */
private suspend fun ImportQueueRepository.saveClaimed(
    id: String,
    target: ImportStatus,
    save: suspend (ImportItem) -> AddTransactionResult,
): String? {
    val item = get(id)?.takeIf { it.status == ImportStatus.PENDING } ?: return null
    if (!transition(id, ImportStatus.PENDING, target)) return null
    val result = try {
        save(item)
    } catch (e: Throwable) {
        withContext(NonCancellable) { transition(id, target, ImportStatus.PENDING) }
        throw e
    }
    if (result !is AddTransactionResult.Success) {
        transition(id, target, ImportStatus.PENDING)
        return null
    }
    setStatus(id, target, result.transaction.id)
    return result.transaction.id
}

/** Abaikan item PENDING → DISMISSED. False bila item tidak ada atau bukan PENDING. */
class DismissImport @Inject constructor(private val queue: ImportQueueRepository) {
    suspend operator fun invoke(id: String): Boolean {
        if (queue.get(id)?.status != ImportStatus.PENDING) return false
        queue.setStatus(id, ImportStatus.DISMISSED)
        return true
    }
}

/**
 * Batalkan simpan otomatis: soft delete transaksinya lalu kembalikan item ke PENDING agar ditinjau
 * di Kotak Masuk. Bila transaksi sudah terhapus sebelumnya, item tetap dikembalikan ke PENDING.
 */
class UndoAutoSavedImport @Inject constructor(
    private val queue: ImportQueueRepository,
    private val deleteTransaction: DeleteTransaction,
) {
    suspend operator fun invoke(id: String): Boolean {
        val item = queue.get(id)?.takeIf { it.status == ImportStatus.AUTO_SAVED } ?: return false
        val transactionId = item.transactionId ?: return false
        deleteTransaction(transactionId)
        queue.setStatus(id, ImportStatus.PENDING, transactionId = null)
        return true
    }
}

/** Setujui semua PENDING yang yakin (≥ [CONFIDENT_THRESHOLD]) dan punya saran kategori. Mengembalikan jumlahnya. */
class ApproveConfidentImports @Inject constructor(
    private val queue: ImportQueueRepository,
    private val approveImport: ApproveImport,
) {
    suspend operator fun invoke(): Int = queue.observePending().first()
        .filter { it.confidence >= CONFIDENT_THRESHOLD }
        .count { item ->
            val categoryId = item.suggestedCategoryId ?: return@count false
            approveImport(item.id, categoryId, note = item.merchant) != null
        }

    companion object {
        const val CONFIDENT_THRESHOLD = 90
    }
}

/**
 * Simpan otomatis (D2-09): item PENDING dengan keyakinan ≥ [ApproveConfidentImports.CONFIDENT_THRESHOLD] dan saran
 * kategori menjadi transaksi SHARE + status AUTO_SAVED (bisa diurungkan). Mengembalikan id transaksi, atau null
 * tanpa efek samping bila syarat tidak terpenuhi.
 */
class AutoSaveImport @Inject constructor(
    private val queue: ImportQueueRepository,
    private val addTransaction: AddTransaction,
) {
    suspend operator fun invoke(id: String): String? {
        val item = queue.get(id)?.takeIf { it.status == ImportStatus.PENDING } ?: return null
        val categoryId = item.suggestedCategoryId?.takeIf { item.confidence >= ApproveConfidentImports.CONFIDENT_THRESHOLD } ?: return null
        return queue.saveClaimed(id, ImportStatus.AUTO_SAVED) {
            addTransaction(it.amount, categoryId, it.occurredAt, it.merchant, source = TransactionSource.SHARE)
        }
    }
}
