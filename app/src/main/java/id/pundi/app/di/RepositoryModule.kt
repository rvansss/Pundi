package id.pundi.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.pundi.app.data.local.BudgetDao
import id.pundi.app.data.local.CategoryDao
import id.pundi.app.data.local.ImportQueueDao
import id.pundi.app.data.local.MerchantRuleDao
import id.pundi.app.data.local.PundiDatabase
import id.pundi.app.data.local.TransactionDao
import id.pundi.app.data.repository.BudgetRepositoryImpl
import id.pundi.app.data.repository.CategoryRepositoryImpl
import id.pundi.app.data.repository.HistoryRepositoryImpl
import id.pundi.app.data.repository.ImportQueueRepositoryImpl
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.data.repository.ImportSettingsRepositoryImpl
import id.pundi.app.data.repository.PeriodSettingsRepositoryImpl
import id.pundi.app.data.repository.TransactionRepositoryImpl
import id.pundi.app.domain.repository.BudgetRepository
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.repository.ImportQueueRepository
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.domain.repository.ImportSettingsRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.repository.TransactionRepository
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    abstract fun bindPeriodSettingsRepository(impl: PeriodSettingsRepositoryImpl): PeriodSettingsRepository

    @Binds
    abstract fun bindImportSettingsRepository(impl: ImportSettingsRepositoryImpl): ImportSettingsRepository

    @Binds
    abstract fun bindBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository

    @Binds
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds
    abstract fun bindImportQueueRepository(impl: ImportQueueRepositoryImpl): ImportQueueRepository

    @Binds
    abstract fun bindMerchantRuleRepository(impl: MerchantRuleRepositoryImpl): MerchantRuleRepository

    companion object {
        @Provides
        fun provideTransactionDao(db: PundiDatabase): TransactionDao = db.transactionDao()

        @Provides
        fun provideCategoryDao(db: PundiDatabase): CategoryDao = db.categoryDao()

        @Provides
        fun provideBudgetDao(db: PundiDatabase): BudgetDao = db.budgetDao()

        @Provides
        fun provideImportQueueDao(db: PundiDatabase): ImportQueueDao = db.importQueueDao()

        @Provides
        fun provideMerchantRuleDao(db: PundiDatabase): MerchantRuleDao = db.merchantRuleDao()

        @Provides
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}
