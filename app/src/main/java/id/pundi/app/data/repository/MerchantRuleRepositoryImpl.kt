package id.pundi.app.data.repository

import id.pundi.app.data.local.MerchantRuleDao
import id.pundi.app.domain.repository.MerchantRule
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.domain.util.normalizeMerchant
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MerchantRuleRepositoryImpl @Inject constructor(
    private val dao: MerchantRuleDao,
    private val clock: Clock,
) : MerchantRuleRepository {
    override fun observeAll(): Flow<List<MerchantRule>> =
        dao.observeAll().map { rows -> rows.map { MerchantRule(it.merchantKey, it.categoryId) } }

    override suspend fun categoryFor(merchant: String?): String? {
        val key = merchant?.let(::normalizeMerchant).orEmpty()
        return if (key.isEmpty()) null else dao.categoryIdFor(key)
    }

    override suspend fun remember(merchant: String, categoryId: String) {
        val key = normalizeMerchant(merchant)
        if (key.isNotEmpty()) dao.upsert(key, categoryId, clock.millis())
    }
}
