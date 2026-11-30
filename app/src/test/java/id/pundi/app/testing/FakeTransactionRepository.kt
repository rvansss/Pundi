package id.pundi.app.testing

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.repository.TransactionRepository

/** Fake in-memory untuk tes use case/ViewModel. [failWith] membuat add/update melempar galat. */
class FakeTransactionRepository : TransactionRepository {
    val saved = mutableListOf<Transaction>()
    var failWith: Exception? = null

    override suspend fun add(transaction: Transaction) {
        failWith?.let { throw it }
        saved += transaction
    }

    override suspend fun update(transaction: Transaction) {
        failWith?.let { throw it }
        val index = saved.indexOfFirst { it.id == transaction.id }
        if (index >= 0) saved[index] = transaction
    }

    override suspend fun get(id: String): Transaction? = saved.firstOrNull { it.id == id }
}
