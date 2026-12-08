package id.pundi.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class, BudgetEntity::class, ImportQueueEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class PundiDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun importQueueDao(): ImportQueueDao
}
