package id.pundi.app.data.repository

import id.pundi.app.data.local.MerchantRuleDao
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.domain.util.normalizeMerchant
import java.time.Clock
import javax.inject.Inject

class MerchantRuleRepositoryImpl @Inject constructor(
    private val dao: MerchantRuleDao,
    private val clock: Clock,
) : MerchantRuleRepository {
    override suspend fun categoryFor(merchant: String?): String? {
        val key = merchant?.let(::normalizeMerchant).orEmpty()
        return if (key.isEmpty()) null else dao.categoryIdFor(key)
    }

    override suspend fun remember(merchant: String, categoryId: String) {
        val key = normalizeMerchant(merchant)
        if (key.isNotEmpty()) dao.upsert(key, categoryId, clock.millis())
    }
}
